package com.yo.heartcards.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.yo.heartcards.data.ContentRepository
import com.yo.heartcards.model.*
import com.yo.heartcards.ui.theme.*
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
            delay(1600)
            step = when {
                card.showCountdown -> 1
                card.usePasscode -> 2
                else -> 3
            }
        }
    }

    val theme = card.themeStyle
    val isDark = theme.bgTopHex == 0xFF2D1B3D || theme.bgTopHex == 0xFF3E1F2B
    val primaryText = if (isDark) Color.White else Color(0xFF4A1525)
    val accent = Color(theme.accentHex)
    val fontFamily = card.fontStyle.toComposeFontFamily()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF2E0B1C), Color(0xFF14070E))))
    ) {
        if (!isFullscreen) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Text("Preview • Free Access", color = Color.White, fontWeight = FontWeight.Bold)
                TextButton(onClick = {
                    onSaveToHistory(card)
                    Toast.makeText(context, "Card saved in My Cards!", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Save", color = Color(0xFFFF85A2), fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = if (isFullscreen) 0.dp else 24.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(if (isFullscreen) 0.dp else 32.dp))
                .background(Brush.verticalGradient(listOf(Color(theme.bgTopHex), Color(theme.bgBottomHex))))
        ) {
            FloatingHeartsBackground(accent)

            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { isMuted = !isMuted },
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000))
                ) {
                    Icon(if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { isFullscreen = !isFullscreen },
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0x66000000))
                ) {
                    Icon(if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                when (step) {
                    0 -> QrOpeningStage(card, accent)
                    1 -> CountdownStage(card, accent, primaryText) {
                        step = if (card.usePasscode) 2 else 3
                    }
                    2 -> PasscodeStage(card.passcode, accent, primaryText) { step = 3 }
                    3 -> GreetingIntroStage(card, accent, fontFamily) { step = 4 }
                    4 -> BearYesNoStage(card, accent, fontFamily) { step = 5 }
                    5 -> BalloonsStage(accent, fontFamily) { step = 6 }
                    6 -> CandleBlowStage(accent, fontFamily) { step = 7 }
                    7 -> RoseBouquetStage(card, accent, fontFamily) {
                        step = if (card.photoUris.isNotEmpty()) 8 else 9
                    }
                    8 -> PhotoMemoriesStage(card, accent, primaryText) { step = 9 }
                    9 -> EnvelopeStage(accent, fontFamily) { step = 10 }
                    10 -> TypewriterLetterStage(card, accent, fontFamily) { step = 11 }
                    else -> FinalGiftStage(card, accent, fontFamily, onReplay = { step = 0 }, onShareHtml = {
                        onSaveToHistory(card)
                        MediaAndShareUtils.shareInteractiveHtmlCard(context, card)
                    })
                }
            }

            IconButton(
                onClick = { isPaused = !isPaused },
                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp).size(36.dp).clip(CircleShape).background(Color(0x77000000))
            ) {
                Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, null, tint = Color.White)
            }
        }

        if (!isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A141C))
                    .padding(12.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardThemeStyle.entries) { style ->
                        FilterChip(
                            selected = card.themeStyle == style,
                            onClick = { onUpdateTheme(style) },
                            label = { Text("${style.emoji} ${style.title}") }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            onSaveToHistory(card)
                            val bmp = MediaAndShareUtils.renderStaticCardBitmap(
                                context,
                                StaticCardDesign(
                                    category = card.experienceType.title,
                                    headline = "For ${card.recipientName}",
                                    bodyText = card.letterText,
                                    sender = card.senderName,
                                    theme = card.themeStyle,
                                    font = card.fontStyle,
                                    photoUri = card.photoUris.firstOrNull()
                                )
                            )
                            val ok = MediaAndShareUtils.saveBitmapToGallery(context, bmp, card.recipientName)
                            Toast.makeText(context, if (ok) "Saved to Gallery! ❤️" else "Save failed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save PNG Free", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            onSaveToHistory(card)
                            MediaAndShareUtils.shareInteractiveHtmlCard(context, card)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Text("Share Free Card ✨", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingHeartsBackground(tint: Color) {
    val transition = rememberInfiniteTransition(label = "hearts")
    val offset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart),
        label = "float"
    )
    Box(modifier = Modifier.fillMaxSize()) {
        listOf(0.15f to 0.2f, 0.78f to 0.18f, 0.25f to 0.72f, 0.8f to 0.75f, 0.5f to 0.45f).forEachIndexed { i, (xFrac, yFrac) ->
            val drift = ((yFrac - offset + (i * 0.15f)) % 1f + 1f) % 1f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.TopStart)
                    .offset(x = (xFrac * 260).dp, y = (drift * 480).dp)
            ) {
                Text("♥", color = tint.copy(alpha = 0.28f), fontSize = (18 + (i % 3) * 8).sp)
            }
        }
    }
}

@Composable
private fun QrOpeningStage(card: CardData, accent: Color) {
    val qrBmp = remember(card.id) { MediaAndShareUtils.generateQrBitmap("YO://card/${card.id}/${card.recipientName}") }
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
            Text("${card.recipientName}'s ${card.experienceType.title}!", color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier.size(180.dp).clip(CircleShape).background(Color(0xFFD91E36)),
                contentAlignment = Alignment.Center
            ) {
                Image(bitmap = qrBmp.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(120.dp))
            }
            Spacer(Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = accent, strokeWidth = 2.dp)
            Text("Opening...", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CountdownStage(card: CardData, accent: Color, textColor: Color, onPeek: () -> Unit) {
    val (days, hrs, mins) = remember(card.day, card.month) {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.MONTH, ContentRepository.months.indexOf(card.month).coerceAtLeast(0))
            set(Calendar.DAY_OF_MONTH, card.day.coerceIn(1, 28))
            if (before(now)) add(Calendar.YEAR, 1)
        }
        val diff = (target.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        val d = diff / (1000 * 60 * 60 * 24)
        val h = (diff / (1000 * 60 * 60)) % 24
        val m = (diff / (1000 * 60)) % 60
        Triple(d, h, m)
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("SOMEONE CRAFTED SOMETHING MAGICAL FOR", fontSize = 11.sp, color = accent, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(card.recipientName, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = accent, fontFamily = card.fontStyle.toComposeFontFamily(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))
        Text("THE MAGIC BEGINS IN", fontSize = 11.sp, color = textColor)
        Text(String.format(Locale.US, "%02d : %02d : %02d", days, hrs, mins), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = accent)
        Text("DAYS     HRS     MIN", fontSize = 11.sp, color = textColor)
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onPeek, shape = RoundedCornerShape(50)) {
            Text("Can't wait? Peek now →", color = accent, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PasscodeStage(expected: String, accent: Color, textColor: Color, onUnlocked: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🔐", fontSize = 48.sp)
        Text("ENTER PASSCODE", color = textColor, fontWeight = FontWeight.Bold)
        Text("Hint: $expected (Free preview)", color = Color.Gray, fontSize = 11.sp)
