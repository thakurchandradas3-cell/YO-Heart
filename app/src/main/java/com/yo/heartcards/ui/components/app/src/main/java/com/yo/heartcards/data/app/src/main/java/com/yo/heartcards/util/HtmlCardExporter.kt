package com.yo.heartcards.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.core.content.FileProvider
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.model.CardData
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Calendar

object HtmlCardExporter {

    private fun encodeUriToBase64(context: Context, uriStr: String): String? = runCatching {
        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
            val orig = BitmapFactory.decodeStream(stream) ?: return null
            val scale = minOf(1f, 640f / maxOf(orig.width, orig.height))
            val bmp = Bitmap.createScaledBitmap(orig, (orig.width * scale).toInt().coerceAtLeast(1), (orig.height * scale).toInt().coerceAtLeast(1), true)
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 72, out)
            "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    }.getOrNull()

    fun shareInteractiveHtmlCard(context: Context, card: CardData) {
        fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
        val name = esc(card.recipientName)
        val sender = esc(card.senderName)
        val letter = esc(card.letterText).replace("\n", "<br/>")
        val bonds = esc(card.bondTags.joinToString(", "))
        val bgTop = String.format("#%06X", 0xFFFFFF and card.themeStyle.bgTopHex.toInt())
        val bgBot = String.format("#%06X", 0xFFFFFF and card.themeStyle.bgBottomHex.toInt())
        val acc = String.format("#%06X", 0xFFFFFF and card.themeStyle.accentHex.toInt())
        val isDark = card.themeStyle.bgTopHex == 0xFF2D1B3D || card.themeStyle.bgTopHex == 0xFF3E1F2B
        val txtColor = if (isDark) "#ffffff" else "#4a1525"

        val photosHtml = card.photoUris.take(5).mapNotNull { encodeUriToBase64(context, it) }
            .joinToString("") { "<div class='polaroid'><img src='$it'/><div>Precious Moment ❤️</div></div>" }
        val notesHtml = card.roseNotes.joinToString("") { "<div class='note'>${esc(it)}</div>" }

        val target = Calendar.getInstance().apply {
            set(Calendar.MONTH, ContentRepository.months.indexOf(card.month).coerceAtLeast(0))
            set(Calendar.DAY_OF_MONTH, card.day.coerceIn(1, 28))
            if (before(Calendar.getInstance())) add(Calendar.YEAR, 1)
        }.timeInMillis

        val startStage = when {
            card.showCountdown -> "s_count"
            card.usePasscode -> "s_pin"
            else -> "s_intro"
        }

        val html = """
<!DOCTYPE html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<title>YO ❤️ For $name</title>
<style>
*{box-sizing:border-box}
body{margin:0;font-family:Georgia,serif;background:linear-gradient(160deg,$bgTop,$bgBot);min-height:100vh;display:flex;align-items:center;justify-content:center;color:$txtColor;padding:14px;overflow-x:hidden}
.card{background:rgba(255,255,255,${if (isDark) "0.1" else "0.78"});backdrop-filter:blur(8px);border-radius:30px;padding:22px;max-width:410px;width:100%;min-height:540px;box-shadow:0 20px 50px rgba(0,0,0,.22);text-align:center;position:relative;display:flex;flex-direction:column;justify-content:center;align-items:center}
h1,h2{color:$acc;margin:8px 0}
.btn{background:$acc;color:#fff;border:none;padding:12px 24px;border-radius:99px;font-size:15px;font-weight:bold;margin:8px;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,.15)}
.btn-out{background:#fff;color:$acc;border:2px solid $acc}
.st{display:none;width:100%}.st.on{display:block;animation:fade .4s}
@keyframes fade{from{opacity:0;transform:scale(.96)}to{opacity:1;transform:scale(1)}}
.pin-row{display:flex;justify-content:center;gap:8px;margin:12px 0}
.pin-box{width:40px;height:44px;border-radius:10px;background:$acc;color:#fff;font-size:20px;font-weight:bold;display:flex;align-items:center;justify-content:center}
.pad{display:grid;grid-template-columns:repeat(3,54px);gap:10px;justify-content:center;margin-top:10px}
.key{width:54px;height:54px;border-radius:50%;background:#fff;color:$acc;font-size:18px;font-weight:bold;border:none;box-shadow:0 2px 6px rgba(0,0,0,.12);cursor:pointer}
.balloons{display:grid;grid-template-columns:repeat(2,1fr);gap:14px;margin:16px auto;max-width:220px}
.bal{height:95px;border-radius:50% 50% 45% 45%;display:flex;align-items:center;justify-content:center;color:#fff;font-weight:bold;cursor:pointer;box-shadow:inset -6px -8px 14px rgba(0,0,0,.12)}
.note{display:inline-block;background:#fff;color:#4a1525;border-radius:16px;padding:7px 12px;margin:4px;font-size:12px;box-shadow:0 2px 8px rgba(0,0,0,.1)}
.polaroid{background:#fff;color:#4a1525;padding:8px 8px 12px;border-radius:14px;margin:8px auto;max-width:240px;box-shadow:0 4px 12px rgba(0,0,0,.15)}
.polaroid img{width:100%;border-radius:10px;max-height:220px;object-fit:cover}
.letter{background:#fffcf5;color:#4a1525;border:2px solid $acc;border-radius:18px;padding:16px;text-align:left;line-height:1.6;max-height:300px;overflow-y:auto;font-style:italic}
.mute{position:absolute;top:12px;right:12px;background:rgba(0,0,0,.35);color:#fff;border:none;border-radius:50%;width:34px;height:34px;cursor:pointer}
</style></head><body>
<div class="card">
<button class="mute" onclick="toggleAudio()" id="mbtn">🔊</button>

<div id="s_count" class="st">
  <p style="font-size:11px;letter-spacing:1px;color:$acc">SOMEONE CRAFTED SOMETHING MAGICAL FOR</p>
  <h1>$name</h1>
  <p style="font-size:12px">THE MAGIC BEGINS IN</p>
  <h1 id="cd">00 : 00 : 00</h1>
  <button class="btn btn-out" onclick="go('${if (card.usePasscode) "s_pin" else "s_intro"}')">Can't wait? Peek now →</button>
</div>

<div id="s_pin" class="st">
  <div style="font-size:48px">🔐</div>
  <h2>ENTER PASSCODE</h2>
  <div class="pin-row"><div class="pin-box" id="p0"></div><div class="pin-box" id="p1"></div><div class="pin-box" id="p2"></div><div class="pin-box" id="p3"></div></div>
  <p id="perr" style="color:red;font-size:12px"></p>
  <div class="pad">
    <button class="key" onclick="pk('1')">1</button><button class="key" onclick="pk('2')">2</button><button class="key" onclick="pk('3')">3</button>
    <button class="key" onclick="pk('4')">4</button><button class="key" onclick="pk('5')">5</button><button class="key" onclick="pk('6')">6</button>
    <button class="key" onclick="pk('7')">7</button><button class="key" onclick="pk('8')">8</button><button class="key" onclick="pk('9')">9</button>
    <span></span><button class="key" onclick="pk('0')">0</button><button class="key" onclick="pk('b')">⌫</button>
  </div>
</div>

<div id="s_intro" class="st">
  <div style="font-size:52px">${card.experienceType.emoji}</div>
  <h1>Happy ${esc(card.experienceType.title)},<br/>$name</h1>
  <button class="btn" onclick="startMusic();go('s_bear')">Start Surprise ✨</button>
</div>

<div id="s_bear" class="st">
  <div style="font-size:56px">🐻🎂🐼</div>
  <h2>Are you excited for what's next?</h2>
  <div style="position:relative;height:110px">
    <button class="btn" onclick="go('s_bal')">Yes ❤️</button>
    <button class="btn btn-out" id="nobtn" onclick="moveNo()" ontouchstart="moveNo()" style="position:relative">No 😜</button>
  </div>
</div>

<div id="s_bal" class="st">
  <p id="bcount" style="font-weight:bold;color:$acc">0/4 POPPED</p>
  <h2>Pop all 4 balloons</h2>
  <div class="balloons">
    <div class="bal" style="background:#90caf9" onclick="popB(this,'You')">🎈</div>
    <div class="bal" style="background:#f48fb1" onclick="popB(this,'are')">🎈</div>
    <div class="bal" style="background:#80cbc4" onclick="popB(this,'so')">🎈</div>
    <div class="bal" style="background:#ce93d8" onclick="popB(this,'special ❤️')">🎈</div>
  </div>
</div>

<div id="s_candle" class="st">
  <h2 id="ctitle">Blow the candle</h2>
  <div id="cicon" style="font-size:74px;cursor:pointer;margin:18px" onclick="blow()">🕯️<br/>🎂</div>
  <button class="btn" id="cbtn" onclick="blow()">Tap to Blow Candle 🕯️</button>
</div>

<div id="s_rose" class="st">
  <h2>Your Rose Bouquet 🌹</h2>
  <div>$notesHtml</div>
  <div style="font-size:58px;margin:10px">💐</div>
  <button class="btn" onclick="go('${if (photosHtml.isNotEmpty()) "s_photos" else "s_env"}')">Continue ❤️</button>
</div>

<div id="s_photos" class="st">
  <h2>Our Memories 📸</h2>
  <div style="max-height:360px;overflow-y:auto">$photosHtml</div>
  <button class="btn" onclick="go('s_env')">Open My Letter 💌</button>
</div>

<div id="s_env" class="st" onclick="openEnv()" style="cursor:pointer">
  <h2>A Message From My Heart</h2>
  <div style="font-size:84px;margin:20px">💌</div>
  <p style="color:$acc;font-weight:bold">Tap the envelope</p>
</div>

<div id="s_let" class="st">
  <h2>A Message From My Heart ❤️</h2>
  <div class="letter" id="lbox"></div>
  <button class="btn" onclick="go('s_gift')">One Last Thing... 🎁</button>
</div>

<div id="s_gift" class="st">
  <div id="g1" onclick="this.style.display='none';document.getElementById('g2').style.display='block'" style="cursor:pointer">
    <h2>One Last Thing...</h2><p>Tap the gift</p><div style="font-size:84px;margin:20px">🎁</div>
  </div>
  <div id="g2" style="display:none">
    <div style="font-size:48px">🎉💖🎉</div>
    <h2>Made with Love in YO ❤️</h2>
    <p>For $name</p>
    <button class="btn" onclick="go('$startStage')">Replay ↻</button>
  </div>
</div>
</div>

<script>
const PASS="${card.passcode}", TARGET=$target, FULL="Dear $name,<br/><br/>You are $bonds.<br/><br/>$letter<br/><br/><b>With love, $sender 💖</b>";
let pin="", popped=0, muted=false, ctx=null, timer=null;
function go(id){document.querySelectorAll('.st').forEach(e=>e.classList.remove('on'));document.getElementById(id).classList.add('on')}
go('$startStage');
setInterval(()=>{let d=Math.max(0,TARGET-Date.now());let dy=Math.floor(d/86400000),hr=Math.floor(d/3600000)%24,mn=Math.floor(d/60000)%60;document.getElementById('cd').innerText=String(dy).padStart(2,'0')+' : '+String(hr).padStart(2,'0')+' : '+String(mn).padStart(2,'0')},1000);
function pk(k){startMusic();document.getElementById('perr').innerText='';if(k==='b')pin=pin.slice(0,-1);else if(pin.length<4)pin+=k;for(let i=0;i<4;i++)document.getElementById('p'+i).innerText=pin[i]||'';if(pin.length===4){if(pin===PASS)go('s_intro');else{document.getElementById('perr').innerText='Wrong Passcode! Try again ❤️';pin='';for(let i=0;i<4;i++)document.getElementById('p'+i).innerText='';}}}
function moveNo(){let b=document.getElementById('nobtn');b.style.transform='translate('+(Math.random()*140-70)+'px,'+(Math.random()*70-35)+'px)'}
function popB(el,w){if(el.dataset.p)return;el.dataset.p=1;el.style.background='transparent';el.style.boxShadow='none';el.style.color='$acc';el.innerText=w;popped++;document.getElementById('bcount').innerText=popped+'/4 POPPED';if(popped===4)setTimeout(()=>go('s_candle'),900)}
function blow(){document.getElementById('ctitle').innerText='Close your eyes & make a wish ✨';document.getElementById('cicon').innerHTML='🎂💨';document.getElementById('cbtn').style.display='none';setTimeout(()=>go('s_rose'),1400)}
function openEnv(){go('s_let');let i=0,box=document.getElementById('lbox');box.innerHTML='';let t=setInterval(()=>{i+=3;box.innerHTML=FULL.slice(0,i);if(i>=FULL.length)clearInterval(t)},30)}
function startMusic(){if(ctx||muted)return;try{ctx=new(window.AudioContext||window.webkitAudioContext)();const notes=[523.25,587.33,659.25,783.99,659.25,523.25];let idx=0;timer=setInterval(()=>{if(muted)return;let o=ctx.createOscillator(),g=ctx.createGain();o.frequency.value=notes[idx++%notes.length];g.gain.setValueAtTime(0.06,ctx.currentTime);g.gain.exponentialRampToValueAtTime(0.001,ctx.currentTime+0.45);o.connect(g);g.connect(ctx.destination);o.start();o.stop(ctx.currentTime+0.45)},520)}catch(e){}}
function toggleAudio(){muted=!muted;document.getElementById('mbtn').innerText=muted?'🔇':'🔊'}
</script></body></html>
        """.trimIndent()

        val file = File(context.cacheDir, "YO_Card_${name.take(12).replace(" ", "_")}.html")
        file.writeText(html)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "YO ❤️ Special Surprise for $name! Download karke Chrome mein open karein ✨")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share YO ❤️ Interactive Card"))
    }
}
