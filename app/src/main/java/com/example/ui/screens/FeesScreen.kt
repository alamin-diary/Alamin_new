package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FeePayment
import com.example.data.model.PaymentMethod
import com.example.data.model.Student
import com.example.data.model.StudentFeeStatus
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.PremiumEmptyStateCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.paymentMethodLabel
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.FeeFilterStatus
import com.example.ui.viewmodel.MonthlyFeeOverview
import com.example.ui.viewmodel.StudentMonthlyFeeSummary

private enum class FeeViewMode {
  SUMMARY,
  HISTORY,
}

@Composable
fun FeesScreen(
  selectedMonthKey: String,
  overviewState: UiState<MonthlyFeeOverview>,
  classes: List<TutorClass>,
  statusFilter: FeeFilterStatus,
  classFilter: String?,
  teacherName: String,
  instituteName: String?,
  isSaving: Boolean,
  onPreviousMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onStatusFilterChange: (FeeFilterStatus) -> Unit,
  onClassFilterChange: (String?) -> Unit,
  onRecordPayment: (
    student: Student,
    monthKey: String,
    amountPaid: Long,
    paymentDate: String,
    paymentMethod: PaymentMethod,
    notes: String,
    onDone: () -> Unit,
  ) -> Unit,
  onDeletePayment: (paymentId: String) -> Unit,
  hasAnyStudents: Boolean = true,
  onAddStudentClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  var viewMode by remember { mutableStateOf(FeeViewMode.SUMMARY) }
  var collectingFor by remember { mutableStateOf<StudentMonthlyFeeSummary?>(null) }
  var viewingReceiptsFor by remember { mutableStateOf<StudentMonthlyFeeSummary?>(null) }
  var inspectingReceipt by remember { mutableStateOf<FeePayment?>(null) }
  var deletingPayment by remember { mutableStateOf<FeePayment?>(null) }
  var classMenuExpanded by remember { mutableStateOf(false) }

  Box(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
    ) {
      // Compact Borderless Top Controls: Month Switcher + Summary/History Pill Toggle
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
          shape = RoundedCornerShape(50),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
          ) {
            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onPreviousMonth)
                  .testTag("fees_prev_month"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = strings.previousMonthContentDesc,
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Text(
              text = formatMonthKey(selectedMonthKey, strings.language),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 4.dp),
            )

            Box(
              modifier =
                Modifier.size(34.dp)
                  .clip(CircleShape)
                  .clickable(onClick = onNextMonth)
                  .testTag("fees_next_month"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = strings.nextMonthContentDesc,
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          shape = RoundedCornerShape(50),
        ) {
          Row(modifier = Modifier.padding(3.dp)) {
            ModeSegmentPill(
              label = strings.feesSummaryModeTab,
              selected = viewMode == FeeViewMode.SUMMARY,
              onClick = { viewMode = FeeViewMode.SUMMARY },
              modifier = Modifier.testTag("fees_mode_summary"),
            )
            ModeSegmentPill(
              label = strings.feesHistoryModeTab,
              selected = viewMode == FeeViewMode.HISTORY,
              onClick = { viewMode = FeeViewMode.HISTORY },
              modifier = Modifier.testTag("fees_mode_history"),
            )
          }
        }
      }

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
            remember(classes, overview.studentSummaries) {
              val ordered = LinkedHashSet<String>()
              classes.forEach { ordered.add(it.name) }
              overview.studentSummaries.forEach {
                if (it.student.className.isNotBlank()) ordered.add(it.student.className)
              }
              ordered.toList()
            }

          val filteredSummaries =
            remember(overview.studentSummaries, statusFilter, classFilter) {
              overview.studentSummaries.filter { item ->
                val matchesClass =
                  classFilter == null || item.student.className.equals(classFilter, ignoreCase = true)
                val matchesStatus =
                  when (statusFilter) {
                    FeeFilterStatus.ALL -> true
                    FeeFilterStatus.DUE -> item.status == StudentFeeStatus.DUE
                    FeeFilterStatus.PARTIAL -> item.status == StudentFeeStatus.PARTIAL
                    FeeFilterStatus.PAID -> item.status == StudentFeeStatus.PAID
                  }
                matchesClass && matchesStatus
              }
            }

          val filteredPayments =
            remember(overview.payments, classFilter) {
              if (classFilter == null) overview.payments
              else overview.payments.filter { it.className.equals(classFilter, ignoreCase = true) }
            }

          LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            // 1. Sleek Compact Summary Card
            item { MonthlyFeeSummaryCard(overview = overview) }

            // 2. Single Unified Filter Bar (Status Pills + Compact Class Dropdown)
            item {
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                if (viewMode == FeeViewMode.SUMMARY) {
                  LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    item {
                      val allCount =
                        formatNumber(overview.studentSummaries.size.toLong(), strings.language)
                      FeeSleekFilterPill(
                        label = "${strings.feeStatusAll} ($allCount)",
                        selected = statusFilter == FeeFilterStatus.ALL,
                        selectedColor = MaterialTheme.colorScheme.primary,
                        onClick = { onStatusFilterChange(FeeFilterStatus.ALL) },
                        modifier = Modifier.testTag("fee_filter_all"),
                      )
                    }
                    item {
                      val dueCount = formatNumber(overview.dueCount.toLong(), strings.language)
                      FeeSleekFilterPill(
                        label = "${strings.feeStatusDue} ($dueCount)",
                        selected = statusFilter == FeeFilterStatus.DUE,
                        selectedColor = MaterialTheme.colorScheme.error,
                        onClick = { onStatusFilterChange(FeeFilterStatus.DUE) },
                        modifier = Modifier.testTag("fee_filter_due"),
                      )
                    }
                    item {
                      val partialCount =
                        formatNumber(overview.partialCount.toLong(), strings.language)
                      FeeSleekFilterPill(
                        label = "${strings.feeStatusPartial} ($partialCount)",
                        selected = statusFilter == FeeFilterStatus.PARTIAL,
                        selectedColor = statusPalette.warning,
                        onClick = { onStatusFilterChange(FeeFilterStatus.PARTIAL) },
                        modifier = Modifier.testTag("fee_filter_partial"),
                      )
                    }
                    item {
                      val paidCount = formatNumber(overview.paidCount.toLong(), strings.language)
                      FeeSleekFilterPill(
                        label = "${strings.feeStatusPaid} ($paidCount)",
                        selected = statusFilter == FeeFilterStatus.PAID,
                        selectedColor = statusPalette.success,
                        onClick = { onStatusFilterChange(FeeFilterStatus.PAID) },
                        modifier = Modifier.testTag("fee_filter_paid"),
                      )
                    }
                  }
                } else if (filterClassNames.isNotEmpty()) {
                  LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    item {
                      FeeSleekFilterPill(
                        label = strings.allClassesFilter,
                        selected = classFilter == null,
                        selectedColor = MaterialTheme.colorScheme.primary,
                        onClick = { onClassFilterChange(null) },
                      )
                    }
                    items(filterClassNames) { clsName ->
                      val isSelected = classFilter.equals(clsName, ignoreCase = true)
                      FeeSleekFilterPill(
                        label = clsName,
                        selected = isSelected,
                        selectedColor = MaterialTheme.colorScheme.primary,
                        onClick = { onClassFilterChange(if (isSelected) null else clsName) },
                      )
                    }
                  }
                }

                if (viewMode == FeeViewMode.SUMMARY && filterClassNames.isNotEmpty()) {
                  Box {
                    Surface(
                      color =
                        if (classFilter != null) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                      shape = RoundedCornerShape(50),
                      modifier =
                        Modifier.clip(RoundedCornerShape(50))
                          .clickable { classMenuExpanded = true }
                          .testTag("fee_class_dropdown"),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(
                          text = classFilter ?: strings.allClassesFilter,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.SemiBold,
                          color =
                            if (classFilter != null) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                          maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                          imageVector = Icons.Rounded.KeyboardArrowDown,
                          contentDescription = null,
                          modifier = Modifier.size(16.dp),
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
            }

            // 3. Student Fee Rows or Receipt Rows
            if (viewMode == FeeViewMode.SUMMARY) {
              if (overview.studentSummaries.isEmpty()) {
                item {
                  val showAddStudentCta = !hasAnyStudents && onAddStudentClick != null
                  PremiumEmptyStateCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = strings.noFeeStudentsTitle,
                    description = strings.noFeeStudentsDesc,
                    actionLabel = if (showAddStudentCta) strings.addStudentFab else null,
                    actionIcon = if (showAddStudentCta) Icons.Rounded.PersonAdd else null,
                    actionTestTag = if (showAddStudentCta) "fees_empty_add_student_button" else null,
                    onAction = if (showAddStudentCta) onAddStudentClick else null,
                  )
                }
              } else if (filteredSummaries.isEmpty()) {
                item {
                  PremiumEmptyStateCard(
                    icon = Icons.Rounded.Payments,
                    title = strings.noFilteredFeesTitle,
                    description = strings.noFilteredFeesDesc,
                  )
                }
              } else {
                items(
                  filteredSummaries,
                  key = { it.student.id },
                  contentType = { "fee_student_card" },
                ) { summary ->
                  StudentFeeSummaryCard(
                    summary = summary,
                    onCardClick = {
                      if (summary.payments.size == 1) {
                        inspectingReceipt = summary.payments.first()
                      } else if (summary.payments.isNotEmpty()) {
                        viewingReceiptsFor = summary
                      } else {
                        collectingFor = summary
                      }
                    },
                    onCollectClick = { collectingFor = summary },
                    onViewReceiptsClick = {
                      if (summary.payments.size == 1) {
                        inspectingReceipt = summary.payments.first()
                      } else if (summary.payments.isNotEmpty()) {
                        viewingReceiptsFor = summary
                      }
                    },
                  )
                }
              }
            } else {
              if (filteredPayments.isEmpty()) {
                item {
                  val showAddStudentCta = !hasAnyStudents && onAddStudentClick != null
                  PremiumEmptyStateCard(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = strings.noPaymentsThisMonthTitle,
                    description = strings.noPaymentsThisMonthDesc,
                    actionLabel = if (showAddStudentCta) strings.addStudentFab else null,
                    actionIcon = if (showAddStudentCta) Icons.Rounded.PersonAdd else null,
                    actionTestTag =
                      if (showAddStudentCta) "fees_history_empty_add_student_button" else null,
                    onAction = if (showAddStudentCta) onAddStudentClick else null,
                  )
                }
              } else {
                items(
                  filteredPayments,
                  key = { it.id },
                  contentType = { "fee_receipt_card" },
                ) { payment ->
                  FeeReceiptCard(
                    payment = payment,
                    onOpenReceipt = { inspectingReceipt = payment },
                    onDeleteClick = { deletingPayment = payment },
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  collectingFor?.let { targetSummary ->
    CollectFeeDialog(
      summary = targetSummary,
      monthKey = selectedMonthKey,
      isSaving = isSaving,
      onDismiss = { collectingFor = null },
      onSave = { amount, date, method, notes ->
        onRecordPayment(
          targetSummary.student,
          selectedMonthKey,
          amount,
          date,
          method,
          notes,
        ) {
          collectingFor = null
        }
      },
    )
  }

  viewingReceiptsFor?.let { targetSummary ->
    val latestSummary =
      (overviewState as? UiState.Success)
        ?.data
        ?.studentSummaries
        ?.firstOrNull { it.student.id == targetSummary.student.id }
        ?: targetSummary
    if (latestSummary.payments.isEmpty()) {
      viewingReceiptsFor = null
    } else {
      StudentPaymentHistoryDialog(
        summary = latestSummary,
        monthKey = selectedMonthKey,
        onDismiss = { viewingReceiptsFor = null },
        onOpenReceipt = { payment ->
          viewingReceiptsFor = null
          inspectingReceipt = payment
        },
        onDeletePayment = { payment ->
          viewingReceiptsFor = null
          deletingPayment = payment
        },
      )
    }
  }

  inspectingReceipt?.let { payment ->
    DigitalReceiptSheet(
      payment = payment,
      teacherName = teacherName,
      instituteName = instituteName,
      onDismiss = { inspectingReceipt = null },
      onDeletePayment = { target ->
        inspectingReceipt = null
        deletingPayment = target
      },
    )
  }

  deletingPayment?.let { payment ->
    DeletePaymentConfirmDialog(
      payment = payment,
      onDismiss = { deletingPayment = null },
      onConfirmDelete = {
        onDeletePayment(payment.id)
        deletingPayment = null
      },
    )
  }
}

@Composable
private fun ModeSegmentPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
    shadowElevation = if (selected) 1.dp else 0.dp,
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun FeeSleekFilterPill(
  label: String,
  selected: Boolean,
  selectedColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color =
      if (selected) selectedColor
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(50),
    modifier = modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color =
        if (selected) Color.White
        else MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
    )
  }
}

@Composable
private fun MonthlyFeeSummaryCard(overview: MonthlyFeeOverview) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = if (statusPalette.isDark) 0.dp else 1.5.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CircularProgressRing(
        percent = overview.collectionRatePercent,
        language = strings.language,
        activeColor = MaterialTheme.colorScheme.primary,
        size = 70.dp,
        strokeWidth = 7.dp,
      )

      Spacer(modifier = Modifier.width(16.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.collectedAmountLabel,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = formatCurrency(overview.totalCollected, strings),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = statusPalette.success,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          Column {
            Text(
              text = strings.feeExpectedLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = formatCurrency(overview.totalExpected, strings),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          Column {
            Text(
              text = strings.dueAmountLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = formatCurrency(overview.totalDue, strings),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = if (overview.totalDue > 0L) statusPalette.warning else statusPalette.success,
            )
          }
        }
      }
    }
  }
}

private val FeeCardShape = RoundedCornerShape(18.dp)

@Composable
private fun StudentFeeSummaryCard(
  summary: StudentMonthlyFeeSummary,
  onCardClick: () -> Unit,
  onCollectClick: () -> Unit,
  onViewReceiptsClick: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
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

  val statusLine =
    remember(summary.status, summary.paidAmount, summary.dueAmount, strings.language) {
      when (summary.status) {
        StudentFeeStatus.PAID ->
          "${formatCurrency(summary.paidAmount, strings)} • ${strings.feeStatusPaid}"
        StudentFeeStatus.PARTIAL ->
          "${strings.paidAmountLabel} ${formatCurrency(summary.paidAmount, strings)} • ${strings.dueAmountLabel} ${formatCurrency(summary.dueAmount, strings)}"
        StudentFeeStatus.DUE ->
          "${strings.dueAmountLabel}: ${formatCurrency(summary.dueAmount, strings)}"
      }
    }

  val statusLineColor =
    when (summary.status) {
      StudentFeeStatus.PAID -> statusPalette.success
      StudentFeeStatus.PARTIAL -> statusPalette.warning
      StudentFeeStatus.DUE -> statusPalette.danger
    }

  Card(
    onClick = onCardClick,
    shape = FeeCardShape,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = if (statusPalette.isDark) 0.dp else 1.5.dp),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
      } else {
        null
      },
    modifier = Modifier.fillMaxWidth().testTag("fee_student_card_${summary.student.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AvatarInitialsBadge(
        name = summary.student.name,
        size = 46.dp,
        cornerRadius = 23.dp,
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
        Text(
          text = subtitleLine,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = statusLine,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = statusLineColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (summary.payments.isNotEmpty()) {
            Text(
              text = " • ${formatNumber(summary.payments.size.toLong(), strings.language)} ${strings.receiptsCountLabel}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              modifier =
                Modifier.clip(RoundedCornerShape(4.dp))
                  .clickable(onClick = onViewReceiptsClick)
                  .testTag("view_receipts_${summary.student.id}"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      if (summary.status == StudentFeeStatus.PAID) {
        Surface(
          color = statusPalette.successContainer,
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .clickable(onClick = onCollectClick)
              .testTag("collect_fee_${summary.student.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = strings.feeStatusPaid,
              tint = statusPalette.success,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = strings.addMoreFeeButton,
              tint = statusPalette.success,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      } else {
        Button(
          onClick = onCollectClick,
          shape = RoundedCornerShape(50),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.height(38.dp).testTag("collect_fee_${summary.student.id}"),
        ) {
          Text(
            text = strings.collectFeeButton,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun FeeReceiptCard(
  payment: FeePayment,
  onOpenReceipt: () -> Unit,
  onDeleteClick: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val receiptSubtitle =
    remember(payment.className, payment.paymentDate, payment.paymentMethod, strings.language) {
      "${payment.className} • ${formatIsoDate(payment.paymentDate, strings.language)} • ${paymentMethodLabel(payment.paymentMethod, strings)}"
    }

  Card(
    onClick = onOpenReceipt,
    shape = FeeCardShape,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = if (statusPalette.isDark) 0.dp else 1.5.dp),
    border =
      if (statusPalette.isDark) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
      } else {
        null
      },
    modifier = Modifier.fillMaxWidth().testTag("fee_receipt_${payment.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.size(42.dp).clip(CircleShape).background(statusPalette.successContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = null,
          tint = statusPalette.success,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = payment.studentName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = receiptSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Text(
        text = formatCurrency(payment.amountPaid, strings),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = statusPalette.success,
      )

      IconButton(
        onClick = onDeleteClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_receipt_${payment.id}"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Delete,
          contentDescription = strings.deleteContentDesc,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}
