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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatIsoDateFullMonthWithWeekday
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentDailyAttendanceItem

@Composable
internal fun AttendanceDateAndClassCard(
  selectedDateKey: String,
  todayKey: String,
  filterClassNames: List<String>,
  classFilter: String?,
  onPreviousDay: () -> Unit,
  onNextDay: () -> Unit,
  onOpenDatePicker: () -> Unit,
  onJumpToToday: () -> Unit,
  onClassFilterChange: (String?) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val isToday = selectedDateKey == todayKey
  var classMenuExpanded by remember { mutableStateOf(false) }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(18.dp),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
      } else null,
    shadowElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = strings.attendanceDateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!isToday) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .clickable(role = Role.Button, onClick = onJumpToToday)
                  .testTag("attendance_today_chip"),
            ) {
              Text(
                text = strings.attendanceBackToTodayButton,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              )
            }
          } else {
            Surface(
              color = statusPalette.successContainer.copy(alpha = 0.85f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = strings.attendanceTodayButton,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = statusPalette.success,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
        }

        if (filterClassNames.isNotEmpty()) {
          Box {
            Surface(
              color =
                if (classFilter != null) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .clickable(role = Role.Button) { classMenuExpanded = true }
                  .testTag("attendance_class_dropdown"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = classFilter ?: strings.allClassesFilter,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color =
                    if (classFilter != null) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowDown,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                  tint =
                    if (classFilter != null) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            DropdownMenu(
              expanded = classMenuExpanded,
              onDismissRequest = { classMenuExpanded = false },
            ) {
              DropdownMenuItem(
                text = { Text(strings.allClassesFilter) },
                onClick = {
                  onClassFilterChange(null)
                  classMenuExpanded = false
                },
              )
              filterClassNames.forEach { clsName ->
                DropdownMenuItem(
                  text = { Text(clsName) },
                  onClick = {
                    onClassFilterChange(clsName)
                    classMenuExpanded = false
                  },
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .clickable(role = Role.Button, onClick = onOpenDatePicker)
              .padding(vertical = 4.dp)
              .testTag("attendance_date_picker_button"),
        ) {
          Text(
            text = formatIsoDateFullMonthWithWeekday(selectedDateKey, strings.language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = strings.attendancePickDateDesc,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onPreviousDay)
                .testTag("attendance_prev_day"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
              contentDescription = strings.attendancePreviousDayDesc,
              modifier = Modifier.size(20.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Box(
            modifier =
              Modifier.size(36.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onNextDay)
                .testTag("attendance_next_day"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
              contentDescription = strings.attendanceNextDayDesc,
              modifier = Modifier.size(20.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun AttendanceStatFilterCard(
  label: String,
  count: Int,
  accentColor: Color,
  selectedContainerColor: Color,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val isDark = tutorStatusPalette().isDark
  val bg =
    if (selected) selectedContainerColor.copy(alpha = 0.55f)
    else MaterialTheme.colorScheme.surface
  val borderStroke =
    when {
      selected -> BorderStroke(1.5.dp, accentColor)
      isDark -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f))
      else -> null
    }

  Surface(
    color = bg,
    shape = RoundedCornerShape(14.dp),
    border = borderStroke,
    shadowElevation = if (!selected && !isDark) 1.dp else 0.dp,
    tonalElevation = 0.dp,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Box(
        modifier =
          Modifier.size(26.dp)
            .clip(CircleShape)
            .background(
              selectedContainerColor.copy(alpha = if (selected) 0.9f else 0.72f),
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = formatNumber(count.toLong(), strings.language),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = accentColor,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
internal fun QuickMarkPillButton(
  label: String,
  contentColor: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)),
    modifier =
      modifier
        .heightIn(min = 42.dp)
        .clip(RoundedCornerShape(50))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun StudentAttendanceRow(
  item: StudentDailyAttendanceItem,
  showClassName: Boolean,
  enabled: Boolean,
  onMarkPresent: () -> Unit,
  onMarkAbsent: () -> Unit,
  onOpenNote: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val haptics = LocalHapticFeedback.current

  val subtitleLine =
    remember(item.student.roll, item.student.className, showClassName, strings.language) {
      val trimmedRoll = item.student.roll.trim()
      val displayRoll =
        if (strings.language == AppLanguage.BENGALI) trimmedRoll.toBengaliDigits() else trimmedRoll
      listOfNotNull(
        displayRoll.takeIf { it.isNotBlank() }?.let { "${strings.rollBadgePrefix} $it" },
        item.student.className.takeIf { showClassName && it.isNotBlank() },
      ).joinToString(" • ")
    }

  val isPresent = item.status == AttendanceStatus.PRESENT
  val isAbsent = item.status == AttendanceStatus.ABSENT
  val noteText = item.record?.notes?.trim().orEmpty()

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .padding(vertical = 4.dp)
        .testTag("attendance_student_card_${item.student.id}"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier =
        Modifier.weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .clickable(enabled = enabled, role = Role.Button, onClick = onOpenNote)
          .padding(vertical = 6.dp, horizontal = 2.dp)
          .testTag("attendance_note_trigger_${item.student.id}"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AvatarInitialsBadge(
        name = item.student.name,
        size = 42.dp,
        cornerRadius = 21.dp,
        photoBase64 = item.student.photoBase64,
      )

      Spacer(modifier = Modifier.width(10.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = item.student.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (subtitleLine.isNotBlank()) {
            Text(
              text = subtitleLine,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
          }
          if (noteText.isNotBlank()) {
            Text(
              text = "($noteText)",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
          }
          Icon(
            imageVector = Icons.Rounded.EditNote,
            contentDescription = strings.attendanceNoteDialogTitle,
            tint =
              if (noteText.isNotBlank()) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }

    Spacer(modifier = Modifier.width(6.dp))

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AttendanceTextPillButton(
        label = strings.presentLabel,
        selected = isPresent,
        activeContainer = statusPalette.successContainer,
        activeAccent = statusPalette.success,
        enabled = enabled,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onMarkPresent()
        },
        modifier = Modifier.testTag("mark_present_${item.student.id}"),
      )

      AttendanceTextPillButton(
        label = strings.absentLabel,
        selected = isAbsent,
        activeContainer = statusPalette.dangerContainer,
        activeAccent = statusPalette.danger,
        enabled = enabled,
        onClick = {
          haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          onMarkAbsent()
        },
        modifier = Modifier.testTag("mark_absent_${item.student.id}"),
      )
    }
  }
}

@Composable
private fun AttendanceTextPillButton(
  label: String,
  selected: Boolean,
  activeContainer: Color,
  activeAccent: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg =
    if (selected) activeContainer.copy(alpha = 0.85f)
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
  val border =
    if (selected) activeAccent
    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
  val textColor =
    if (selected) activeAccent else MaterialTheme.colorScheme.onSurfaceVariant

  Box(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(50))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = bg,
      shape = RoundedCornerShape(50),
      border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
          color = textColor,
          maxLines = 1,
          softWrap = false,
        )
      }
    }
  }
}

@Composable
internal fun AttendanceSleekFilterPill(
  label: String,
  selected: Boolean,
  selectedColor: Color,
  selectedContentColor: Color = Color.White,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (selected) selectedColor
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(role = Role.Button, onClick = onClick),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color =
          if (selected) selectedContentColor
          else MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AttendanceNoteDialog(
  item: StudentDailyAttendanceItem,
  onDismiss: () -> Unit,
  onSave: (AttendanceStatus, String) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedStatus by remember(item) { mutableStateOf(item.status ?: AttendanceStatus.ABSENT) }
  var notes by remember(item) { mutableStateOf(item.record?.notes.orEmpty()) }
  val quickChips =
    remember(strings) {
      listOf(
        strings.attendanceNoteChipSick,
        strings.attendanceNoteChipLeave,
        strings.attendanceNoteChipLate,
        strings.attendanceNoteChipFamily,
      )
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        AvatarInitialsBadge(
          name = item.student.name,
          size = 44.dp,
          cornerRadius = 22.dp,
          photoBase64 = item.student.photoBase64,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = item.student.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = strings.attendanceNoteDialogTitle,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AttendanceSleekFilterPill(
          label = strings.presentLabel,
          selected = selectedStatus == AttendanceStatus.PRESENT,
          selectedColor = statusPalette.success,
          selectedContentColor = if (statusPalette.isDark) Color(0xFF032318) else Color.White,
          onClick = { selectedStatus = AttendanceStatus.PRESENT },
          modifier = Modifier.weight(1f),
        )
        AttendanceSleekFilterPill(
          label = strings.absentLabel,
          selected = selectedStatus == AttendanceStatus.ABSENT,
          selectedColor = statusPalette.danger,
          selectedContentColor = if (statusPalette.isDark) Color(0xFF330606) else Color.White,
          onClick = { selectedStatus = AttendanceStatus.ABSENT },
          modifier = Modifier.weight(1f),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        quickChips.chunked(2).forEach { rowChips ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowChips.forEach { chipLabel ->
              val isChipSelected = notes.trim() == chipLabel
              FilterChip(
                selected = isChipSelected,
                onClick = { notes = if (isChipSelected) "" else chipLabel },
                label = {
                  Text(
                    text = chipLabel,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
              )
            }
          }
        }
      }

      OutlinedTextField(
        value = notes,
        onValueChange = { if (it.length <= 200) notes = it },
        placeholder = { Text(strings.attendanceNotePlaceholder) },
        singleLine = false,
        maxLines = 2,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("attendance_note_input"),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = { onSave(selectedStatus, notes) },
          modifier = Modifier.testTag("attendance_note_save_button"),
        ) {
          Text(strings.saveButton)
        }
      }
    }
  }
}
