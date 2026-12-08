package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Student
import com.example.data.model.StudentGender
import com.example.data.model.UiState
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.RoundedIconBadge
import com.example.ui.components.StatusPillBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorKpiPalette
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentProfileHistory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentProfileSheet(
  student: Student,
  historyState: UiState<StudentProfileHistory>,
  onDismiss: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val heroPalette = tutorKpiPalette().collected
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val displayRoll =
    if (strings.language == AppLanguage.BENGALI) student.roll.toBengaliDigits() else student.roll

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
      // Unified Hero Profile Card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, heroPalette.borderColor),
        modifier = Modifier.fillMaxWidth().testTag("profile_hero_card"),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .background(
                Brush.linearGradient(
                  colors =
                    listOf(
                      heroPalette.topColor,
                      heroPalette.bottomColor.copy(alpha = if (statusPalette.isDark) 0.92f else 0.78f),
                    )
                )
              )
              .padding(16.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
          ) {
            // Avatar with crisp surface ring
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.surface),
              shadowElevation = if (statusPalette.isDark) 0.dp else 3.dp,
            ) {
              AvatarInitialsBadge(
                name = student.name,
                size = 62.dp,
                cornerRadius = 18.dp,
                photoBase64 = student.photoBase64,
              )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = student.name,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f).padding(top = 2.dp),
                )

                Spacer(modifier = Modifier.width(4.dp))

                // Compact top-right Edit & Delete circles
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  HeroCircleActionButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = strings.editShortLabel,
                    tint = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    onClick = onEdit,
                    testTag = "profile_edit_button",
                  )
                  HeroCircleActionButton(
                    icon = Icons.Rounded.Delete,
                    contentDescription = strings.deleteButton,
                    tint = statusPalette.danger,
                    containerColor =
                      statusPalette.dangerContainer.copy(alpha = if (statusPalette.isDark) 0.85f else 0.9f),
                    borderColor = statusPalette.danger.copy(alpha = 0.18f),
                    onClick = onDelete,
                    testTag = "profile_delete_button",
                  )
                }
              }

              Spacer(modifier = Modifier.height(6.dp))

              val genderLabel =
                if (student.gender == StudentGender.FEMALE.name) strings.studentGenderFemale
                else strings.studentGenderMale
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                if (displayRoll.isNotBlank()) {
                  StatusPillBadge(
                    text = "${strings.rollBadgePrefix}: $displayRoll",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
                if (student.className.isNotBlank()) {
                  StatusPillBadge(
                    text = student.className,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
                StatusPillBadge(
                  text = genderLabel,
                  containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                  contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                )
              }

              Spacer(modifier = Modifier.height(8.dp))

              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = null,
                  tint = statusPalette.success,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "${formatCurrency(student.monthlyFee, strings)}${strings.perMonthSuffix}",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          if (student.phone.isNotBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HeroContactButton(
                icon = Icons.Rounded.Call,
                label = strings.callGuardianButton,
                contentColor = Color.White,
                containerColor = statusPalette.success,
                borderColor = null,
                onClick = {
                  context.startActivity(
                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:${student.phone.trim()}"))
                  )
                },
                modifier = Modifier.weight(1f).testTag("profile_call_button"),
              )
              HeroContactButton(
                icon = Icons.AutoMirrored.Rounded.Message,
                label = strings.sendSmsButton,
                contentColor = statusPalette.blue,
                containerColor =
                  if (statusPalette.isDark) statusPalette.blueContainer
                  else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                borderColor = statusPalette.blue.copy(alpha = 0.28f),
                onClick = {
                  context.startActivity(
                    Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${student.phone.trim()}"))
                  )
                },
                modifier = Modifier.weight(1f).testTag("profile_sms_button"),
              )
            }
          }
        }
      }

      // Attendance & Fee History Section
      when (historyState) {
        is UiState.Loading -> {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(10.dp))
              Text(strings.loadingMessage, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
        is UiState.Error -> Unit
        is UiState.Success -> {
          val history = historyState.data

          // Monthly Attendance Calendar Card
          StudentAttendanceCalendarCard(
            studentId = student.id,
            records = history.attendanceRecords,
          )

          // Monthly Fee Ledger Card (Paid, Partial & Due breakdown)
          StudentProfileFeeCard(
            student = student,
            payments = history.payments,
          )
        }
      }

      // Personal & Academic Metadata
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ProfileDetailLine(
            icon = Icons.Rounded.AccountBalanceWallet,
            label = strings.studentMonthlyFeeLabel,
            value = "${formatCurrency(student.monthlyFee, strings)}${strings.perMonthSuffix}",
            tint = statusPalette.orange,
            containerColor = statusPalette.orangeContainer,
          )
          if (student.subject.isNotBlank()) {
            ProfileDetailLine(
              icon = Icons.AutoMirrored.Rounded.MenuBook,
              label = strings.studentSubjectLabel,
              value = student.subject,
              tint = statusPalette.blue,
              containerColor = statusPalette.blueContainer,
            )
          }
          val fatherDisplay = student.fatherName.ifBlank { student.parentName }
          if (fatherDisplay.isNotBlank()) {
            ProfileDetailLine(
              icon = Icons.Rounded.FamilyRestroom,
              label = strings.studentFatherNameLabel,
              value = fatherDisplay,
              tint = statusPalette.purple,
              containerColor = statusPalette.purpleContainer,
            )
          }
          if (student.motherName.isNotBlank()) {
            ProfileDetailLine(
              icon = Icons.Rounded.Face,
              label = strings.studentMotherNameLabel,
              value = student.motherName,
              tint = statusPalette.purple,
              containerColor = statusPalette.purpleContainer,
            )
          }
          if (student.phone.isNotBlank()) {
            val phoneDisplay =
              if (strings.language == AppLanguage.BENGALI) student.phone.toBengaliDigits()
              else student.phone
            ProfileDetailLine(
              icon = Icons.Rounded.Phone,
              label = strings.studentPhoneLabel,
              value = phoneDisplay,
              tint = statusPalette.success,
              containerColor = statusPalette.successContainer,
            )
          }
          ProfileDetailLine(
            icon = Icons.Rounded.CalendarToday,
            label = strings.studentStartDateLabel,
            value = formatIsoDate(student.startDate, strings.language),
            tint = statusPalette.teal,
            containerColor = statusPalette.tealContainer,
          )
          if (student.notes.isNotBlank()) {
            ProfileDetailLine(
              icon = Icons.AutoMirrored.Rounded.Notes,
              label = strings.studentNotesLabel,
              value = student.notes,
              tint = MaterialTheme.colorScheme.primary,
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HeroCircleActionButton(
  icon: ImageVector,
  contentDescription: String,
  tint: Color,
  containerColor: Color,
  borderColor: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(CircleShape)
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = containerColor,
      shape = CircleShape,
      border = BorderStroke(1.dp, borderColor),
      modifier = Modifier.size(34.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = tint,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun HeroContactButton(
  icon: ImageVector,
  label: String,
  contentColor: Color,
  containerColor: Color,
  borderColor: Color?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(14.dp),
    border = borderColor?.let { BorderStroke(1.dp, it) },
    modifier =
      modifier.height(48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = contentColor,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = contentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ProfileDetailLine(
  icon: ImageVector,
  label: String,
  value: String,
  tint: Color,
  containerColor: Color,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    RoundedIconBadge(
      icon = icon,
      tint = tint,
      containerColor = containerColor,
      size = 32.dp,
      iconSize = 17.dp,
      cornerRadius = 10.dp,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column {
      Text(
        text = label.removeSuffix(" *"),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
