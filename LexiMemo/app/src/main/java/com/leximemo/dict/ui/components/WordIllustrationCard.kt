package com.leximemo.dict.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun WordIllustrationCard(
    word: String,
    topic: String,
    illustrationKey: String,
    customImageUri: String?,
    onPickImage: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customBitmap = remember(customImageUri) {
        if (customImageUri.isNullOrBlank()) null
        else runCatching {
            context.contentResolver.openInputStream(Uri.parse(customImageUri))?.use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val palette = remember(illustrationKey) {
        when (illustrationKey) {
            "nature" -> listOf(Color(0xFFE3F4EC), Color(0xFFC2E7D6), Color(0xFF1A7A58))
            "light" -> listOf(Color(0xFFFFF5DC), Color(0xFFFEE2A0), Color(0xFFC77B0D))
            "motion" -> listOf(Color(0xFFE1F1FA), Color(0xFFC2E2F5), Color(0xFF14679E))
            "finance" -> listOf(Color(0xFFE8F3E8), Color(0xFFCDE6CD), Color(0xFF287336))
            "mind" -> listOf(Color(0xFFEDE9FA), Color(0xFFD9CFF5), Color(0xFF563BB3))
            "heart" -> listOf(Color(0xFFFCE9EC), Color(0xFFF8CFD6), Color(0xFFB8354B))
            "time" -> listOf(Color(0xFFE7EEF6), Color(0xFFCEDDEE), Color(0xFF2D5580))
            "art" -> listOf(Color(0xFFFDF0E6), Color(0xFFFAD8BF), Color(0xFFC95A1C))
            "audio" -> listOf(Color(0xFFE4F4F4), Color(0xFFC0E6E6), Color(0xFF0F6B6B))
            else -> listOf(Color(0xFFE6F2F2), Color(0xFFCAE3E3), Color(0xFF0F5C5C))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(palette[0], palette[1])))
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Ảnh minh họa cho $word",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                        )
                    )
            )
        } else {
            OfflineSceneCanvas(
                illustrationKey = illustrationKey,
                accentColor = palette[2],
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = topic.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (customBitmap != null) Color.White.copy(alpha = 0.9f) else palette[2],
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (customBitmap != null) "Ảnh cá nhân đã gắn" else "Minh họa trực quan offline",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (customBitmap != null) Color.White else palette[2].copy(alpha = 0.8f)
                )
            }

            if (onPickImage != null) {
                FilledTonalButton(
                    onClick = onPickImage,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (customBitmap != null) " Đổi ảnh" else " Gắn ảnh",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineSceneCanvas(
    illustrationKey: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val soft = accentColor.copy(alpha = 0.16f)
        val medium = accentColor.copy(alpha = 0.32f)

        // Subtle decorative circles
        drawCircle(color = soft, radius = h * 0.65f, center = Offset(w * 0.84f, h * 0.25f))
        drawCircle(color = soft, radius = h * 0.38f, center = Offset(w * 0.12f, h * 0.15f))

        val cx = w * 0.5f
        val cy = h * 0.42f

        when (illustrationKey) {
            "nature" -> {
                val hill = Path().apply {
                    moveTo(0f, h * 0.78f)
                    quadraticTo(w * 0.28f, h * 0.35f, w * 0.56f, h * 0.72f)
                    quadraticTo(w * 0.78f, h * 0.42f, w, h * 0.74f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(hill, color = medium)
                drawCircle(color = accentColor.copy(alpha = 0.55f), radius = 22f, center = Offset(w * 0.72f, h * 0.28f))
            }
            "light" -> {
                drawCircle(color = accentColor.copy(alpha = 0.22f), radius = 52f, center = Offset(cx, cy))
                drawCircle(color = accentColor.copy(alpha = 0.55f), radius = 26f, center = Offset(cx, cy))
                for (i in 0 until 8) {
                    val angle = i * (Math.PI / 4.0)
                    val sx = cx + (36f * kotlin.math.cos(angle)).toFloat()
                    val sy = cy + (36f * kotlin.math.sin(angle)).toFloat()
                    val ex = cx + (56f * kotlin.math.cos(angle)).toFloat()
                    val ey = cy + (56f * kotlin.math.sin(angle)).toFloat()
                    drawLine(accentColor, Offset(sx, sy), Offset(ex, ey), strokeWidth = 5f, cap = StrokeCap.Round)
                }
            }
            "audio" -> {
                val bars = listOf(0.22f, 0.48f, 0.75f, 0.55f, 0.88f, 0.42f, 0.65f, 0.30f)
                val barW = 12f
                val gap = 14f
                val startX = cx - ((bars.size * (barW + gap)) / 2f)
                bars.forEachIndexed { idx, ratio ->
                    val bh = h * 0.5f * ratio
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.65f),
                        topLeft = Offset(startX + idx * (barW + gap), cy - bh / 2f),
                        size = Size(barW, bh),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            "time" -> {
                drawCircle(color = accentColor, radius = 38f, center = Offset(cx, cy), style = Stroke(width = 6f))
                drawLine(accentColor, Offset(cx, cy), Offset(cx, cy - 22f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx, cy), Offset(cx + 18f, cy + 8f), strokeWidth = 5f, cap = StrokeCap.Round)
            }
            "growth", "finance" -> {
                val heights = listOf(0.24f, 0.38f, 0.54f, 0.72f)
                val bw = 22f
                val gap = 16f
                val sx = cx - ((heights.size * (bw + gap)) / 2f)
                heights.forEachIndexed { i, r ->
                    val bh = h * 0.56f * r
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.35f + i * 0.16f),
                        topLeft = Offset(sx + i * (bw + gap), h * 0.68f - bh),
                        size = Size(bw, bh),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            "balance" -> {
                drawLine(accentColor, Offset(cx - 58f, cy), Offset(cx + 58f, cy), strokeWidth = 6f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx, cy - 22f), Offset(cx, cy + 32f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawCircle(color = medium, radius = 18f, center = Offset(cx - 48f, cy + 16f))
                drawCircle(color = medium, radius = 18f, center = Offset(cx + 48f, cy + 16f))
            }
            else -> {
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.25f),
                    topLeft = Offset(cx - 46f, cy - 30f),
                    size = Size(92f, 62f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawLine(accentColor, Offset(cx, cy - 30f), Offset(cx, cy + 32f), strokeWidth = 5f)
                drawLine(accentColor, Offset(cx - 32f, cy - 12f), Offset(cx - 10f, cy - 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx - 32f, cy + 4f), Offset(cx - 12f, cy + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + 10f, cy - 12f), Offset(cx + 32f, cy - 12f), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(accentColor, Offset(cx + 10f, cy + 4f), Offset(cx + 28f, cy + 4f), strokeWidth = 4f, cap = StrokeCap.Round)
            }
        }
    }
}
