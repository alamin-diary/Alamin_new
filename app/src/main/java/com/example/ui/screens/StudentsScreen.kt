package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Student
import com.example.data.model.StudentGender
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.PremiumEmptyStateCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.MonthlyFeeOverview
import com.example.ui.viewmodel.StudentMonthlyFeeSummary
import com.example.ui.viewmodel.StudentProfileHistory
import com.example.ui.viewmodel.StudentSortMode

@Composable
fun StudentsScreen(
  allStudentsState: UiState<List<Student>>,
  filteredStudentsState: UiState<List<Student>>,
  classes: List<TutorClass>,
  currentMonthFeeOverview: MonthlyFeeOverview?,
  searchQuery: String,
  selectedClassFilter: String?,
  sortMode: StudentSortMode,
  isSearchVisible: Boolean,
  selectedStudentHistoryState: UiState<StudentProfileHistory>,
  onSearchQueryChange: (String) -> Unit,
  onCloseSearch: () -> Unit,
  onClassFilterChange: (String?) -> Unit,
  onSortModeChange: (StudentSortMode) -> Unit,
  onSelectStudentForProfile: (String?) -> Unit,
  onClearFilters: () -> Unit,
  isSaving: Boolean,
  onAddStudent: (
    roll: String,
    classId: String,
    className: String,
    name: String,
    gender: StudentGender,
    subject: String,
    fatherName: String,
    motherName: String,
    phone: String,
    monthlyFee: Long,
    startDate: String,
    notes: String,
    photoBase64: String,
    onDone: () -> Unit,
  ) -> Unit,
  onUpdateStudent: (
    studentId: String,
    roll: String,
    classId: String,
    className: String,
    name: String,
    gender: StudentGender,
    subject: String,
    fatherName: String,
    motherName: String,
    phone: String,
    monthlyFee: Long,
    startDate: String,
    notes: String,
    photoBase64: String,
    active: Boolean,
    onDone: () -> Unit,
  ) -> Unit,
  onDeleteStudent: (studentId: String) -> Unit,
  onOpenStudentEditor: ((Student?) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current

  var showEditor by remember { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<Student?>(null) }
  var viewingStudent by remember { mutableStateOf<Student?>(null) }
  var deletingStudent by remember { mutableStateOf<Student?>(null) }

  val allStudents = (allStudentsState as? UiState.Success)?.data ?: emptyList()

  val openAddStudent: () -> Unit = {
    if (onOpenStudentEditor != null) {
      onOpenStudentEditor(null)
    } else {
      editingStudent = null
      showEditor = true
    }
  }

  val feeSummaryByStudentId =
    remember(currentMonthFeeOverview) {
      currentMonthFeeOverview?.studentSummaries?.associateBy { it.student.id } ?: emptyMap()
    }

  val filterClassNames =
    remember(classes, allStudents) {
      val ordered = LinkedHashSet<String>()
      classes.forEach { ordered.add(it.name) }
      allStudents.forEach { if (it.className.isNotBlank()) ordered.add(it.className) }
      ordered.toList()
    }

  Box(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
    ) {
      // Expandable sleek pill search bar (hidden cleanly until user taps search icon)
      AnimatedVisibility(
        visible = isSearchVisible || searchQuery.isNotEmpty(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
          TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
              Text(
                text = strings.studentSearchPlaceholder,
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
            modifier = Modifier.fillMaxWidth().testTag("student_search_input"),
          )
        }
      }

      // Single Unified Class Filter + Sort Row
      if (allStudents.isNotEmpty()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (filterClassNames.isNotEmpty()) {
              item {
                SleekFilterPill(
                  label = strings.allClassesFilter,
                  selected = selectedClassFilter == null,
                  onClick = { onClassFilterChange(null) },
                  modifier = Modifier.testTag("filter_class_all"),
                )
              }
              items(filterClassNames) { clsName ->
                val isSelected = selectedClassFilter.equals(clsName, ignoreCase = true)
                SleekFilterPill(
                  label = clsName,
                  selected = isSelected,
                  onClick = { onClassFilterChange(if (isSelected) null else clsName) },
                  modifier = Modifier.testTag("filter_class_$clsName"),
                )
              }
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .clickable {
                  val next =
                    if (sortMode == StudentSortMode.ROLL) StudentSortMode.NAME
                    else StudentSortMode.ROLL
                  onSortModeChange(next)
                }
                .testTag("sort_students_toggle"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text =
                  if (sortMode == StudentSortMode.ROLL) strings.studentSortRoll
                  else strings.studentSortName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      when (filteredStudentsState) {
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
              text = filteredStudentsState.message,
              color = MaterialTheme.colorScheme.error,
              textAlign = TextAlign.Center,
            )
          }
        }
        is UiState.Success -> {
          val shownStudents = filteredStudentsState.data

          if (allStudents.isEmpty()) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              PremiumEmptyStateCard(
                icon = Icons.Rounded.Group,
                title = strings.noStudentsTitle,
                description = strings.noStudentsDesc,
                actionLabel = strings.addStudentFab,
                actionIcon = Icons.Rounded.PersonAdd,
                actionTestTag = "empty_add_student_button",
                onAction = openAddStudent,
              )
            }
          } else if (shownStudents.isEmpty()) {
            Box(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              contentAlignment = Alignment.Center,
            ) {
              PremiumEmptyStateCard(
                icon = Icons.Rounded.SearchOff,
                title = strings.noSearchResultsTitle,
                description = strings.noSearchResultsDesc,
                actionLabel = strings.clearFiltersButton,
                onAction = onClearFilters,
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding =
                PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              items(
                shownStudents,
                key = { it.id },
                contentType = { "student_card" },
              ) { student ->
                StudentCard(
                  student = student,
                  feeSummary = feeSummaryByStudentId[student.id],
                  onClick = {
                    onSelectStudentForProfile(student.id)
                    viewingStudent = student
                  },
                )
              }
            }
          }
        }
      }
    }

    if (allStudents.isNotEmpty()) {
      ExtendedFloatingActionButton(
        onClick = openAddStudent,
        icon = { Icon(Icons.Rounded.PersonAdd, contentDescription = null) },
        text = { Text(strings.addStudentFab, fontWeight = FontWeight.SemiBold) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier =
          Modifier.align(Alignment.BottomEnd)
            .padding(16.dp)
            .testTag("add_student_fab"),
      )
    }

    if (showEditor && onOpenStudentEditor == null) {
      StudentEditorDialog(
        initialStudent = editingStudent,
        availableClasses = classes,
        isSaving = isSaving,
        onDismiss = { showEditor = false },
        onSave = { roll, classId, className, name, gender, subject, fatherName, motherName, phone, fee, startDate, notes, photoBase64 ->
          val current = editingStudent
          if (current == null) {
            onAddStudent(
              roll,
              classId,
              className,
              name,
              gender,
              subject,
              fatherName,
              motherName,
              phone,
              fee,
              startDate,
              notes,
              photoBase64,
            ) { showEditor = false }
          } else {
            onUpdateStudent(
              current.id,
              roll,
              classId,
              className,
              name,
              gender,
              subject,
              fatherName,
              motherName,
              phone,
              fee,
              startDate,
              notes,
              photoBase64,
              current.active,
            ) { showEditor = false }
          }
        },
      )
    }
  }

  viewingStudent?.let { student ->
    StudentProfileSheet(
      student = student,
      historyState = selectedStudentHistoryState,
      onDismiss = {
        viewingStudent = null
        onSelectStudentForProfile(null)
      },
      onEdit = {
        viewingStudent = null
        onSelectStudentForProfile(null)
        if (onOpenStudentEditor != null) {
          onOpenStudentEditor(student)
        } else {
          editingStudent = student
          showEditor = true
        }
      },
      onDelete = {
        viewingStudent = null
        onSelectStudentForProfile(null)
        deletingStudent = student
      },
    )
  }

  deletingStudent?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingStudent = null },
      title = { Text(strings.deleteStudentTitle) },
      text = {
        Text("${target.name} (${target.className})\n${strings.deleteStudentConfirmMessage}")
      },
      confirmButton = {
        Button(
          onClick = {
            onDeleteStudent(target.id)
            deletingStudent = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
          Text(strings.deleteButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { deletingStudent = null }) { Text(strings.cancelButton) }
      },
    )
  }
}

@Composable
private fun SleekFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (selected) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
    )
  }
}

private val StudentCardShape = RoundedCornerShape(20.dp)
private val StudentPillShape = RoundedCornerShape(50)
private val StudentPhoneChipShape = RoundedCornerShape(10.dp)

@Composable
private fun StudentCard(
  student: Student,
  feeSummary: StudentMonthlyFeeSummary?,
  onClick: () -> Unit,
) {
  val strings = LocalStrings.current
  val status = tutorStatusPalette()
  val context = LocalContext.current

  val subtitle =
    remember(student.roll, student.className, student.subject, strings.language) {
      val trimmedRoll = student.roll.trim()
      val displayRoll =
        if (strings.language == AppLanguage.BENGALI) trimmedRoll.toBengaliDigits() else trimmedRoll
      listOfNotNull(
        displayRoll.takeIf { it.isNotBlank() }?.let { "${strings.rollBadgePrefix} $it" },
        student.className.takeIf { it.isNotBlank() },
        student.subject.takeIf { it.isNotBlank() },
      ).joinToString(" • ")
    }

  Card(
    onClick = onClick,
    shape = StudentCardShape,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = if (status.isDark) 0.dp else 1.5.dp),
    border =
      if (status.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
      } else {
        null
      },
    modifier = Modifier.fillMaxWidth().testTag("student_card_${student.id}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top Tier: Pastel Initials Avatar + Name + Roll • Class • Subject + Right Chevron
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AvatarInitialsBadge(
          name = student.name,
          size = 48.dp,
          cornerRadius = 24.dp,
          photoBase64 = student.photoBase64,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = student.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
          modifier = Modifier.size(20.dp),
        )
      }

      HorizontalDivider(
        color =
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (status.isDark) 0.55f else 0.5f),
        modifier = Modifier.padding(horizontal = 16.dp),
      )

      // Bottom Tier: Tappable Guardian Phone Number + Current Month Fee Status Pill
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (student.phone.isNotBlank()) {
          val trimmedPhone = student.phone.trim()
          val displayPhone =
            remember(trimmedPhone, strings.language) {
              if (strings.language == AppLanguage.BENGALI) trimmedPhone.toBengaliDigits()
              else trimmedPhone
            }
          Row(
            modifier =
              Modifier.weight(1f, fill = false)
                .heightIn(min = 34.dp)
                .clip(StudentPhoneChipShape)
                .clickable {
                  context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${trimmedPhone.toEnglishDigits()}")),
                  )
                }
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .testTag("call_student_${student.id}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Call,
              contentDescription = strings.callGuardianButton,
              tint = status.success,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = displayPhone,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          Row(
            modifier = Modifier.weight(1f, fill = false).padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Call,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f),
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.notAddedYet,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        when {
          feeSummary != null && feeSummary.dueAmount > 0L -> {
            Surface(
              color = status.duePillContainer,
              shape = StudentPillShape,
              border = BorderStroke(1.dp, status.duePillBorder),
            ) {
              Text(
                text = "${formatCurrency(feeSummary.dueAmount, strings)} ${strings.feeStatusDue}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = status.duePill,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
              )
            }
          }
          feeSummary != null -> {
            Surface(
              color = status.successContainer,
              shape = StudentPillShape,
              border = BorderStroke(1.dp, status.success.copy(alpha = 0.25f)),
            ) {
              Text(
                text = strings.feeStatusPaid,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = status.success,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
              )
            }
          }
          else -> {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
              shape = StudentPillShape,
            ) {
              Text(
                text = "${formatCurrency(student.monthlyFee, strings)}${strings.perMonthSuffix}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
              )
            }
          }
        }
      }
    }
  }
}
