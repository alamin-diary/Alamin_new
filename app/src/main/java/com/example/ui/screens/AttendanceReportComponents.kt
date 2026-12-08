package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentDailyAttendanceItem
import com.example.ui.viewmodel.StudentMonthlyAttendanceSummary

enum class ReportPeriodMode {
  DAILY,
  MONTHLY,
  YEARLY,
}

@Composable
internal fun ReportPeriodTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = tutorStatusPalette().isDark
  Surface(
    color =
      if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
      else MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(12.dp),
    border =
      when {
        selected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        isDark -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
        else -> null
      },
    shadowElevation = if (!selected && !isDark) 1.dp else 0.dp,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(role = Role.Tab, onClick = onClick),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun <T> ReportDropdownField(
  selectedLabel: String,
  options: List<Pair<T, String>>,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  val isDark = tutorStatusPalette().isDark

  Box(modifier = modifier) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(14.dp),
      border =
        if (isDark) {
          BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
        } else null,
      shadowElevation = if (isDark) 0.dp else 1.5.dp,
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 50.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable(role = Role.Button) { expanded = true },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = selectedLabel,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      options.forEach { (value, label) ->
        DropdownMenuItem(
          text = { Text(label) },
          onClick = {
            onSelect(value)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
internal fun ReportSummaryMetricCard(
  label: String,
  valueText: String,
  valueColor: Color,
  modifier: Modifier = Modifier,
) {
  val isDark = tutorStatusPalette().isDark
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border =
      if (isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
      } else null,
    shadowElevation = if (isDark) 0.dp else 1.5.dp,
    tonalElevation = 0.dp,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = valueText,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
internal fun ReportDailyLedgerTable(
  items: List<StudentDailyAttendanceItem>,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val headerBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
  val altRowBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
      } else null,
    shadowElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(headerBg)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.reportColumnRoll,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(0.18f),
        )
        Text(
          text = strings.reportColumnName,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(0.52f),
        )
        Text(
          text = strings.reportColumnStatus,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.End,
          modifier = Modifier.weight(0.30f),
        )
      }

      items.forEachIndexed { idx, item ->
        val rawRoll = item.student.roll.trim()
        val displayRoll =
          when {
            rawRoll.isBlank() -> "—"
            strings.language == AppLanguage.BENGALI -> rawRoll.toBengaliDigits()
            else -> rawRoll
          }
        val (statusText, statusColor) =
          when (item.status) {
            AttendanceStatus.PRESENT -> strings.presentLabel to statusPalette.success
            AttendanceStatus.ABSENT -> strings.absentLabel to statusPalette.danger
            null -> strings.attendanceUnmarkedLabel to statusPalette.warning
          }
        val noteText = item.record?.notes?.trim().orEmpty()

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(if (idx % 2 == 1) altRowBg else Color.Transparent)
              .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayRoll,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.18f),
          )
          Column(modifier = Modifier.weight(0.52f)) {
            Text(
              text = item.student.name,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (noteText.isNotBlank()) {
              Text(
                text = "($noteText)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          Text(
            text = statusText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.30f),
          )
        }
      }
    }
  }
}

@Composable
internal fun ReportSummaryLedgerTable(
  summaries: List<StudentMonthlyAttendanceSummary>,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val headerBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
  val altRowBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
      } else null,
    shadowElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(headerBg)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.reportColumnRoll,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(0.13f),
        )
        Text(
          text = strings.reportColumnName,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(0.35f),
        )
        Text(
          text = strings.presentLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(0.17f),
        )
        Text(
          text = strings.absentLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(0.19f),
        )
        Text(
          text = strings.reportColumnRate,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          textAlign = TextAlign.End,
          modifier = Modifier.weight(0.16f),
        )
      }

      summaries.forEachIndexed { idx, summary ->
        val rawRoll = summary.student.roll.trim()
        val displayRoll =
          when {
            rawRoll.isBlank() -> "—"
            strings.language == AppLanguage.BENGALI -> rawRoll.toBengaliDigits()
            else -> rawRoll
          }
        val rateColor =
          when {
            summary.presentCount + summary.absentCount == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
            summary.attendanceRatePercent >= 80 -> statusPalette.success
            summary.attendanceRatePercent >= 50 -> statusPalette.warning
            else -> statusPalette.danger
          }

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(if (idx % 2 == 1) altRowBg else Color.Transparent)
              .padding(horizontal = 12.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayRoll,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.13f),
          )
          Text(
            text = summary.student.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.35f),
          )
          Text(
            text = formatNumber(summary.presentCount.toLong(), strings.language),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = statusPalette.success,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.17f),
          )
          Text(
            text = formatNumber(summary.absentCount.toLong(), strings.language),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = statusPalette.danger,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.19f),
          )
          Text(
            text = "${formatNumber(summary.attendanceRatePercent.toLong(), strings.language)}%",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = rateColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.16f),
          )
        }
      }
    }
  }
}

@Composable
internal fun ReportBreakdownPillRow(
  leftText: String,
  rightText: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isDark = tutorStatusPalette().isDark
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border =
      if (isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
      } else null,
    shadowElevation = if (isDark) 0.dp else 1.dp,
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = leftText,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = rightText,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
  }
}
