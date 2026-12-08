package com.example.ui.screens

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FeePayment
import com.example.data.model.Student
import com.example.data.model.StudentFeeStatus
import com.example.ui.components.RoundedIconBadge
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.paymentMethodLabel
import com.example.ui.i18n.shiftMonthKey
import com.example.ui.theme.tutorStatusPalette

private const val DEFAULT_VISIBLE_MONTHS = 5
private val MONTH_KEY_REGEX = Regex("^\\d{4}-\\d{2}$")

@Immutable
internal data class StudentMonthFeeLedger(
  val monthKey: String,
  val expectedFee: Long,
  val paidAmount: Long,
  val dueAmount: Long,
  val status: StudentFeeStatus,
  val payments: List<FeePayment>,
)

@Immutable
internal data class StudentFeeLedgerSummary(
  val totalPaid: Long,
  val totalDue: Long,
  val months: List<StudentMonthFeeLedger>,
)

internal fun buildStudentMonthlyFeeLedgerSummary(
  student: Student,
  payments: List<FeePayment>,
  currentMonth: String = currentMonthKey(),
): StudentFeeLedgerSummary {
  val paymentsByMonth = payments.groupBy { it.monthKey }
  val startMonth = student.startDate.trim().take(7)
  val elapsedMonths = LinkedHashSet<String>()

  if (
    student.active &&
      student.monthlyFee > 0L &&
      MONTH_KEY_REGEX.matches(startMonth) &&
      MONTH_KEY_REGEX.matches(currentMonth) &&
      startMonth <= currentMonth
  ) {
    var cursor = currentMonth
    var guard = 0
    while (cursor >= startMonth && guard < 36) {
      elapsedMonths.add(cursor)
      if (cursor == startMonth) break
      cursor = shiftMonthKey(cursor, -1)
      guard++
    }
  }

  val allMonthKeys = (elapsedMonths + paymentsByMonth.keys).distinct().sortedDescending()
  val expectedFee = student.monthlyFee.coerceAtLeast(0L)
  val monthLedgers =
    allMonthKeys.map { monthKey ->
      val monthPayments = paymentsByMonth[monthKey].orEmpty()
      val paidAmount = monthPayments.sumOf { it.amountPaid }
      val dueAmount = (expectedFee - paidAmount).coerceAtLeast(0L)
      val status =
        when {
          expectedFee == 0L || paidAmount >= expectedFee -> StudentFeeStatus.PAID
          paidAmount > 0L -> StudentFeeStatus.PARTIAL
          else -> StudentFeeStatus.DUE
        }
      StudentMonthFeeLedger(
        monthKey = monthKey,
        expectedFee = expectedFee,
        paidAmount = paidAmount,
        dueAmount = dueAmount,
        status = status,
        payments = monthPayments,
      )
    }

  return StudentFeeLedgerSummary(
    totalPaid = payments.sumOf { it.amountPaid },
    totalDue = monthLedgers.sumOf { it.dueAmount },
    months = monthLedgers,
  )
}

@Composable
internal fun StudentProfileFeeCard(
  student: Student,
  payments: List<FeePayment>,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val summary =
    remember(student, payments) { buildStudentMonthlyFeeLedgerSummary(student = student, payments = payments) }
  var showAllMonths by rememberSaveable(student.id) { mutableStateOf(false) }
  var expandedMonths by remember(student.id) { mutableStateOf(setOf<String>()) }

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    shape = RoundedCornerShape(18.dp),
    modifier = modifier.fillMaxWidth().testTag("profile_fee_ledger_card"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Card Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          RoundedIconBadge(
            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
            tint = statusPalette.teal,
            containerColor = statusPalette.tealContainer,
            size = 30.dp,
            iconSize = 16.dp,
            cornerRadius = 9.dp,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = strings.studentFeeHistoryTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }

        if (summary.months.isNotEmpty() && summary.totalDue == 0L && summary.totalPaid > 0L) {
          StatusPillBadge(
            text = strings.studentAllDuesCleared,
            containerColor = statusPalette.successContainer,
            contentColor = statusPalette.success,
          )
        }
      }

      if (summary.months.isEmpty()) {
        Text(
          text = strings.studentNoPaymentsYet,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        // Paid & Due Summary Strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border =
              if (statusPalette.isDark) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
              } else null,
            modifier = Modifier.weight(1f).testTag("profile_fee_total_paid"),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
              Text(
                text = strings.studentTotalPaidLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = formatCurrency(summary.totalPaid, strings),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = statusPalette.success,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border =
              if (summary.totalDue > 0L) {
                BorderStroke(1.dp, statusPalette.danger.copy(alpha = 0.25f))
              } else if (statusPalette.isDark) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
              } else {
                null
              },
            modifier = Modifier.weight(1f).testTag("profile_fee_total_due"),
          ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
              Text(
                text = strings.studentTotalDueLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              if (summary.totalDue > 0L) {
                Text(
                  text = formatCurrency(summary.totalDue, strings),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = statusPalette.danger,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = statusPalette.success,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = formatCurrency(0L, strings),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = statusPalette.success,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        val visibleMonths =
          if (showAllMonths || summary.months.size <= DEFAULT_VISIBLE_MONTHS) {
            summary.months
          } else {
            summary.months.take(DEFAULT_VISIBLE_MONTHS)
          }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          visibleMonths.forEach { ledger ->
            val isExpandable =
              ledger.payments.size > 1 || ledger.payments.any { it.notes.isNotBlank() }
            val isExpanded = isExpandable && expandedMonths.contains(ledger.monthKey)

            StudentMonthFeeLedgerRow(
              ledger = ledger,
              isExpandable = isExpandable,
              isExpanded = isExpanded,
              onToggleExpand = {
                if (isExpandable) {
                  expandedMonths =
                    if (isExpanded) expandedMonths - ledger.monthKey
                    else expandedMonths + ledger.monthKey
                }
              },
            )
          }
        }

        if (summary.months.size > DEFAULT_VISIBLE_MONTHS) {
          val remainingCount = summary.months.size - DEFAULT_VISIBLE_MONTHS
          val toggleLabel =
            if (showAllMonths) {
              strings.studentShowLessMonthsLabel
            } else {
              "${strings.studentShowMoreMonthsLabel} (+${formatNumber(remainingCount.toLong(), strings.language)})"
            }
          Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(10.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { showAllMonths = !showAllMonths }
                .testTag("profile_fee_show_all_button"),
          ) {
            Text(
              text = toggleLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
              modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun StudentMonthFeeLedgerRow(
  ledger: StudentMonthFeeLedger,
  isExpandable: Boolean,
  isExpanded: Boolean,
  onToggleExpand: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  val borderStroke =
    when (ledger.status) {
      StudentFeeStatus.PARTIAL -> BorderStroke(1.dp, statusPalette.warning.copy(alpha = 0.38f))
      StudentFeeStatus.DUE -> BorderStroke(1.dp, statusPalette.danger.copy(alpha = 0.30f))
      StudentFeeStatus.PAID ->
        if (statusPalette.isDark) {
          BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        } else {
          null
        }
    }

  val subtitleText =
    when {
      ledger.payments.size == 1 -> {
        val payment = ledger.payments.first()
        "${formatIsoDate(payment.paymentDate, strings.language)} • ${paymentMethodLabel(payment.paymentMethod, strings)}"
      }
      ledger.payments.size > 1 ->
        "${formatNumber(ledger.payments.size.toLong(), strings.language)}${strings.studentInstallmentsCountSuffix}"
      else ->
        "${strings.monthlyFeeShortLabel}: ${formatCurrency(ledger.expectedFee, strings)}"
    }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(13.dp),
    border = borderStroke,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(13.dp))
        .then(
          if (isExpandable) {
            Modifier.clickable(role = Role.Button, onClick = onToggleExpand)
          } else {
            Modifier
          }
        )
        .testTag("profile_fee_month_${ledger.monthKey}"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = formatMonthKey(ledger.monthKey, strings.language),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (isExpandable) {
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector =
                  if (isExpanded) Icons.Rounded.KeyboardArrowUp
                  else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = subtitleText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
          when (ledger.status) {
            StudentFeeStatus.PAID -> {
              Text(
                text = formatCurrency(ledger.paidAmount, strings),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = statusPalette.success,
                maxLines = 1,
              )
              Spacer(modifier = Modifier.height(3.dp))
              StatusPillBadge(
                text = strings.feeStatusPaid,
                containerColor = statusPalette.successContainer,
                contentColor = statusPalette.success,
              )
            }
            StudentFeeStatus.PARTIAL -> {
              Text(
                text = "${strings.paidAmountLabel}: ${formatCurrency(ledger.paidAmount, strings)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = statusPalette.success,
                maxLines = 1,
              )
              Spacer(modifier = Modifier.height(3.dp))
              StatusPillBadge(
                text = "${strings.studentRemainingDuePrefix}: ${formatCurrency(ledger.dueAmount, strings)}",
                containerColor = statusPalette.warningContainer,
                contentColor = statusPalette.warning,
              )
            }
            StudentFeeStatus.DUE -> {
              StatusPillBadge(
                text = "${strings.feeStatusDue}: ${formatCurrency(ledger.dueAmount, strings)}",
                containerColor = statusPalette.dangerContainer,
                contentColor = statusPalette.danger,
              )
            }
          }
        }
      }

      if (ledger.status == StudentFeeStatus.PARTIAL && ledger.expectedFee > 0L) {
        val ratio = (ledger.paidAmount.toFloat() / ledger.expectedFee.toFloat()).coerceIn(0f, 1f)
        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(4.dp)
              .clip(RoundedCornerShape(50))
              .background(statusPalette.warningContainer),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(ratio)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(statusPalette.success),
          )
        }
      }

      AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
            modifier = Modifier.padding(bottom = 6.dp),
          )
          ledger.payments.forEachIndexed { idx, payment ->
            if (idx > 0) {
              Spacer(modifier = Modifier.height(5.dp))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val detailLine =
                buildString {
                  append(formatIsoDate(payment.paymentDate, strings.language))
                  append(" • ")
                  append(paymentMethodLabel(payment.paymentMethod, strings))
                  if (payment.notes.isNotBlank()) {
                    append(" • ")
                    append(payment.notes.trim())
                  }
                }
              Text(
                text = detailLine,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = formatCurrency(payment.amountPaid, strings),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusPalette.success,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}
