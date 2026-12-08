package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FeePayment
import com.example.data.model.PaymentMethod
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.isoDateFromMillis
import com.example.ui.i18n.millisFromIsoDate
import com.example.ui.i18n.paymentMethodLabel
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.i18n.todayIsoDate
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentMonthlyFeeSummary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CollectFeeDialog(
  summary: StudentMonthlyFeeSummary,
  monthKey: String,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    amountPaid: Long,
    paymentDate: String,
    paymentMethod: PaymentMethod,
    notes: String,
  ) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val defaultAmount =
    when {
      summary.dueAmount > 0L -> summary.dueAmount.toString()
      summary.expectedFee > 0L -> summary.expectedFee.toString()
      else -> ""
    }

  var amountText by remember { mutableStateOf(defaultAmount) }
  var paymentDate by remember { mutableStateOf(todayIsoDate()) }
  var selectedMethod by remember { mutableStateOf(PaymentMethod.CASH) }
  var notes by remember { mutableStateOf("") }
  var amountError by remember { mutableStateOf<String?>(null) }
  var showDatePicker by remember { mutableStateOf(false) }

  val displayRoll =
    if (strings.language == AppLanguage.BENGALI) summary.student.roll.toBengaliDigits()
    else summary.student.roll

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(max = 660.dp)
          .imePadding()
          .navigationBarsPadding(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.collectFeeDialogTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = formatMonthKey(monthKey, strings.language),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(imageVector = Icons.Rounded.Close, contentDescription = strings.cancelButton)
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Student Summary Card
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              AvatarInitialsBadge(name = summary.student.name, size = 40.dp, cornerRadius = 12.dp)
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = summary.student.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text =
                    listOfNotNull(
                      displayRoll.trim().takeIf { it.isNotBlank() }?.let { "${strings.rollBadgePrefix}: $it" },
                      summary.student.className.takeIf { it.isNotBlank() },
                    ).joinToString(" • "),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column {
                Text(
                  text = strings.monthlyFeeShortLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = formatCurrency(summary.expectedFee, strings),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
              }
              Column {
                Text(
                  text = strings.paidAmountLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = formatCurrency(summary.paidAmount, strings),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = statusPalette.success,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = strings.dueAmountLabel,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text = formatCurrency(summary.dueAmount, strings),
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (summary.dueAmount > 0L) statusPalette.danger
                    else statusPalette.success,
                )
              }
            }
          }
        }

        // Amount input + Full Due & Half Due quick chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = amountText,
            onValueChange = { input ->
              amountText = input.toEnglishDigits().filter { it.isDigit() }.take(7)
              amountError = null
            },
            label = { Text(strings.feeAmountLabel) },
            leadingIcon = {
              Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            isError = amountError != null,
            supportingText = amountError?.let { err -> { Text(err) } },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("fee_amount_input"),
          )

          if (summary.dueAmount > 0L) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (amountText != summary.dueAmount.toString()) {
                AssistChip(
                  onClick = {
                    amountText = summary.dueAmount.toString()
                    amountError = null
                  },
                  label = {
                    Text("${strings.useFullDueChip}: ${formatCurrency(summary.dueAmount, strings)}")
                  },
                  modifier = Modifier.testTag("fee_full_due_chip"),
                )
              }
              val halfDue = summary.dueAmount / 2L
              if (halfDue > 0L && amountText != halfDue.toString()) {
                AssistChip(
                  onClick = {
                    amountText = halfDue.toString()
                    amountError = null
                  },
                  label = {
                    Text("${strings.quickHalfDueChip}: ${formatCurrency(halfDue, strings)}")
                  },
                  modifier = Modifier.testTag("fee_half_due_chip"),
                )
              }
            }
          }
        }

        // Payment Method
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.paymentMethodLabel,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            PaymentMethod.entries.forEach { method ->
              val selected = selectedMethod == method
              FilterChip(
                selected = selected,
                onClick = { selectedMethod = method },
                label = { Text(paymentMethodLabel(method.name, strings)) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
                modifier = Modifier.testTag("fee_method_${method.name}"),
              )
            }
          }
        }

        // Payment Date
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .clickable { showDatePicker = true }
              .testTag("fee_payment_date_button")
        ) {
          OutlinedTextField(
            value = formatIsoDate(paymentDate, strings.language),
            onValueChange = {},
            readOnly = true,
            enabled = false,
            label = { Text(strings.paymentDateLabel) },
            leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
            shape = RoundedCornerShape(14.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLeadingIconColor = MaterialTheme.colorScheme.primary,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
              ),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        OutlinedTextField(
          value = notes,
          onValueChange = { notes = it.take(200) },
          label = { Text(strings.paymentNotesLabel) },
          placeholder = { Text(strings.paymentNotesPlaceholder) },
          leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().testTag("fee_notes_input"),
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text(strings.cancelButton)
        }
        Button(
          onClick = {
            val parsed = amountText.toEnglishDigits().toLongOrNull() ?: 0L
            if (parsed !in 1L..1_000_000L) {
              amountError = strings.invalidPaymentAmountError
            } else {
              onSave(parsed, paymentDate, selectedMethod, notes.trim())
            }
          },
          enabled = !isSaving,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("save_fee_payment_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.savingText)
          } else {
            Text(strings.saveButton)
          }
        }
      }
    }
  }

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(initialSelectedDateMillis = millisFromIsoDate(paymentDate))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              paymentDate = isoDateFromMillis(millis)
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

@Composable
fun StudentPaymentHistoryDialog(
  summary: StudentMonthlyFeeSummary,
  monthKey: String,
  onDismiss: () -> Unit,
  onOpenReceipt: (FeePayment) -> Unit,
  onDeletePayment: (FeePayment) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(
          text = summary.student.name,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${strings.studentPaymentHistoryTitle} • ${formatMonthKey(monthKey, strings.language)}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        summary.payments.forEach { payment ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            shape = RoundedCornerShape(14.dp),
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onOpenReceipt(payment) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = formatCurrency(payment.amountPaid, strings),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = statusPalette.success,
                )
                Text(
                  text =
                    "${formatIsoDate(payment.paymentDate, strings.language)} • ${paymentMethodLabel(payment.paymentMethod, strings)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (payment.notes.isNotBlank()) {
                  Text(
                    text = payment.notes,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              IconButton(
                onClick = { onDeletePayment(payment) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Delete,
                  contentDescription = strings.deleteContentDesc,
                  tint = MaterialTheme.colorScheme.error,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text(strings.okButton) }
    },
  )
}

@Composable
fun DeletePaymentConfirmDialog(
  payment: FeePayment,
  onDismiss: () -> Unit,
  onConfirmDelete: () -> Unit,
) {
  val strings = LocalStrings.current
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.deletePaymentTitle) },
    text = {
      Text(
        "${payment.studentName} • ${formatCurrency(payment.amountPaid, strings)}\n${strings.deletePaymentConfirmMessage}"
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirmDelete,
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
      TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
    },
  )
}
