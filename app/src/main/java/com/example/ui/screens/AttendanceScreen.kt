package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.Student
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.PremiumEmptyStateCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.isoDateFromMillis
import com.example.ui.i18n.millisFromIsoDate
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.i18n.todayIsoDate
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.AttendanceFilterStatus
import com.example.ui.viewmodel.DailyAttendanceOverview
import com.example.ui.viewmodel.StudentDailyAttendanceItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
  selectedDateKey: String,
  overviewState: UiState<DailyAttendanceOverview>,
  recordedDatesInWeek: Set<String>,
  classes: List<TutorClass>,
  classFilter: String?,
  statusFilter: AttendanceFilterStatus,
  searchQuery: String = "",
  isSearchVisible: Boolean = false,
  isSaving: Boolean,
  onPreviousDay: () -> Unit,
  onNextDay: () -> Unit,
  onSelectDate: (String) -> Unit,
  onJumpToToday: () -> Unit,
  onClassFilterChange: (String?) -> Unit,
  onStatusFilterChange: (AttendanceFilterStatus) -> Unit,
  onSearchQueryChange: (String) -> Unit = {},
  onCloseSearch: () -> Unit = {},
  onToggleAttendance: (StudentDailyAttendanceItem, AttendanceStatus) -> Unit,
  onSaveNote: ((StudentDailyAttendanceItem, AttendanceStatus, String, () -> Unit) -> Unit)? = null,
  onMarkAllVisible: (List<Student>, AttendanceStatus) -> Unit,
  onOpenReport: () -> Unit = {},
  hasAnyStudents: Boolean = true,
  onAddStudentClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val todayKey = remember { todayIsoDate() }
  var showDatePicker by remember { mutableStateOf(false) }
  var showConfirmAllAbsent by remember { mutableStateOf(false) }
  var editingNoteItem by remember { mutableStateOf<StudentDailyAttendanceItem?>(null) }
  var pinnedIdsInFilter by remember { mutableStateOf<Set<String>>(emptySet()) }

  LaunchedEffect(statusFilter, selectedDateKey) {
    pinnedIdsInFilter = emptySet()
  }

  val toggleStatusFilter: (AttendanceFilterStatus) -> Unit = { target ->
    onStatusFilterChange(if (statusFilter == target) AttendanceFilterStatus.ALL else target)
  }

  Box(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
    ) {
      AnimatedVisibility(
        visible = isSearchVisible || searchQuery.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          shape = RoundedCornerShape(50),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
          TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
              Text(
                text = strings.attendanceSearchPlaceholder,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            },
            trailingIcon = {
              IconButton(
                onClick = onCloseSearch,
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = strings.clearSearchContentDesc,
                  modifier = Modifier.size(18.dp),
                )
              }
            },
            singleLine = true,
            colors =
              TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
              ),
            modifier = Modifier.fillMaxWidth().testTag("attendance_search_input"),
          )
        }
      }

      AttendanceModeToggleRow(
        selectedDateKey = selectedDateKey,
        todayKey = todayKey,
        onJumpToToday = onJumpToToday,
        onOpenReport = onOpenReport,
      )

      when (overviewState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator()
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = strings.loadingMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is UiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = overviewState.message,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
            )
          }
        }
        is UiState.Success -> {
          val overview = overviewState.data

          val filterClassNames =
            remember(classes, overview.items) {
              val ordered = LinkedHashSet<String>()
              classes.forEach { ordered.add(it.name) }
              overview.items.forEach {
                if (it.student.className.isNotBlank()) ordered.add(it.student.className)
              }
              ordered.toList()
            }

          val classScopedItems =
            remember(overview.items, classFilter) {
              if (classFilter == null) overview.items
              else overview.items.filter { it.student.className.equals(classFilter, ignoreCase = true) }
            }

          val presentCount =
            remember(classScopedItems) {
              classScopedItems.count { it.status == AttendanceStatus.PRESENT }
            }
          val absentCount =
            remember(classScopedItems) {
              classScopedItems.count { it.status == AttendanceStatus.ABSENT }
            }
          val unmarkedCount =
            remember(classScopedItems) { classScopedItems.count { it.status == null } }

          val visibleItems =
            remember(classScopedItems, statusFilter, searchQuery, pinnedIdsInFilter) {
              val normalizedQuery = searchQuery.trim().lowercase()
              val normalizedDigitQuery = normalizedQuery.toEnglishDigits()
              classScopedItems.filter { item ->
                val matchesStatus =
                  when (statusFilter) {
                    AttendanceFilterStatus.ALL -> true
                    AttendanceFilterStatus.PRESENT -> item.status == AttendanceStatus.PRESENT
                    AttendanceFilterStatus.ABSENT -> item.status == AttendanceStatus.ABSENT
                    AttendanceFilterStatus.UNMARKED -> item.status == null
                  }
                if (!matchesStatus && item.student.id !in pinnedIdsInFilter) return@filter false
                if (normalizedQuery.isEmpty()) return@filter true

                val nameMatch = item.student.name.lowercase().contains(normalizedQuery)
                val rollNorm = item.student.roll.toEnglishDigits().lowercase()
                val rollMatch = rollNorm.contains(normalizedDigitQuery)
                val classMatch = item.student.className.lowercase().contains(normalizedQuery)
                nameMatch || rollMatch || classMatch
              }
            }

          val unmarkedStudents =
            remember(classScopedItems) {
              classScopedItems.filter { it.status == null }.map { it.student }
            }
          val unmarkedC = formatNumber(unmarkedCount.toLong(), strings.language)
          val markRemainingOnly =
            unmarkedStudents.isNotEmpty() && unmarkedStudents.size < classScopedItems.size

          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // 1. Clean Date & Class Selector Card
            item {
              AttendanceDateAndClassCard(
                selectedDateKey = selectedDateKey,
                todayKey = todayKey,
                filterClassNames = filterClassNames,
                classFilter = classFilter,
                onPreviousDay = onPreviousDay,
                onNextDay = onNextDay,
                onOpenDatePicker = { showDatePicker = true },
                onJumpToToday = onJumpToToday,
                onClassFilterChange = onClassFilterChange,
              )
            }

            // 2, 2b, 3. Stat cards, active filter banner & quick actions (only when students are present on date)
            if (overview.items.isNotEmpty()) {
              item {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  AttendanceStatFilterCard(
                    label = strings.presentLabel,
                    count = presentCount,
                    accentColor = statusPalette.success,
                    selectedContainerColor = statusPalette.successContainer,
                    selected = statusFilter == AttendanceFilterStatus.PRESENT,
                    onClick = { toggleStatusFilter(AttendanceFilterStatus.PRESENT) },
                    modifier = Modifier.weight(1f).testTag("attendance_filter_present"),
                  )

                  AttendanceStatFilterCard(
                    label = strings.absentLabel,
                    count = absentCount,
                    accentColor = statusPalette.danger,
                    selectedContainerColor = statusPalette.dangerContainer,
                    selected = statusFilter == AttendanceFilterStatus.ABSENT,
                    onClick = { toggleStatusFilter(AttendanceFilterStatus.ABSENT) },
                    modifier = Modifier.weight(1f).testTag("attendance_filter_absent"),
                  )

                  AttendanceStatFilterCard(
                    label = strings.attendanceUnmarkedLabel,
                    count = unmarkedCount,
                    accentColor =
                      if (unmarkedCount > 0) statusPalette.warning
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = statusPalette.warningContainer,
                    selected = statusFilter == AttendanceFilterStatus.UNMARKED,
                    onClick = { toggleStatusFilter(AttendanceFilterStatus.UNMARKED) },
                    modifier = Modifier.weight(1f).testTag("attendance_filter_unmarked"),
                  )
                }
              }

              // 2b. Active Status Filter Banner (clear affordance to return to All)
              item {
                AnimatedVisibility(
                  visible = statusFilter != AttendanceFilterStatus.ALL,
                  enter = expandVertically() + fadeIn(),
                  exit = shrinkVertically() + fadeOut(),
                ) {
                  val activeFilterLabel =
                    when (statusFilter) {
                      AttendanceFilterStatus.PRESENT -> strings.attendanceFilterPresent
                      AttendanceFilterStatus.ABSENT -> strings.attendanceFilterAbsent
                      AttendanceFilterStatus.UNMARKED -> strings.attendanceFilterUnmarked
                      AttendanceFilterStatus.ALL -> ""
                    }
                  Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp),
                    modifier =
                      Modifier.fillMaxWidth().testTag("attendance_clear_filter_banner"),
                  ) {
                    Row(
                      modifier =
                        Modifier.fillMaxWidth().padding(start = 12.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text(
                        text = "${strings.attendanceActiveFilterPrefix} $activeFilterLabel",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                      )
                      Box(
                        modifier =
                          Modifier.minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(role = Role.Button) {
                              onStatusFilterChange(AttendanceFilterStatus.ALL)
                            }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .testTag("attendance_clear_filter_button"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Surface(
                          color = MaterialTheme.colorScheme.surface,
                          shape = RoundedCornerShape(50),
                        ) {
                          Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                          ) {
                            Text(
                              text = strings.attendanceClearFilterLabel,
                              style = MaterialTheme.typography.labelSmall,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(
                              imageVector = Icons.Rounded.Close,
                              contentDescription = strings.attendanceClearFilterLabel,
                              tint = MaterialTheme.colorScheme.primary,
                              modifier = Modifier.size(14.dp),
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              // 3. Quick Mark Action Pills
              if (classScopedItems.isNotEmpty()) {
                item {
                  val presentActionLabel =
                    if (markRemainingOnly) {
                      "${strings.attendanceRemainingPresentButton} ($unmarkedC)"
                    } else {
                      strings.markAllPresentButton
                    }
                  val presentActionTargets =
                    if (markRemainingOnly) unmarkedStudents else classScopedItems.map { it.student }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    QuickMarkPillButton(
                      label = presentActionLabel,
                      contentColor = statusPalette.success,
                      enabled = !isSaving,
                      onClick = {
                        if (statusFilter != AttendanceFilterStatus.ALL) {
                          val visibleIds = visibleItems.map { it.student.id }.toSet()
                          pinnedIdsInFilter =
                            pinnedIdsInFilter + presentActionTargets.map { it.id }.filter { it in visibleIds }
                        }
                        onMarkAllVisible(presentActionTargets, AttendanceStatus.PRESENT)
                      },
                      modifier = Modifier.weight(1f).testTag("attendance_mark_all_present"),
                    )

                    QuickMarkPillButton(
                      label = strings.markAllAbsentButton,
                      contentColor = statusPalette.danger,
                      enabled = !isSaving,
                      onClick = { showConfirmAllAbsent = true },
                      modifier = Modifier.weight(1f).testTag("attendance_mark_all_absent"),
                    )
                  }
                }
              }
            }

            // 4. Clean Borderless Student Attendance Rows or Empty States
            if (overview.items.isEmpty()) {
              item {
                Spacer(modifier = Modifier.height(4.dp))
                if (!hasAnyStudents) {
                  val showAddStudentCta = onAddStudentClick != null
                  PremiumEmptyStateCard(
                    icon = Icons.Rounded.Group,
                    title = strings.noStudentsTitle,
                    description = strings.noStudentsDesc,
                    actionLabel = if (showAddStudentCta) strings.addStudentFab else null,
                    actionIcon = if (showAddStudentCta) Icons.Rounded.PersonAdd else null,
                    actionTestTag =
                      if (showAddStudentCta) "attendance_empty_add_student_button" else null,
                    onAction = onAddStudentClick,
                  )
                } else {
                  val showBackToToday = selectedDateKey != todayKey
                  PremiumEmptyStateCard(
                    icon = Icons.Rounded.DateRange,
                    title = strings.attendanceNoActiveStudentsTitle,
                    description = strings.attendanceNoActiveStudentsDesc,
                    actionLabel = if (showBackToToday) strings.attendanceBackToTodayButton else null,
                    actionIcon = if (showBackToToday) Icons.Rounded.Today else null,
                    actionTestTag =
                      if (showBackToToday) "attendance_empty_back_to_today_button" else null,
                    onAction = if (showBackToToday) onJumpToToday else null,
                  )
                }
              }
            } else if (visibleItems.isEmpty()) {
              item {
                Spacer(modifier = Modifier.height(4.dp))
                PremiumEmptyStateCard(
                  icon = Icons.AutoMirrored.Rounded.FactCheck,
                  title = strings.noFilteredAttendanceTitle,
                  description = strings.noFilteredAttendanceDesc,
                  actionLabel =
                    if (statusFilter != AttendanceFilterStatus.ALL) strings.attendanceClearFilterLabel
                    else null,
                  onAction =
                    if (statusFilter != AttendanceFilterStatus.ALL) {
                      { onStatusFilterChange(AttendanceFilterStatus.ALL) }
                    } else null,
                )
              }
            } else {
              itemsIndexed(
                visibleItems,
                key = { _, item -> item.student.id },
                contentType = { _, _ -> "attendance_student_row" },
              ) { index, item ->
                Column(modifier = Modifier.fillMaxWidth()) {
                  StudentAttendanceRow(
                    item = item,
                    showClassName = classFilter == null,
                    enabled = !isSaving,
                    onMarkPresent = {
                      if (statusFilter != AttendanceFilterStatus.ALL) {
                        pinnedIdsInFilter = pinnedIdsInFilter + item.student.id
                      }
                      onToggleAttendance(item, AttendanceStatus.PRESENT)
                    },
                    onMarkAbsent = {
                      if (statusFilter != AttendanceFilterStatus.ALL) {
                        pinnedIdsInFilter = pinnedIdsInFilter + item.student.id
                      }
                      onToggleAttendance(item, AttendanceStatus.ABSENT)
                    },
                    onOpenNote = { editingNoteItem = item },
                  )
                  if (index < visibleItems.lastIndex) {
                    HorizontalDivider(
                      thickness = 0.5.dp,
                      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    )
                  }
                }
              }
            }
          }

          if (showConfirmAllAbsent) {
            AlertDialog(
              onDismissRequest = { showConfirmAllAbsent = false },
              title = {
                Text(
                  text = strings.attendanceConfirmAllAbsentTitle,
                  fontWeight = FontWeight.Bold,
                )
              },
              text = { Text(strings.attendanceConfirmAllAbsentMsg) },
              confirmButton = {
                TextButton(
                  onClick = {
                    showConfirmAllAbsent = false
                    val targets = classScopedItems.map { it.student }
                    if (statusFilter != AttendanceFilterStatus.ALL) {
                      val visibleIds = visibleItems.map { it.student.id }.toSet()
                      pinnedIdsInFilter =
                        pinnedIdsInFilter + targets.map { it.id }.filter { it in visibleIds }
                    }
                    onMarkAllVisible(targets, AttendanceStatus.ABSENT)
                  },
                  modifier = Modifier.testTag("attendance_confirm_all_absent"),
                ) {
                  Text(
                    text = strings.attendanceConfirmButton,
                    color = statusPalette.danger,
                    fontWeight = FontWeight.Bold,
                  )
                }
              },
              dismissButton = {
                TextButton(onClick = { showConfirmAllAbsent = false }) {
                  Text(strings.cancelButton)
                }
              },
            )
          }
        }
      }
    }
  }

  editingNoteItem?.let { targetItem ->
    AttendanceNoteDialog(
      item = targetItem,
      onDismiss = { editingNoteItem = null },
      onSave = { status, notes ->
        if (statusFilter != AttendanceFilterStatus.ALL) {
          pinnedIdsInFilter = pinnedIdsInFilter + targetItem.student.id
        }
        if (onSaveNote != null) {
          onSaveNote(targetItem, status, notes) { editingNoteItem = null }
        } else {
          onToggleAttendance(targetItem, status)
          editingNoteItem = null
        }
      },
    )
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(initialSelectedDateMillis = millisFromIsoDate(selectedDateKey))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              onSelectDate(isoDateFromMillis(millis))
            }
            showDatePicker = false
          }
        ) {
          Text(strings.okButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(strings.cancelButton) }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }
}
