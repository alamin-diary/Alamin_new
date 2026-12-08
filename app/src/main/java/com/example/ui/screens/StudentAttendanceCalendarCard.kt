package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.ui.components.RoundedIconBadge
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.formatIsoDateFullMonthWithWeekday
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.monthCalendarLeadingBlanksAndDays
import com.example.ui.i18n.shiftMonthKey
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.i18n.todayIsoDate
import com.example.ui.i18n.weekdayHeadersSatToFri
import com.example.ui.theme.tutorStatusPalette
import java.util.Locale

@Composable
internal fun StudentAttendanceCalendarCard(
  studentId: String,
  records: List<AttendanceRecord>,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val todayKey = remember { todayIsoDate() }
  val initialMonth = remember { currentMonthKey() }
  var selectedMonthKey by rememberSaveable(studentId) { mutableStateOf(initialMonth) }
  var selectedDetailDateKey by remember(studentId, selectedMonthKey) { mutableStateOf<String?>(null) }

  LaunchedEffect(studentId) {
    selectedDetailDateKey = null
  }

  val monthRecordsByDate =
    remember(records, selectedMonthKey) {
      records
        .asSequence()
        .filter { it.dateKey.startsWith("$selectedMonthKey-") }
        .associateBy { it.dateKey }
    }

  val monthPresent =
    remember(monthRecordsByDate) {
      monthRecordsByDate.values.count { it.status == AttendanceStatus.PRESENT.name }
    }
  val monthAbsent =
    remember(monthRecordsByDate) {
      monthRecordsByDate.values.count { it.status == AttendanceStatus.ABSENT.name }
    }
  val monthMarked = monthPresent + monthAbsent
  val monthRate =
    if (monthMarked > 0) {
      ((monthPresent.toDouble() / monthMarked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
      0
    }

  val (leadingBlanks, daysInMonth) =
    remember(selectedMonthKey) { monthCalendarLeadingBlanksAndDays(selectedMonthKey) }
  val calendarWeeks =
    remember(leadingBlanks, daysInMonth) {
      val cells = ArrayList<Int?>(leadingBlanks + daysInMonth + 6)
      repeat(leadingBlanks) { cells.add(null) }
      for (day in 1..daysInMonth) {
        cells.add(day)
      }
      while (cells.size % 7 != 0) {
        cells.add(null)
      }
      cells.chunked(7)
    }
  val weekdayHeaders = remember(strings.language) { weekdayHeadersSatToFri(strings.language) }
  val hasAnyNotesInMonth =
    remember(monthRecordsByDate) { monthRecordsByDate.values.any { it.notes.isNotBlank() } }

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth().testTag("profile_attendance_calendar_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header + Month Switcher
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          RoundedIconBadge(
            icon = Icons.AutoMirrored.Rounded.FactCheck,
            tint = statusPalette.blue,
            containerColor = statusPalette.blueContainer,
            size = 30.dp,
            iconSize = 16.dp,
            cornerRadius = 9.dp,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.studentMonthlyCalendarTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Surface(
          color = MaterialTheme.colorScheme.surface,
          shape = RoundedCornerShape(50),
          border =
            if (statusPalette.isDark) {
              BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
            } else null,
          shadowElevation = if (statusPalette.isDark) 0.dp else 1.dp,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
          ) {
            Box(
              modifier =
                Modifier.size(28.dp)
                  .clip(CircleShape)
                  .clickable(role = Role.Button) {
                    selectedMonthKey = shiftMonthKey(selectedMonthKey, -1)
                  }
                  .testTag("profile_calendar_prev_month"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = strings.previousMonthContentDesc,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }

            Text(
              text = formatMonthKey(selectedMonthKey, strings.language),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 4.dp),
            )

            Box(
              modifier =
                Modifier.size(28.dp)
                  .clip(CircleShape)
                  .clickable(role = Role.Button) {
                    selectedMonthKey = shiftMonthKey(selectedMonthKey, 1)
                  }
                  .testTag("profile_calendar_next_month"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = strings.nextMonthContentDesc,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // Summary Strip (Present • Absent + Rate Badge)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (monthMarked == 0) {
          Text(
            text = strings.studentNoMonthAttendanceYet,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          val presentStr = formatNumber(monthPresent.toLong(), strings.language)
          val absentStr = formatNumber(monthAbsent.toLong(), strings.language)
          Text(
            text =
              buildAnnotatedString {
                withStyle(
                  SpanStyle(
                    color = statusPalette.success,
                    fontWeight = FontWeight.Bold,
                  )
                ) {
                  append("${strings.presentLabel}: $presentStr")
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                  append("  •  ")
                }
                withStyle(
                  SpanStyle(
                    color = statusPalette.danger,
                    fontWeight = FontWeight.Bold,
                  )
                ) {
                  append("${strings.absentLabel}: $absentStr")
                }
              },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )

          val (rateBg, rateFg) =
            when {
              monthRate >= 80 -> statusPalette.successContainer to statusPalette.success
              monthRate >= 50 -> statusPalette.warningContainer to statusPalette.warning
              else -> statusPalette.dangerContainer to statusPalette.danger
            }
          StatusPillBadge(
            text = "${formatNumber(monthRate.toLong(), strings.language)}%",
            containerColor = rateBg,
            contentColor = rateFg,
          )
        }
      }

      // Weekday Headers (Sat -> Fri)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        weekdayHeaders.forEachIndexed { idx, dayName ->
          Text(
            text = dayName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color =
              if (idx == 6) statusPalette.danger.copy(alpha = 0.78f)
              else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 7-Column Calendar Grid
      Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        calendarWeeks.forEach { week ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            week.forEach { day ->
              if (day == null) {
                Spacer(modifier = Modifier.weight(1f))
              } else {
                val dateKey =
                  remember(selectedMonthKey, day) {
                    "$selectedMonthKey-${String.format(Locale.US, "%02d", day)}"
                  }
                val record = monthRecordsByDate[dateKey]
                val isToday = dateKey == todayKey
                val isSelected = selectedDetailDateKey == dateKey
                val hasNote = record?.notes?.isNotBlank() == true

                val (cellBg, cellFg, code) =
                  when (record?.status) {
                    AttendanceStatus.PRESENT.name ->
                      Triple(
                        statusPalette.successContainer.copy(
                          alpha = if (statusPalette.isDark) 0.85f else 0.92f,
                        ),
                        statusPalette.success,
                        "P",
                      )
                    AttendanceStatus.ABSENT.name ->
                      Triple(
                        statusPalette.dangerContainer.copy(
                          alpha = if (statusPalette.isDark) 0.85f else 0.92f,
                        ),
                        statusPalette.danger,
                        "A",
                      )
                    else ->
                      Triple(
                        MaterialTheme.colorScheme.surface.copy(
                          alpha = if (statusPalette.isDark) 0.75f else 0.96f,
                        ),
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                        null,
                      )
                  }

                val cellBorderColor =
                  when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                    else -> null
                  }

                val dayLabel =
                  if (strings.language == AppLanguage.BENGALI) day.toString().toBengaliDigits()
                  else day.toString()

                Box(
                  modifier =
                    Modifier.weight(1f)
                      .height(42.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(cellBg)
                      .then(
                        if (cellBorderColor != null) {
                          Modifier.border(1.5.dp, cellBorderColor, RoundedCornerShape(10.dp))
                        } else {
                          Modifier
                        }
                      )
                      .then(
                        if (record != null) {
                          Modifier.clickable(role = Role.Button) {
                            selectedDetailDateKey =
                              if (selectedDetailDateKey == dateKey) null else dateKey
                          }
                        } else {
                          Modifier
                        }
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                  ) {
                    Text(
                      text = dayLabel,
                      fontSize = 12.5.sp,
                      lineHeight = 14.sp,
                      fontWeight = if (code != null || isToday) FontWeight.Bold else FontWeight.Medium,
                      color = cellFg,
                      maxLines = 1,
                    )
                    if (code != null) {
                      Text(
                        text = code,
                        fontSize = 9.5.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = cellFg,
                        maxLines = 1,
                      )
                    }
                  }

                  if (hasNote) {
                    Box(
                      modifier =
                        Modifier.align(Alignment.TopEnd)
                          .padding(top = 4.dp, end = 4.dp)
                          .size(5.dp)
                          .clip(CircleShape)
                          .background(statusPalette.orange),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Selected Day Detail / Note Strip
      val selectedRecord = selectedDetailDateKey?.let { monthRecordsByDate[it] }
      AnimatedVisibility(
        visible = selectedRecord != null,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        if (selectedRecord != null) {
          val isPresent = selectedRecord.status == AttendanceStatus.PRESENT.name
          val statusColor = if (isPresent) statusPalette.success else statusPalette.danger
          val statusText = if (isPresent) strings.presentLabel else strings.absentLabel
          val note = selectedRecord.notes.trim()

          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = formatIsoDateFullMonthWithWeekday(selectedRecord.dateKey, strings.language),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                if (note.isNotEmpty()) {
                  Spacer(modifier = Modifier.height(2.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Notes,
                      contentDescription = null,
                      tint = statusPalette.orange,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = note,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.width(8.dp))
              StatusPillBadge(
                text = statusText,
                containerColor =
                  if (isPresent) statusPalette.successContainer else statusPalette.dangerContainer,
                contentColor = statusColor,
              )
            }
          }
        }
      }

      // Compact Legend Row
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CalendarLegendItem(
          dotColor = statusPalette.success,
          label = "${strings.presentLabel} (P)",
        )
        CalendarLegendItem(
          dotColor = statusPalette.danger,
          label = "${strings.absentLabel} (A)",
        )
        if (hasAnyNotesInMonth) {
          CalendarLegendItem(
            dotColor = statusPalette.orange,
            label = strings.studentCalendarNoteLegend,
          )
        }
      }
    }
  }
}

@Composable
private fun CalendarLegendItem(
  dotColor: Color,
  label: String,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier.size(7.dp).clip(CircleShape).background(dotColor),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}
