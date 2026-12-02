package com.yo.heartcards.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlossyHeartQrArt(qrBitmap: Bitmap?, modifier: Modifier = Modifier.size(190.dp)) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val p = Path().apply {
                moveTo(w * 0.5f, h * 0.9f)
                cubicTo(w * 0.08f, h * 0.62f, 0f, h * 0.34f, w * 0.14f, h * 0.17f)
                cubicTo(w * 0.28f, h * 0.04f, w * 0.45f, h * 0.12f, w * 0.5f, h * 0.25f)
                cubicTo(w * 0.55f, h * 0.12f, w * 0.72f, h * 0.04f, w * 0.86f, h * 0.17f)
                cubicTo(w, h * 0.34f, w * 0.92f, h * 0.62f, w * 0.5f, h * 0.9f)
                close()
            }
            drawPath(p, Brush.radialGradient(listOf(Color(0xFFFF6B8B), Color(0xFFD91E36), Color(0xFF9E0B22)), center = Offset(w * 0.38f, h * 0.3f), radius = w * 0.7f))
            drawOval(Color.White.copy(alpha = 0.35f), Offset(w * 0.18f, h * 0.16f), Size(w * 0.16f, h * 0.09f))
        }
        if (qrBitmap != null) {
            Image(bitmap = qrBitmap.asImageBitmap(), contentDescription = "QR", modifier = Modifier.size(92.dp).offset(y = (-6).dp))
        }
    }
}

@Composable
fun HeartPadlockArt(modifier: Modifier = Modifier.size(110.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawArc(Color(0xFFD0D5DD), 180f, 180f, false, Offset(w * 0.28f, h * 0.06f), Size(w * 0.44f, h * 0.42f), style = Stroke(w * 0.09f, cap = StrokeCap.Round))
        val heart = Path().apply {
            moveTo(w * 0.5f, h * 0.92f)
            cubicTo(w * 0.12f, h * 0.7f, w * 0.08f, h * 0.46f, w * 0.22f, h * 0.34f)
            cubicTo(w * 0.34f, h * 0.24f, w * 0.46f, h * 0.32f, w * 0.5f, h * 0.42f)
            cubicTo(w * 0.54f, h * 0.32f, w * 0.66f, h * 0.24f, w * 0.78f, h * 0.34f)
            cubicTo(w * 0.92f, h * 0.46f, w * 0.88f, h * 0.7f, w * 0.5f, h * 0.92f)
            close()
        }
        drawPath(heart, Brush.radialGradient(listOf(Color(0xFFFF8FB1), Color(0xFFE91E63)), center = Offset(w * 0.4f, h * 0.45f), radius = w * 0.6f))
        drawCircle(Color(0xFF4A1525), w * 0.055f, Offset(w * 0.5f, h * 0.58f))
        drawRoundRect(Color(0xFF4A1525), Offset(w * 0.47f, h * 0.6f), Size(w * 0.06f, h * 0.14f), CornerRadius(4f))
        // Gold key
        drawLine(Color(0xFFFFD166), Offset(w * 0.54f, h * 0.58f), Offset(w * 0.88f, h * 0.36f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFD166), w * 0.09f, Offset(w * 0.89f, h * 0.35f), style = Stroke(w * 0.045f))
    }
}

@Composable
fun CuteBearPandaCakeArt(modifier: Modifier = Modifier.size(210.dp, 155.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        // Bunting flags
        val flagColors = listOf(Color(0xFFFF6B8B), Color(0xFFFFD166), Color(0xFF6BCB77), Color(0xFF4D96FF), Color(0xFFFF8FB1))
        drawLine(Color(0xFF8D6E63), Offset(w * 0.05f, h * 0.08f), Offset(w * 0.95f, h * 0.08f), strokeWidth = 3f)
        for (i in 0..4) {
            val fx = w * (0.12f + i * 0.18f)
            val tri = Path().apply { moveTo(fx, h * 0.08f); lineTo(fx + w * 0.1f, h * 0.08f); lineTo(fx + w * 0.05f, h * 0.2f); close() }
            drawPath(tri, flagColors[i])
        }
        // Left Brown Bear
        drawCircle(Color(0xFFA67B5B), w * 0.06f, Offset(w * 0.19f, h * 0.34f))
        drawCircle(Color(0xFFA67B5B), w * 0.06f, Offset(w * 0.35f, h * 0.34f))
        drawCircle(Color(0xFFC49A76), w * 0.13f, Offset(w * 0.27f, h * 0.48f))
        drawCircle(Color(0xFF3E2723), w * 0.018f, Offset(w * 0.23f, h * 0.47f))
        drawCircle(Color(0xFF3E2723), w * 0.018f, Offset(w * 0.31f, h * 0.47f))
        drawCircle(Color(0xFFFF8FB1), w * 0.025f, Offset(w * 0.2f, h * 0.52f))
        drawCircle(Color(0xFFFF8FB1), w * 0.025f, Offset(w * 0.34f, h * 0.52f))
        val hat1 = Path().apply { moveTo(w * 0.22f, h * 0.35f); lineTo(w * 0.32f, h * 0.35f); lineTo(w * 0.27f, h * 0.2f); close() }
        drawPath(hat1, Color(0xFFFF5C8A))
        // Right White Panda
        drawCircle(Color(0xFF3A3A3A), w * 0.06f, Offset(w * 0.65f, h * 0.34f))
        drawCircle(Color(0xFF3A3A3A), w * 0.06f, Offset(w * 0.81f, h * 0.34f))
        drawCircle(Color.White, w * 0.13f, Offset(w * 0.73f, h * 0.48f))
        drawCircle(Color(0xFF3A3A3A), w * 0.032f, Offset(w * 0.68f, h * 0.47f))
        drawCircle(Color(0xFF3A3A3A), w * 0.032f, Offset(w * 0.78f, h * 0.47f))
        drawCircle(Color(0xFFFF8FB1), w * 0.025f, Offset(w * 0.65f, h * 0.53f))
        drawCircle(Color(0xFFFF8FB1), w * 0.025f, Offset(w * 0.81f, h * 0.53f))
        val hat2 = Path().apply { moveTo(w * 0.68f, h * 0.35f); lineTo(w * 0.78f, h * 0.35f); lineTo(w * 0.73f, h * 0.2f); close() }
        drawPath(hat2, Color(0xFF4D96FF))
        // Center Birthday Cake
        drawRoundRect(Color(0xFFFFB3C6), Offset(w * 0.31f, h * 0.65f), Size(w * 0.38f, h * 0.26f), CornerRadius(18f))
        drawRoundRect(Color(0xFFFFE5EC), Offset(w * 0.31f, h * 0.63f), Size(w * 0.38f, h * 0.09f), CornerRadius(14f))
        drawRoundRect(Color(0xFFFF4D6D), Offset(w * 0.485f, h * 0.48f), Size(w * 0.03f, h * 0.15f), CornerRadius(4f))
        drawOval(Color(0xFFFFD166), Offset(w * 0.475f, h * 0.38f), Size(w * 0.05f, h * 0.1f))
    }
}

@Composable
fun PastelBalloonArt(color: Color, popped: Boolean, word: String, accent: Color, font: FontFamily, onClick: () -> Unit) {
    val bob by rememberInfiniteTransition(label = "b").animateFloat(-4f, 4f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    Box(Modifier.size(92.dp, 112.dp), contentAlignment = Alignment.Center) {
        if (!popped) {
            Canvas(Modifier.fillMaxSize().offset(y = bob.dp)) {
                val w = size.width; val h = size.height
                drawOval(Brush.radialGradient(listOf(Color.White.copy(0.6f), color), Offset(w * 0.36f, h * 0.25f), w * 0.55f), Offset(w * 0.16f, h * 0.06f), Size(w * 0.68f, h * 0.58f))
                drawOval(Color.White.copy(alpha = 0.5f), Offset(w * 0.28f, h * 0.14f), Size(w * 0.14f, h * 0.2f))
                val ribbon = Path().apply {
                    moveTo(w * 0.5f, h * 0.65f)
                    cubicTo(w * 0.38f, h * 0.76f, w * 0.62f, h * 0.84f, w * 0.48f, h * 0.96f)
                }
                drawPath(ribbon, color.copy(alpha = 0.9f), style = Stroke(3.5f, cap = StrokeCap.Round))
            }
        } else {
            Text(word, color = accent, fontFamily = font, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CandleCakeArt(isBlown: Boolean, modifier: Modifier = Modifier.size(160.dp)) {
    val flicker by rememberInfiniteTransition(label = "f").animateFloat(0.88f, 1.15f, infiniteRepeatable(tween(260), RepeatMode.Reverse), label = "fl")
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawOval(Color(0xFFE0E0E0), Offset(w * 0.12f, h * 0.76f), Size(w * 0.76f, h * 0.14f))
        drawRoundRect(Color(0xFF5D3A29), Offset(w * 0.22f, h * 0.54f), Size(w * 0.56f, h * 0.28f), CornerRadius(24f))
        drawRoundRect(Color(0xFFFFF8E7), Offset(w * 0.22f, h * 0.52f), Size(w * 0.56f, h * 0.12f), CornerRadius(20f))
        drawRoundRect(Color(0xFF9E1930), Offset(w * 0.47f, h * 0.29f), Size(w * 0.06f, h * 0.24f), CornerRadius(6f))
        if (!isBlown) {
            drawCircle(Color(0x55FFD166), w * 0.16f * flicker, Offset(w * 0.5f, h * 0.2f))
            drawOval(Color(0xFFFFB703), Offset(w * 0.45f, h * 0.12f), Size(w * 0.1f, h * 0.15f * flicker))
            drawOval(Color(0xFFFFF3B0), Offset(w * 0.475f, h * 0.16f), Size(w * 0.05f, h * 0.09f * flicker))
        }
    }
}

@Composable
fun RoseBouquetArt(modifier: Modifier = Modifier.size(150.dp, 130.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val wrap = Path().apply { moveTo(w * 0.25f, h * 0.42f); lineTo(w * 0.75f, h * 0.42f); lineTo(w * 0.54f, h * 0.94f); lineTo(w * 0.46f, h * 0.94f); close() }
        drawPath(wrap, Color(0xFFEAD2AC))
        listOf(Offset(0.36f, 0.34f), Offset(0.5f, 0.26f), Offset(0.64f, 0.34f), Offset(0.42f, 0.44f), Offset(0.58f, 0.44f)).forEach { o ->
            drawCircle(Color(0xFFC9184A), w * 0.11f, Offset(w * o.x, h * o.y))
            drawCircle(Color(0xFFFF4D6D), w * 0.055f, Offset(w * o.x, h * o.y))
        }
        drawRoundRect(Color(0xFFD90429), Offset(w * 0.41f, h * 0.66f), Size(w * 0.18f, h * 0.07f), CornerRadius(8f))
    }
}

@Composable
fun SealedEnvelopeArt(modifier: Modifier = Modifier.size(180.dp, 120.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawRoundRect(Color(0xFFFFFBF4), Offset.Zero, size, CornerRadius(18f))
        val flap = Path().apply { moveTo(0f, 0f); lineTo(w, 0f); lineTo(w * 0.5f, h * 0.56f); close() }
        drawPath(flap, Color(0xFFFFD6E0))
        drawLine(Color(0xFFD4AF37), Offset(0f, 0f), Offset(w * 0.5f, h * 0.56f), 4f)
        drawLine(Color(0xFFD4AF37), Offset(w, 0f), Offset(w * 0.5f, h * 0.56f), 4f)
        drawCircle(Color(0xFFE91E63), w * 0.08f, Offset(w * 0.5f, h * 0.55f))
    }
}

@Composable
fun CuteGiftBoxArt(modifier: Modifier = Modifier.size(120.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        drawRoundRect(Color(0xFFFFB3C6), Offset(w * 0.16f, h * 0.36f), Size(w * 0.68f, h * 0.54f), CornerRadius(16f))
        drawRoundRect(Color(0xFFFF85A2), Offset(w * 0.12f, h * 0.28f), Size(w * 0.76f, h * 0.15f), CornerRadius(12f))
        drawRect(Color(0xFFE91E63), Offset(w * 0.45f, h * 0.28f), Size(w * 0.1f, h * 0.62f))
        drawCircle(Color(0xFFE91E63), w * 0.11f, Offset(w * 0.39f, h * 0.22f), style = Stroke(8f))
        drawCircle(Color(0xFFE91E63), w * 0.11f, Offset(w * 0.61f, h * 0.22f), style = Stroke(8f))
    }
}
