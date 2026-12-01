package com.yo.heartcards.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.media.*
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.yo.heartcards.model.CardData
import com.yo.heartcards.model.StaticCardDesign
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

object MediaAndShareUtils {

    fun generateQrBitmap(content: String, size: Int = 420): Bitmap {
        val hints = mapOf(EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bmp.setPixel(x, y, if (matrix[x, y]) Color.WHITE else Color.TRANSPARENT)
            }
        }
        return bmp
    }

    fun renderStaticCardBitmap(context: Context, design: StaticCardDesign): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                design.theme.bgTopHex.toInt(),
                design.theme.bgBottomHex.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val isDarkBg = design.theme.bgTopHex == 0xFF2D1B3D || design.theme.bgTopHex == 0xFF3E1F2B
        val cardFill = if (isDarkBg) Color.argb(230, 35, 20, 40) else Color.argb(242, 255, 252, 253)
        val textColor = if (isDarkBg) Color.WHITE else Color.parseColor("#3D1422")
        val accent = design.theme.accentHex.toInt()

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill }
        val cardRect = RectF(70f, 90f, w - 70f, h - 90f)
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = accent
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, borderPaint)

        var textStartY = 270f
        design.photoUri?.let { uriStr ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    val photo = BitmapFactory.decodeStream(stream)
                    if (photo != null) {
                        val targetRect = RectF(180f, 150f, w - 180f, 530f)
                        val scaled = Bitmap.createScaledBitmap(photo, targetRect.width().toInt(), targetRect.height().toInt(), true)
                        val path = Path().apply { addRoundRect(targetRect, 32f, 32f, Path.Direction.CW) }
                        canvas.save()
                        canvas.clipPath(path)
                        canvas.drawBitmap(scaled, targetRect.left, targetRect.top, null)
                        canvas.restore()
                        textStartY = 630f
                    }
                }
            }
        }

        val typeface = when (design.font) {
            com.yo.heartcards.model.CardFontStyle.ROMANTIC_SCRIPT -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            com.yo.heartcards.model.CardFontStyle.CLASSIC_SERIF -> Typeface.SERIF
            com.yo.heartcards.model.CardFontStyle.CUTE_ROUNDED -> Typeface.SANS_SERIF
        }

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 64f
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(design.headline, w / 2f, textStartY, titlePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = 42f
            this.typeface = typeface
            textAlign = Paint.Align.CENTER
        }

        val lines = wrapText(design.bodyText, bodyPaint, w - 240f)
        var y = textStartY + 100f
        for (line in lines) {
            if (y > h - 240f) break
            canvas.drawText(line, w / 2f, y, bodyPaint)
            y += 62f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 38f
            this.typeface = Typeface.create(typeface, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("— ${design.sender}  |  YO ❤️", w / 2f, h - 150f, footerPaint)
        return bmp
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            var current = ""
            for (word in paragraph.split(" ")) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = candidate
                } else {
                    if (current.isNotEmpty()) result.add(current)
                    current = word
                }
            }
            if (current.isNotEmpty()) result.add(current)
        }
        return result
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String): Boolean {
        return runCatching {
            val filename = "YO_${title.replace(" ", "_")}_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/YO_Cards")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                context.contentResolver.openOutputStream(uri)?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
            } else {
                @Suppress("DEPRECATION")
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "YO_Cards")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, filename)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            true
        }.getOrDefault(false)
    }

    fun shareBitmap(context: Context, bitmap: Bitmap, caption: String) {
        val cacheFile = File(context.cacheDir, "yo_share_${System.currentTimeMillis()}.png")
        FileOutputStream(cacheFile).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", cacheFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share YO ❤️ Card"))
    }

    fun shareInteractiveHtmlCard(context: Context, card: CardData) {
        val safeName = card.recipientName.replace("<", "&lt;").replace(">", "&gt;")
        val safeLetter = card.letterText.replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>")
        val safeSender = card.senderName.replace("<", "&lt;").replace(">", "&gt;")
        val notesHtml = card.roseNotes.joinToString("") { "<div class='note'>🌹 $it</div>" }
        val html = """
            <!DOCTYPE html>
            <html><head><meta name="viewport" content="width=device-width,initial-scale=1">
            <title>YO ❤️ For $safeName</title>
            <style>
              body{margin:0;font-family:Georgia,serif;background:linear-gradient(135deg,#ffe4ec,#ffc2d4);min-height:100vh;display:flex;align-items:center;justify-content:center;color:#4a1525;padding:18px}
              .box{background:#fff8fa;border-radius:28px;padding:24px;max-width:420px;width:100%;box-shadow:0 16px 40px rgba(201,24,74,.2);text-align:center}
              h1{color:#c9184a;font-size:26px}
              .btn{background:#ff2e63;color:#fff;border:none;padding:12px 22px;border-radius:99px;font-size:16px;margin:8px;cursor:pointer}
              .hidden{display:none}
              .letter{background:#fffcf5;border:2px solid #ffb3c1;border-radius:18px;padding:18px;text-align:left;line-height:1.6;margin-top:14px}
              .note{display:inline-block;background:#fff;border-radius:20px;padding:6px 12px;margin:4px;font-size:13px;box-shadow:0 2px 8px rgba(0,0,0,.08)}
            </style></head><body>
            <div class="box">
              <div id="s1"><h1>❤️ For $safeName</h1><p>Tap to open your special YO ❤️ surprise!</p>
                <button class="btn" onclick="next(1,2)">🎈 Pop Balloons & Open</button></div>
              <div id="s2" class="hidden"><h1>🕯️ Make a Wish!</h1><p>Tap the candle to blow it out!</p>
                <button class="btn" onclick="next(2,3)">🕯️ Blow Candle</button></div>
              <div id="s3" class="hidden"><h1>🌹 Your Rose Bouquet</h1>$notesHtml
                <br/><button class="btn" onclick="next(3,4)">💌 Open Envelope</button></div>
              <div id="s4" class="hidden"><h1>💌 A Message From My Heart</h1>
                <div class="letter">Dear $safeName,<br/><br/>$safeLetter<br/><br/><b>With love, $safeSender ❤️</b></div>
              </div>
            </div>
            <script>function next(a,b){document.getElementById('s'+a).classList.add('hidden');document.getElementById('s'+b).classList.remove('hidden')}</script>
            </body></html>
        """.trimIndent()
        val file = File(context.cacheDir, "YO_Card_${safeName.take(12)}.html")
        file.writeText(html)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Open this special YO ❤️ interactive card in your browser for $safeName!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Interactive Card"))
    }
}

class CardMusicPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var synthJob: Job? = null
    private var audioTrack: AudioTrack? = null

    fun play(uriString: String?, isMuted: Boolean) {
        stop()
        if (isMuted) return
        if (!uriString.isNullOrBlank()) {
            val started = runCatching {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(context, Uri.parse(uriString))
                    isLooping = true
                    prepare()
                    start()
                }
            }.isSuccess
            if (started) return
        }
        synthJob = CoroutineScope(Dispatchers.IO).launch {
            val notes = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 659.25, 523.25)
            val sr = 22050
            val minBuf = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(sr).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                .setBufferSizeInBytes(minBuf.coerceAtLeast(4096))
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            audioTrack = track
            track.play()
            var idx = 0
            while (isActive) {
                val freq = notes[idx % notes.size]
                val count = sr / 2
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val env = 1.0 - (i.toDouble() / count)
                    samples[i] = (sin(2.0 * PI * i * freq / sr) * env * 3200).toInt().toShort()
                }
                track.write(samples, 0, samples.size)
                idx++
            }
        }
    }

    fun stop() {
        runCatching { mediaPlayer?.stop(); mediaPlayer?.release() }
        mediaPlayer = null
        synthJob?.cancel()
        synthJob = null
        runCatching { audioTrack?.stop(); audioTrack?.release() }
        audioTrack = null
    }
}

class MicBlowDetector {
    private var job: Job? = null

    fun startListening(onBlowDetected: () -> Unit) {
        stop()
        job = CoroutineScope(Dispatchers.IO).launch {
            val sr = 8000
            val bufSize = AudioRecord.getMinBufferSize(sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (bufSize <= 0) return@launch
            val recorder = runCatching {
                AudioRecord(MediaRecorder.AudioSource.MIC, sr, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufSize)
            }.getOrNull() ?: return@launch

            runCatching {
                recorder.startRecording()
                val buf = ShortArray(bufSize)
                var loudHits = 0
                while (isActive) {
                    val read = recorder.read(buf, 0, buf.size)
                    if (read > 0) {
                        var sum = 0.0
                        for (i in 0 until read) sum += buf[i] * buf[i].toDouble()
                        val rms = sqrt(sum / read)
                        if (rms > 2400) {
                            loudHits++
                            if (loudHits >= 2) {
                                withContext(Dispatchers.Main) { onBlowDetected() }
                                break
                            }
                        }
                    }
                    delay(120)
                }
            }
            runCatching { recorder.stop(); recorder.release() }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
