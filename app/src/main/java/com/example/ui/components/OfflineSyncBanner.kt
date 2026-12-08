package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.tutorStatusPalette

@Composable
fun OfflineSyncBanner(
  isOnline: Boolean,
  hasPendingWrites: Boolean,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val showBanner = !isOnline || hasPendingWrites

  AnimatedVisibility(
    visible = showBanner,
    enter = expandVertically() + fadeIn(),
    exit = shrinkVertically() + fadeOut(),
    modifier = modifier.fillMaxWidth(),
  ) {
    val containerColor =
      if (!isOnline) statusPalette.warningContainer.copy(alpha = 0.92f)
      else statusPalette.blueContainer.copy(alpha = 0.92f)
    val contentColor = if (!isOnline) statusPalette.warning else statusPalette.blue
    val message =
      when {
        !isOnline && hasPendingWrites -> strings.offlinePendingBannerStatus
        !isOnline -> strings.offlineBannerStatus
        else -> strings.syncingBannerStatus
      }

    Surface(
      color = containerColor,
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, contentColor.copy(alpha = 0.35f)),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .testTag("offline_sync_banner"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (!isOnline) {
          Icon(
            imageVector = Icons.Rounded.CloudOff,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(16.dp),
          )
        } else {
          CircularProgressIndicator(
            modifier = Modifier.size(14.dp),
            strokeWidth = 2.dp,
            color = contentColor,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = contentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
