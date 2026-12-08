package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.formatNumber
import java.io.File
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object AvatarBitmapCache {
  private val cache = LruCache<String, ImageBitmap>(64)

  fun get(key: String): ImageBitmap? = synchronized(cache) { cache.get(key) }

  fun put(key: String, bitmap: ImageBitmap) {
    synchronized(cache) { cache.put(key, bitmap) }
  }
}

private fun calculateInSampleSize(
  rawWidth: Int,
  rawHeight: Int,
  reqSizePx: Int,
): Int {
  var inSampleSize = 1
  if (rawHeight > reqSizePx || rawWidth > reqSizePx) {
    val halfHeight = rawHeight / 2
    val halfWidth = rawWidth / 2
    while ((halfHeight / inSampleSize) >= reqSizePx && (halfWidth / inSampleSize) >= reqSizePx) {
      inSampleSize *= 2
    }
  }
  return inSampleSize.coerceAtLeast(1)
}

private fun decodeSampledBitmapFromFile(path: String, reqSizePx: Int): ImageBitmap? {
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeFile(path, bounds)
  if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
  val decodeOpts =
    BitmapFactory.Options().apply {
      inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqSizePx)
    }
  return BitmapFactory.decodeFile(path, decodeOpts)?.asImageBitmap()
}

private fun decodeSampledBitmapFromBytes(bytes: ByteArray, reqSizePx: Int): ImageBitmap? {
  val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
  BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
  if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
  val decodeOpts =
    BitmapFactory.Options().apply {
      inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, reqSizePx)
    }
  return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)?.asImageBitmap()
}

private val AVATAR_WHITESPACE_REGEX = Regex("\\s+")

private val AVATAR_PALETTE =
  listOf(
    Color(0xFF0B6B5C) to Color(0xFFD2F3EB),
    Color(0xFF2563EB) to Color(0xFFDBEAFE),
    Color(0xFFEA580C) to Color(0xFFFFEDD5),
    Color(0xFF7C3AED) to Color(0xFFEDE9FE),
    Color(0xFF0284C7) to Color(0xFFE0F2FE),
    Color(0xFF059669) to Color(0xFFD1FAE5),
  )

@Composable
fun RoundedIconBadge(
  icon: ImageVector,
  tint: Color,
  containerColor: Color,
  size: Dp = 36.dp,
  iconSize: Dp = 19.dp,
  cornerRadius: Dp = 11.dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(size)
        .clip(RoundedCornerShape(cornerRadius))
        .background(containerColor),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(iconSize),
    )
  }
}

@Composable
fun CircularProgressRing(
  percent: Int,
  language: AppLanguage,
  activeColor: Color,
  trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
  size: Dp = 84.dp,
  strokeWidth: Dp = 9.dp,
  subLabel: String? = null,
  modifier: Modifier = Modifier,
) {
  val clamped = percent.coerceIn(0, 100)
  val animatedSweep by
    animateFloatAsState(
      targetValue = (clamped / 100f) * 360f,
      animationSpec = tween(durationMillis = 550),
      label = "ringSweep",
    )

  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(size)) {
      val strokePx = strokeWidth.toPx()
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      if (clamped > 0 && animatedSweep > 0.5f) {
        drawArc(
          color = activeColor,
          startAngle = -90f,
          sweepAngle = animatedSweep,
          useCenter = false,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "${formatNumber(clamped.toLong(), language)}%",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      if (!subLabel.isNullOrBlank()) {
        Text(
          text = subLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun AvatarInitialsBadge(
  name: String,
  size: Dp = 44.dp,
  cornerRadius: Dp = 14.dp,
  photoPath: String? = null,
  photoBase64: String? = null,
  modifier: Modifier = Modifier,
) {
  val clipShape =
    remember(size, cornerRadius) {
      if (cornerRadius * 2 >= size) CircleShape else RoundedCornerShape(cornerRadius)
    }
  val targetPx = with(LocalDensity.current) { size.roundToPx() }.coerceIn(96, 384)

  if (!photoPath.isNullOrBlank()) {
    val cacheKey = remember(photoPath, targetPx) { "${photoPath}_$targetPx" }
    val cachedBitmap = remember(cacheKey) { AvatarBitmapCache.get(cacheKey) }
    val photoBitmap by
      produceState<ImageBitmap?>(initialValue = cachedBitmap, key1 = cacheKey) {
        if (cachedBitmap != null) {
          value = cachedBitmap
        } else {
          value =
            withContext(Dispatchers.IO) {
              val file = File(photoPath)
              if (file.exists()) {
                decodeSampledBitmapFromFile(file.absolutePath, targetPx)?.also { decoded ->
                  AvatarBitmapCache.put(cacheKey, decoded)
                }
              } else {
                null
              }
            }
        }
      }

    val loadedBitmap = photoBitmap
    if (loadedBitmap != null) {
      Image(
        bitmap = loadedBitmap,
        contentDescription = name,
        contentScale = ContentScale.Crop,
        modifier = modifier.size(size).clip(clipShape),
      )
      return
    }
  } else if (!photoBase64.isNullOrBlank()) {
    val cacheKey =
      remember(photoBase64, targetPx) {
        "b64_${photoBase64.length}_${photoBase64.take(24).hashCode()}_${photoBase64.takeLast(24).hashCode()}_$targetPx"
      }
    val cachedBitmap = remember(cacheKey) { AvatarBitmapCache.get(cacheKey) }
    val base64Bitmap by
      produceState<ImageBitmap?>(initialValue = cachedBitmap, key1 = cacheKey) {
        if (cachedBitmap != null) {
          value = cachedBitmap
        } else {
          value =
            withContext(Dispatchers.Default) {
              runCatching {
                val bytes = android.util.Base64.decode(photoBase64, android.util.Base64.DEFAULT)
                decodeSampledBitmapFromBytes(bytes, targetPx)?.also { decoded ->
                  AvatarBitmapCache.put(cacheKey, decoded)
                }
              }.getOrNull()
            }
        }
      }

    val loadedBitmap = base64Bitmap
    if (loadedBitmap != null) {
      Image(
        bitmap = loadedBitmap,
        contentDescription = name,
        contentScale = ContentScale.Crop,
        modifier = modifier.size(size).clip(clipShape),
      )
      return
    }
  }

  val initials =
    remember(name) {
      name
        .trim()
        .split(AVATAR_WHITESPACE_REGEX)
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
        .ifEmpty { "T" }
    }

  val colorPair =
    remember(name) {
      val idx = abs(name.hashCode()) % AVATAR_PALETTE.size
      AVATAR_PALETTE[idx]
    }
  val fg = colorPair.first
  val bg = colorPair.second

  Box(
    modifier =
      modifier
        .size(size)
        .clip(clipShape)
        .background(bg),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style =
        when {
          size >= 72.dp -> MaterialTheme.typography.headlineSmall
          size >= 52.dp -> MaterialTheme.typography.titleMedium
          else -> MaterialTheme.typography.titleSmall
        },
      fontWeight = FontWeight.Bold,
      color = fg,
    )
  }
}

@Composable
fun PremiumSectionHeader(
  icon: ImageVector,
  title: String,
  subtitle: String? = null,
  iconTint: Color = MaterialTheme.colorScheme.primary,
  iconBg: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
  trailing: (@Composable () -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      RoundedIconBadge(
        icon = icon,
        tint = iconTint,
        containerColor = iconBg,
      )
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    trailing?.invoke()
  }
}

@Composable
fun PremiumEmptyStateCard(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String? = null,
  actionIcon: ImageVector? = null,
  actionTestTag: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp),
    modifier = modifier.fillMaxWidth().widthIn(max = 460.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(72.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
            .border(
              1.dp,
              MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
              RoundedCornerShape(22.dp),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(34.dp),
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (!actionLabel.isNullOrBlank() && onAction != null) {
        Spacer(modifier = Modifier.height(20.dp))
        Button(
          onClick = onAction,
          shape = RoundedCornerShape(16.dp),
          contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
          modifier =
            Modifier.heightIn(min = 48.dp)
              .let { base -> if (actionTestTag != null) base.testTag(actionTestTag) else base },
        ) {
          if (actionIcon != null) {
            Icon(
              imageVector = actionIcon,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
          }
          Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
fun StatusPillBadge(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}
