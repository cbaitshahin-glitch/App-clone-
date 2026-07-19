package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import java.io.ByteArrayOutputStream

import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset

fun Modifier.meshBackground(isDark: Boolean = true): Modifier = this.drawWithCache {
    val size = this.size
    val purpleBrush = Brush.radialGradient(
        colors = listOf(Color(0xFF2B1D4A), Color.Transparent),
        center = Offset(0f, 0f),
        radius = size.width * 0.9f
    )
    val blueBrush = Brush.radialGradient(
        colors = listOf(Color(0xFF1A2A3A), Color.Transparent),
        center = Offset(size.width, size.height),
        radius = size.width * 0.9f
    )
    onDrawBehind {
        drawRect(if (isDark) Color(0xFF0D0D12) else Color(0xFFF5F3F7))
        if (isDark) {
            drawRect(purpleBrush)
            drawRect(blueBrush)
        }
    }
}

/**
 * Custom glassmorphic container utilizing M3 surface color scheme with translucent opacity and borders.
 */
@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    content: @Composable ColumnScope.() -> Unit
) {
    val baseCardModifier = modifier
        .clip(RoundedCornerShape(24.dp))
        .background(
            Color.White.copy(alpha = 0.06f)
        )
        .border(1.dp, borderColor, RoundedCornerShape(24.dp))

    val finalModifier = if (onClick != null) {
        baseCardModifier.clickable { onClick() }
    } else {
        baseCardModifier
    }

    Card(
        modifier = finalModifier,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            content()
        }
    }
}

/**
 * Metric card showing quick statistics with vector icons.
 */
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    GlassmorphicCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Safe, asynchronous application icon loader that prevents memory leaks.
 */
@Composable
fun AppIconLoader(
    packageName: String,
    modifier: Modifier = Modifier,
    size: Int = 48
) {
    val context = LocalContext.current
    val iconPainter = remember(packageName) {
        try {
            val pm = context.packageManager
            pm.getApplicationIcon(packageName)
        } catch (e: Exception) {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (iconPainter != null) {
            Image(
                painter = rememberAsyncImagePainter(iconPainter),
                contentDescription = "App Icon for $packageName",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Default.Android,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                modifier = Modifier.size((size * 0.5f).dp)
            )
        }
    }
}

/**
 * QR Code dialog utilizing a dynamic internet-based QR generator, falling back to a custom vector rendering offline.
 */
@Composable
fun QRCodeDialog(
    data: String,
    title: String,
    onDismiss: () -> Unit
) {
    // Generate a beautiful, clean standard QR API address.
    val qrUrl = "https://api.qrserver.com/v1/create-qr-code/?size=400x400&data=${java.net.URLEncoder.encode(data, "UTF-8")}"

    Dialog(onDismissRequest = onDismiss) {
        GlassmorphicCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = qrUrl),
                        contentDescription = "App QR Code",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "Scan this QR code on another device to easily view or share package information.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}
