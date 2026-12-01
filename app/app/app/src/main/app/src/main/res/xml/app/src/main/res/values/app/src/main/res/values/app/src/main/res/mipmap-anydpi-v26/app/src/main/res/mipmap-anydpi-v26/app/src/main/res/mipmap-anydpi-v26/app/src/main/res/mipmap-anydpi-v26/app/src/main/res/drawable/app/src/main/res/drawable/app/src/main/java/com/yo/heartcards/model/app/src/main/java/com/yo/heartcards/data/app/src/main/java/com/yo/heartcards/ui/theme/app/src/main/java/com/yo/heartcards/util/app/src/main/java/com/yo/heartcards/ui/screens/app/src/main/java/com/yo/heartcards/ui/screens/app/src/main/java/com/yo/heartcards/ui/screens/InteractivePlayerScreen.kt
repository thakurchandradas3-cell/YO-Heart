package com.yo.heartcards.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.model.*
import com.yo.heartcards.ui.theme.toComposeFontFamily
import com.yo.heartcards.util.CardMusicPlayer
import com.yo.heartcards.util.MediaAndShareUtils
import com.yo.heartcards.util.MicBlowDetector
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

@Composable
fun InteractivePlayerScreen(
    card: CardData,
    onUpdateTheme: (CardThemeStyle) -> Unit,
    onSaveToHistory: (CardData) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    val musicPlayer = remember { CardMusicPlayer(context) }
    DisposableEffect(card.musicUri, isMuted, isPaused) {
        if (!isPaused) musicPlayer.play(card.musicUri, isMuted) else musicPlayer.stop()
        onDispose { musicPlayer.stop() }
    }
    LaunchedEffect(step) {
        if (step == 0 && !isPaused) {
            delay(1500)
            step = when { card.showCountdown -> 1; card.usePasscode -> 2; else -> 3 }
        }
    }

    val theme = card.themeStyle
    val isDark = theme.bgTopHex == 0xFF2D1B3D || theme.bgTopHex == 0xFF3E1F2B
    val primaryText = if (isDark) Color.White else Color(0xFF4A1525)
    val accent = Color(theme.accentHex)
    val fontFamily = card.fontStyle.toComposeFontFamily()

    Column(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF2E0B1C), Color(0xFF14070E))))) {
        if (!isFullscreen) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White) }
                Text("Preview • Free Access", color = Color.White, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onSaveToHistory(card); Toast.makeText(context, "Card saved!", Toast.LENGTH_SHORT).show() }) {
                    Text("Save", color = Color(0xFFFF85A2), fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = if (isFullscreen) 0.dp else 24.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(if (isFullscreen) 0.dp else 32.dp))
                .background(Brush.verticalGradient(listOf(Color(theme.bgTopHex), Color(theme.bgBottomHex))))
        ) {
            FloatingHeartsBackground(accent)
            Row(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { isMuted = !isMuted }, modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000))) {
                    Icon(if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { isFullscreen = !isFullscreen }, modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000))) {
                    Icon(if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                when (step) {
                    0 -> QrOpeningStage(card, accent)
                    1 -> CountdownStage(card, accent, primaryText) { step = if (card.usePasscode) 2 else 3 }
                    2 -> PasscodeStage(card.passcode, accent, primaryText) { step = 3 }
                    3 -> GreetingIntroStage(card, accent, fontFamily) { step = 4 }
                    4 -> BearYesNoStage(card, accent, fontFamily) { step = 5 }
                    5 -> BalloonsStage(accent, fontFamily) { step = 6 }
                    6 -> CandleBlowStage(accent, fontFamily) { step = 7 }
                    7 -> RoseBouquetStage(card, accent, fontFamily) { step = if (card.photoUris.isNotEmpty()) 8 else 9 }
                    8 -> PhotoMemoriesStage(card, accent, primaryText) { step = 9 }
                    9 -> EnvelopeStage(accent, fontFamily) { step = 10 }
                    10 -> TypewriterLetterStage(card, accent, fontFamily) { step = 11 }
                    else -> FinalGiftStage(card, accent, fontFamily, onReplay = { step = 0 }, onShareHtml = { onSaveToHistory(card); MediaAndShareUtils.shareInteractiveHtmlCard(context, card) })
                }
            }
            IconButton(onClick = { isPaused = !isPaused }, modifier = Modifier.align(Alignment.BottomStart).padding(14.dp).size(36.dp).clip(CircleShape).background(Color(0x77000000))) {
                Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, null, tint = Color.White)
            }
        }
        if (!isFullscreen) {
            Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF1A141C)).padding(12.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardThemeStyle.entries) { style ->
                        FilterChip(selected = card.themeStyle == style, onClick = { onUpdateTheme(style) }, label = { Text("${style.emoji} ${style.title}") })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            onSaveToHistory(card)
                            val bmp = MediaAndShareUtils.renderStaticCardBitmap(context, StaticCardDesign(category = card.experienceType.title, headline = "For ${card.recipientName}", bodyText = card.letterText, sender = card.senderName, theme = card.themeStyle, font = card.fontStyle, photoUri = card.photoUris.firstOrNull()))
                            Toast.makeText(context, if (MediaAndShareUtils.saveBitmapToGallery(context, bmp, card.recipientName)) "Saved to Gallery! ❤️" else "Save failed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)
                    ) { Text("Save PNG Free", color = Color.White, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = { onSaveToHistory(card); MediaAndShareUtils.shareInteractiveHtmlCard(context, card) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(50), modifier = Modifier.weight(1.3f)
                    ) { Text("Share Free Card ✨", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun FloatingHeartsBackground(tint: Color) {
    val offset by rememberInfiniteTransition(label = "h").animateFloat(0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "f")
    Box(Modifier.fillMaxSize()) {
        listOf(0.15f to 0.2f, 0.78f to 0.18f, 0.25f to 0.72f, 0.8f to 0.75f).forEachIndexed { i, (x, y) ->
            val drift = ((y - offset + i * 0.2f) % 1f + 1f) % 1f
            Text("♥", color = tint.copy(alpha = 0.28f), fontSize = 22.sp, modifier = Modifier.offset(x = (x * 260).dp, y = (drift * 480).dp))
        }
    }
}

@Composable
private fun QrOpeningStage(card: CardData, accent: Color) {
    val qr = remember(card.id) { MediaAndShareUtils.generateQrBitmap("YO://card/${card.id}/${card.recipientName}") }
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
            Text("${card.recipientName}'s ${card.experienceType.title}!", color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.size(170.dp).clip(CircleShape).background(Color(0xFFD91E36)), contentAlignment = Alignment.Center) {
                Image(bitmap = qr.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(115.dp))
            }
            Spacer(Modifier.height(10.dp))
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = accent, strokeWidth = 2.dp)
            Text("Opening...", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CountdownStage(card: CardData, accent: Color, textColor: Color, onPeek: () -> Unit) {
    val (d, h, m) = remember(card.day, card.month) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.MONTH, ContentRepository.months.indexOf(card.month).coerceAtLeast(0))
            set(Calendar.DAY_OF_MONTH, card.day.coerceIn(1, 28))
            if (before(now)) add(Calendar.YEAR, 1)
        }
        val diff = (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        Triple(diff / 86400000, (diff / 3600000) % 24, (diff / 60000) % 60)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("SOMEONE CRAFTED SOMETHING MAGICAL FOR", fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(card.recipientName, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = accent, fontFamily = card.fontStyle.toComposeFontFamily(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Text("THE MAGIC BEGINS IN", fontSize = 11.sp, color = textColor)
        Text(String.format(Locale.US, "%02d : %02d : %02d", d, h, m), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = accent)
        Text("DAYS     HRS     MIN", fontSize = 11.sp, color = textColor)
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onPeek, shape = RoundedCornerShape(50)) { Text("Can't wait? Peek now →", color = accent, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PasscodeStage(expected: String, accent: Color, textColor: Color, onUnlocked: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🔐", fontSize = 46.sp)
        Text("ENTER PASSCODE", color = textColor, fontWeight = FontWeight.Bold)
        Text("Hint: $expected", color = Color.Gray, fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { i -> Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(accent), contentAlignment = Alignment.Center) { Text(entered.getOrNull(i)?.toString() ?: "", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) } }
        }
        if (wrong) Text("Oops! Try again ❤️", color = Color.Red, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("","0","⌫")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 3.dp)) {
                row.forEach { k ->
                    if (k.isEmpty()) Spacer(Modifier.size(46.dp))
                    else Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp, modifier = Modifier.size(46.dp).clickable {
                        wrong = false
                        if (k == "⌫") entered = entered.dropLast(1)
                        else if (entered.length < 4) {
                            entered += k
                            if (entered.length == 4) { if (entered == expected) onUnlocked() else { wrong = true; entered = "" } }
                        }
                    }) { Box(contentAlignment = Alignment.Center) { Text(k, color = accent, fontWeight = FontWeight.Bold, fontSize = 17.sp) } }
                }
            }
        }
    }
}

@Composable
private fun GreetingIntroStage(card: CardData, accent: Color, font: FontFamily, onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(card.experienceType.emoji, fontSize = 52.sp)
        Spacer(Modifier.height(12.dp))
        Text("Happy ${card.experienceType.title},\n${card.recipientName}", fontSize = 28.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = accent, textAlign = TextAlign.Center)
        Spacer(Modifier.height(22.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50)) { Text("Start Surprise ✨", color = Color.White) }
    }
}

@Composable
private fun BearYesNoStage(card: CardData, accent: Color, font: FontFamily, onYes: () -> Unit) {
    var noX by remember { mutableIntStateOf(45) }
    var noY by remember { mutableIntStateOf(0) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🐻🎂🐼", fontSize = 54.sp)
        Text("${card.mascotName} • ${card.cakeName}", fontSize = 12.sp, color = Color.Gray)
        Spacer(Modifier.height(10.dp))
        Text("Are you excited for what's next?", fontSize = 20.sp, fontFamily = font, color = accent, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
            Button(onClick = onYes, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50), modifier = Modifier.offset(x = (-60).dp)) { Text("Yes ❤️", color = Color.White) }
            OutlinedButton(onClick = { noX = Random.nextInt(-80, 90); noY = Random.nextInt(-35, 40) }, shape = RoundedCornerShape(50), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White), modifier = Modifier.offset(x = noX.dp, y = noY.dp)) { Text("No 😜", color = accent) }
        }
    }
}

@Composable
private fun BalloonsStage(accent: Color, font: FontFamily, onDone: () -> Unit) {
    val popped = remember { mutableStateListOf(false, false, false, false) }
    val cols = listOf(Color(0xFF90CAF9), Color(0xFFF48FB1), Color(0xFF80CBC4), Color(0xFFCE93D8))
    val words = listOf("You", "are", "so", "special ❤️")
    val count = popped.count { it }
    LaunchedEffect(count) { if (count == 4) { delay(900); onDone() } }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(color = Color.White, shape = RoundedCornerShape(50)) { Text("$count/4 POPPED", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) }
        Spacer(Modifier.height(8.dp))
        Text("Pop all 4 balloons", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent, fontFamily = font)
        Spacer(Modifier.height(16.dp))
        for (r in 0..1) Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            for (c in 0..1) {
                val i = r * 2 + c
                Box(Modifier.size(86.dp).clickable(enabled = !popped[i]) { popped[i] = true }, contentAlignment = Alignment.Center) {
                    if (!popped[i]) Box(Modifier.size(72.dp).clip(CircleShape).background(cols[i]), contentAlignment = Alignment.Center) { Text("🎈", fontSize = 34.sp) }
                    else Text(words[i], color = accent, fontFamily = font, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CandleBlowStage(accent: Color, font: FontFamily, onDone: () -> Unit) {
    val context = LocalContext.current
    var blown by remember { mutableStateOf(false) }
    val detector = remember { MicBlowDetector() }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) detector.startListening { blown = true } }
    LaunchedEffect(Unit) { if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) detector.startListening { blown = true } }
    DisposableEffect(Unit) { onDispose { detector.stop() } }
    LaunchedEffect(blown) { if (blown) { detector.stop(); delay(1300); onDone() } }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (blown) "Close your eyes & make a wish ✨" else "Blow the candle", fontSize = 23.sp, fontFamily = font, color = accent, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(150.dp).clip(RoundedCornerShape(24.dp)).background(if (blown) Color(0x33000000) else Color(0x55FFFFFF)).clickable { blown = true }, contentAlignment = Alignment.Center) {
            Text(if (blown) "🎂💨" else "🕯️\n🎂", fontSize = 52.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(14.dp))
        if (!blown) {
            OutlinedButton(onClick = { if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) detector.startListening { blown = true } else perm.launch(Manifest.permission.RECORD_AUDIO) }, shape = RoundedCornerShape(50)) { Text("🎤 Blow into the mic", color = accent) }
            TextButton(onClick = { blown = true }) { Text("Or Tap here to Blow 🕯️", color = Color.Gray, fontSize = 12.sp) }
        }
    }
}

@Composable
private fun RoseBouquetStage(card: CardData, accent: Color, font: FontFamily, onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.verticalScroll(rememberScrollState())) {
        Text("Your Rose Bouquet 🌹", fontSize = 24.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(8.dp))
        card.roseNotes.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                pair.forEach { n -> Surface(shape = RoundedCornerShape(14.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.weight(1f)) { Text(n, fontSize = 12.sp, color = Color(0xFF4A1525), textAlign = TextAlign.Center, modifier = Modifier.padding(8.dp)) } }
            }
        }
        Text("💐🌹🌸", fontSize = 60.sp, modifier = Modifier.padding(vertical = 10.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50)) { Text("Continue ❤️", color = Color.White) }
    }
}

@Composable
private fun PhotoMemoriesStage(card: CardData, accent: Color, textColor: Color, onNext: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Our Beautiful Memories 📸", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(card.photoUris) { uri ->
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(model = Uri.parse(uri), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(170.dp, 210.dp).clip(RoundedCornerShape(12.dp)))
                        Text("Precious Moment ❤️", color = textColor, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50)) { Text("Open My Letter 💌", color = Color.White) }
    }
}

@Composable
private fun EnvelopeStage(accent: Color, font: FontFamily, onOpen: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onOpen() }) {
        Text("A Message From My Heart", fontSize = 22.sp, fontFamily = font, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8F2)), elevation = CardDefaults.cardElevation(8.dp), modifier = Modifier.size(190.dp, 125.dp)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("💌", fontSize = 58.sp) }
        }
        Spacer(Modifier.height(14.dp))
        Text("Tap the envelope", fontFamily = font, fontSize = 18.sp, color = accent)
    }
}

@Composable
private fun TypewriterLetterStage(card: CardData, accent: Color, font: FontFamily, onNext: () -> Unit) {
    val full = remember(card) { "Dear ${card.recipientName},\n\nYou are ${card.bondTags.joinToString(", ")}.\n\n${card.letterText}\n\nWith love,\n${card.senderName} 💖" }
    var n by remember { mutableIntStateOf(0) }
    LaunchedEffect(full) { while (n < full.length) { delay(20); n++ } }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize()) {
        Text("A Message From My Heart ❤️", fontFamily = font, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = accent)
        Spacer(Modifier.height(8.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFCF5)), modifier = Modifier.weight(1f).fillMaxWidth().border(1.5.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))) {
            Box(Modifier.fillMaxSize().padding(16.dp)) {
                Text(full.take(n), fontFamily = font, fontSize = 17.sp, color = Color(0xFF4A1525), modifier = Modifier.verticalScroll(rememberScrollState()))
                Text("🐰🐰", fontSize = 24.sp, modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onNext, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50)) { Text("One Last Thing... 🎁", color = Color.White) }
    }
}

@Composable
private fun FinalGiftStage(card: CardData, accent: Color, font: FontFamily, onReplay: () -> Unit, onShareHtml: () -> Unit) {
    var opened by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (!opened) {
            Text("One Last Thing...", fontFamily = font, fontSize = 24.sp, color = accent, fontWeight = FontWeight.Bold)
            Text("Tap the gift", fontFamily = font, fontSize = 17.sp, color = accent)
            Spacer(Modifier.height(20.dp))
            Text("🎁", fontSize = 84.sp, modifier = Modifier.clickable { opened = true })
        } else {
            Text("🎉💖🎉", fontSize = 48.sp)
            Text("Made with Love in YO ❤️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent, fontFamily = font)
            Text("For ${card.recipientName}", color = Color.Gray)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onShareHtml, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(50)) { Text("Share Interactive Card 💌", color = Color.White) }
            TextButton(onClick = onReplay) { Text("Replay Experience ↻", color = accent) }
        }
    }
}
