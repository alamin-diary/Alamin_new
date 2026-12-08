package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.CircularProgressRing
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatIsoDateShortDayAndMonth
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentMonthlyAttendanceSummary

internal enum class AttendanceViewMode {
  DAILY,
  MONTHLY,
}

@Composable
internal fun AttendanceModeToggleRow(
  selectedDateKey: String,
  todayKey: String,
  onJumpToToday: () -> Unit,
  onOpenReport: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val isToday = selectedDateKey == todayKey

  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      shape = RoundedCornerShape(50),
      modifier =
        Modifier.clip(RoundedCornerShape(50))
          .clickable(enabled = !isToday, role = Role.Button, onClick = onJumpToToday)
          .testTag("attendance_daily_status_pill"),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      ) {
        Box(
          modifier =
            Modifier.size(8.dp)
              .clip(CircleShape)
              .background(
                if (isToday) statusPalette.success else MaterialTheme.colorScheme.primary,
              ),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
          text =
            if (isToday) strings.attendanceTodayLedgerPill
            else strings.attendanceSelectedDayPill,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
      shape = RoundedCornerShape(50),
    ) {
      Row(modifier = Modifier.padding(3.dp)) {
        AttendanceModeSegmentPill(
          label = strings.attendanceDailyModeTab,
          selected = true,
          onClick = {},
          modifier = Modifier.testTag("attendance_mode_daily"),
        )
        AttendanceModeSegmentPill(
          label = strings.attendanceReportModeTab,
          selected = false,
          onClick = onOpenReport,
          modifier = Modifier.testTag("attendance_mode_report"),
        )
      }
    }
  }
}

@Composable
private fun AttendanceModeSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
    shadowElevation = if (selected) 1.dp else 0.dp,
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(role = Role.Tab, onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
    )
  }
}

@Composable
internal fun MonthlyAttendanceSummaryCard(
  studentCount: Int,
  totalClassDays: Int,
  totalPresent: Int,
  totalAbsent: Int,
  averageRatePercent: Int,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation =
      CardDefaults.elevatedCardElevation(
        defaultElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
      ),
    modifier = Modifier.fillMaxWidth().testTag("monthly_attendance_summary_card"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CircularProgressRing(
        percent = averageRatePercent,
        language = strings.language,
        activeColor = statusPalette.success,
        size = 72.dp,
        strokeWidth = 8.dp,
      )

      Spacer(modifier = Modifier.width(16.dp))

      Row(
        modifier = Modifier.weight(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text =
              "${strings.totalStudentsLabel}: ${formatNumber(studentCount.toLong(), strings.language)} ${strings.attendanceStudentsUnit}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text =
              "${strings.attendanceTotalClassesPrefix}: ${formatNumber(totalClassDays.toLong(), strings.language)} ${strings.attendanceDaysSuffix}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = strings.attendanceAvgRateLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
          Surface(
            color = statusPalette.successContainer,
            shape = RoundedCornerShape(50),
          ) {
            Text(
              text =
                "${strings.presentLabel}: ${formatNumber(totalPresent.toLong(), strings.language)}${strings.attendanceTimesSuffix}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = statusPalette.success,
              maxLines = 1,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "${strings.absentLabel}: ${formatNumber(totalAbsent.toLong(), strings.language)}${strings.attendanceTimesSuffix}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = statusPalette.danger,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
internal fun MonthlyClassFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (selected) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
    )
  }
}

private val MonthlyCardShape = RoundedCornerShape(18.dp)

@Composable
internal fun StudentMonthlyAttendanceCard(
  summary: StudentMonthlyAttendanceSummary,
  onOpenDateInDaily: (String) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  var isExpanded by rememberSaveable(summary.student.id) { mutableStateOf(false) }

  val subtitleLine =
    remember(summary.student.roll, summary.student.className, strings.language) {
      val trimmedRoll = summary.student.roll.trim()
      val displayRoll =
        if (strings.language == AppLanguage.BENGALI) trimmedRoll.toBengaliDigits() else trimmedRoll
      listOfNotNull(
        displayRoll.takeIf { it.isNotBlank() }?.let { "${strings.rollBadgePrefix} $it" },
        summary.student.className.takeIf { it.isNotBlank() },
      ).joinToString(" • ")
    }

  val rateColors =
    when {
      summary.presentCount + summary.absentCount == 0 ->
        MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
      summary.attendanceRatePercent >= 80 ->
        statusPalette.successContainer to statusPalette.success
      summary.attendanceRatePercent >= 50 ->
        statusPalette.warningContainer to statusPalette.warning
      else -> statusPalette.dangerContainer to statusPalette.danger
    }

  Card(
    onClick = { isExpanded = !isExpanded },
    shape = MonthlyCardShape,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation =
      CardDefaults.cardElevation(
        defaultElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
      ),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
      } else null,
    modifier =
      Modifier.fillMaxWidth().testTag("monthly_attendance_card_${summary.student.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AvatarInitialsBadge(
          name = summary.student.name,
          size = 44.dp,
          cornerRadius = 22.dp,
          photoBase64 = summary.student.photoBase64,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = summary.student.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (subtitleLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = subtitleLine,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
          val chevronRotation by
            animateFloatAsState(
              targetValue = if (isExpanded) 180f else 0f,
              animationSpec = tween(180),
              label = "monthlyCardChevron",
            )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Surface(
              color = rateColors.first,
              shape = RoundedCornerShape(50),
              border = BorderStroke(1.dp, rateColors.second.copy(alpha = 0.35f)),
            ) {
              Text(
                text = "${formatNumber(summary.attendanceRatePercent.toLong(), strings.language)}%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = rateColors.second,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription =
                if (isExpanded) strings.homeCollapseListLabel else strings.homeExpandListLabel,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp).rotate(chevronRotation),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text =
              "${formatNumber(summary.presentCount.toLong(), strings.language)} ${strings.presentLabel} • ${formatNumber(summary.absentCount.toLong(), strings.language)} ${strings.absentLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
          )
        }
      }

      AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          shape = RoundedCornerShape(12.dp),
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
              .testTag("monthly_attendance_details_${summary.student.id}"),
        ) {
          if (summary.records.isEmpty()) {
            Text(
              text = strings.attendanceNoStudentMonthlyHistory,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            )
          } else {
            LazyRow(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              itemsIndexed(
                summary.records,
                key = { _, rec -> "${rec.dateKey}_${rec.studentId}" },
              ) { index, record ->
                if (index > 0) {
                  Box(
                    modifier =
                      Modifier.width(1.dp)
                        .height(34.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                  )
                }
                val (dayStr, monthShort) =
                  remember(record.dateKey, strings.language) {
                    formatIsoDateShortDayAndMonth(record.dateKey, strings.language)
                  }
                val isPresent = record.status == AttendanceStatus.PRESENT.name
                val statusLabel =
                  if (isPresent) strings.presentLabel else strings.absentLabel
                val noteSuffix =
                  record.notes.trim().takeIf { it.isNotEmpty() }?.let { " ($it)" } ?: ""
                Column(
                  modifier =
                    Modifier.widthIn(min = 108.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .clickable(role = Role.Button) { onOpenDateInDaily(record.dateKey) }
                      .padding(horizontal = 10.dp, vertical = 4.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = dayStr,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier =
                        Modifier.size(7.dp)
                          .clip(CircleShape)
                          .background(
                            if (isPresent) statusPalette.success else statusPalette.danger,
                          ),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                      text =
                        if (monthShort.isNotEmpty()) "$monthShort: $statusLabel$noteSuffix"
                        else "$statusLabel$noteSuffix",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}
