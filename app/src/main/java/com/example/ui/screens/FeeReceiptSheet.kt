package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FeePayment
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.paymentMethodLabel
import com.example.ui.theme.tutorStatusPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalReceiptSheet(
  payment: FeePayment,
  teacherName: String,
  instituteName: String?,
  onDismiss: () -> Unit,
  onDeletePayment: (FeePayment) -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val receiptCode = payment.id.takeLast(6).uppercase().ifBlank { "TK0001" }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Digital Money Receipt Card
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (statusPalette.isDark) 0.dp else 2.dp,
        modifier =
          Modifier.fillMaxWidth()
            .border(
              1.dp,
              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
              RoundedCornerShape(22.dp),
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          // Top Academy / Tutor Header + PAID Stamp
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier =
                  Modifier.size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.School,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(21.dp),
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = instituteName?.takeIf { it.isNotBlank() } ?: strings.appName,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = teacherName,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            Surface(
              color = statusPalette.successContainer,
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.border(
                  1.dp,
                  statusPalette.success.copy(alpha = 0.35f),
                  RoundedCornerShape(50),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint = statusPalette.success,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = strings.receiptPaidStamp,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = statusPalette.success,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.digitalReceiptTitle,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "${strings.receiptNumberLabel}$receiptCode",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Highlighted Amount Block
          Surface(
            color = statusPalette.successContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = strings.paidAmountLabel,
                style = MaterialTheme.typography.labelMedium,
                color = statusPalette.success,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = formatCurrency(payment.amountPaid, strings),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = statusPalette.success,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          ReceiptRow(label = strings.studentNameLabel.removeSuffix(" *"), value = payment.studentName)
          ReceiptRow(label = strings.studentClassLabel.removeSuffix(" *"), value = payment.className)
          ReceiptRow(
            label = strings.feesSummaryModeTab,
            value = formatMonthKey(payment.monthKey, strings.language),
          )
          ReceiptRow(
            label = strings.paymentDateLabel,
            value = formatIsoDate(payment.paymentDate, strings.language),
          )
          ReceiptRow(
            label = strings.paymentMethodLabel,
            value = paymentMethodLabel(payment.paymentMethod, strings),
          )
          if (payment.notes.isNotBlank()) {
            ReceiptRow(label = strings.paymentNotesLabel, value = payment.notes)
          }
        }
      }

      // Share & Delete Actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = { onDeletePayment(payment) },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.height(48.dp).testTag("receipt_sheet_delete_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Delete,
            contentDescription = strings.deleteButton,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(strings.deleteButton, color = MaterialTheme.colorScheme.error)
        }

        Button(
          onClick = {
            val header = instituteName?.takeIf { it.isNotBlank() } ?: strings.appName
            val shareText =
              buildString {
                appendLine("$header — ${strings.digitalReceiptTitle}")
                appendLine("${strings.receiptNumberLabel}$receiptCode (${strings.receiptPaidStamp})")
                appendLine("--------------------")
                appendLine("${strings.studentNameLabel.removeSuffix(" *")}: ${payment.studentName}")
                appendLine("${strings.studentClassLabel.removeSuffix(" *")}: ${payment.className}")
                appendLine("${strings.feesSummaryModeTab}: ${formatMonthKey(payment.monthKey, strings.language)}")
                appendLine("${strings.paidAmountLabel}: ${formatCurrency(payment.amountPaid, strings)}")
                appendLine("${strings.paymentDateLabel}: ${formatIsoDate(payment.paymentDate, strings.language)}")
                appendLine("${strings.paymentMethodLabel}: ${paymentMethodLabel(payment.paymentMethod, strings)}")
                if (payment.notes.isNotBlank()) {
                  appendLine("${strings.paymentNotesLabel}: ${payment.notes}")
                }
                appendLine("--------------------")
                append(teacherName)
              }
            val sendIntent =
              Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
              }
            context.startActivity(Intent.createChooser(sendIntent, strings.shareReceiptButton))
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("receipt_sheet_share_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(strings.shareReceiptButton)
        }
      }
    }
  }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.45f),
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
