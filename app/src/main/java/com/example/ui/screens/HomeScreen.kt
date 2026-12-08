package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PaymentMethod
import com.example.data.model.Student
import com.example.data.model.StudentFeeStatus
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.PremiumEmptyStateCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatNumber
import com.example.ui.theme.KpiCardColors
import com.example.ui.theme.tutorKpiPalette
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.MonthlyFeeOverview
import com.example.ui.viewmodel.StudentMonthlyFeeSummary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
  teacherDisplayName: String,
  profilePhotoPath: String?,
  themeMode: AppThemeMode,
  language: AppLanguage,
  classesState: UiState<List<TutorClass>>,
  totalStudentsCount: Int,
  currentMonthFeeOverview: MonthlyFeeOverview?,
  todayPresentCount: Int,
  todayAbsentCount: Int,
  todayUnmarkedCount: Int,
  isFeeSaving: Boolean,
  onThemeModeChange: (AppThemeMode) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onOpenProfile: () -> Unit,
  onOpenSettings: () -> Unit,
  onSearchStudents: () -> Unit,
  onSignOut: () -> Unit,
  onNavigateToStudents: () -> Unit,
  onNavigateToFees: () -> Unit,
  onNavigateToAttendance: () -> Unit,
  onQuickRecordPayment: (
    student: Student,
    monthKey: String,
    amountPaid: Long,
    paymentDate: String,
    paymentMethod: PaymentMethod,
    notes: String,
    onDone: () -> Unit,
  ) -> Unit,
  isStudentsLoaded: Boolean = true,
  onAddStudentClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val status = tutorStatusPalette()
  val kpiPalette = tutorKpiPalette()
  val classes = (classesState as? UiState.Success)?.data ?: emptyList()

  val feeCollectionRatePercent = currentMonthFeeOverview?.collectionRatePercent ?: 0
  val feeExpectedAmount = currentMonthFeeOverview?.totalExpected ?: 0L
  val feeCollectedAmount = currentMonthFeeOverview?.totalCollected ?: 0L
  val feeDueAmount = currentMonthFeeOverview?.totalDue ?: 0L
  val pendingDueSummaries =
    remember(currentMonthFeeOverview) {
      currentMonthFeeOverview?.studentSummaries
        ?.filter { it.status == StudentFeeStatus.DUE || it.status == StudentFeeStatus.PARTIAL }
        ?.sortedByDescending { it.dueAmount }
        ?: emptyList()
    }

  val todayTotalEligible = todayPresentCount + todayAbsentCount + todayUnmarkedCount
  val monthKey = currentMonthKey()

  var quickCollectingFor by remember { mutableStateOf<StudentMonthlyFeeSummary?>(null) }

  Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
    HomeCurvedHeroHeader(
      teacherDisplayName = teacherDisplayName,
      profilePhotoPath = profilePhotoPath,
      themeMode = themeMode,
      language = language,
      onThemeModeChange = onThemeModeChange,
      onLanguageChange = onLanguageChange,
      onOpenProfile = onOpenProfile,
      onOpenSettings = onOpenSettings,
      onSearchStudents = onSearchStudents,
      onSignOut = onSignOut,
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // 1. Dashboard Header Row ("আজকের ড্যাশবোর্ড" • "ডিসেম্বর ২০২৬")
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = strings.homeDashboardTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Surface(
            color =
              MaterialTheme.colorScheme.surfaceVariant.copy(
                alpha = if (status.isDark) 0.72f else 0.78f,
              ),
            shape = RoundedCornerShape(50),
            border =
              BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
          ) {
            Text(
              text = formatMonthKey(monthKey, strings.language),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              maxLines = 1,
            )
          }
        }
      }

      if (isStudentsLoaded && totalStudentsCount == 0 && onAddStudentClick != null) {
        item {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            PremiumEmptyStateCard(
              icon = Icons.Rounded.Group,
              title = strings.noStudentsTitle,
              description = strings.noStudentsDesc,
              actionLabel = strings.addStudentFab,
              actionIcon = Icons.Rounded.PersonAdd,
              actionTestTag = "home_empty_add_student_button",
              onAction = onAddStudentClick,
            )
          }
        }
      }

      // 2. 2x2 Jewel-Tinted KPI Dashboard Grid (Students, Monthly Collected, Due, Today Present Ratio)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            HomeDashboardKpiCard(
              icon = Icons.Rounded.Group,
              colors = kpiPalette.students,
              isDark = kpiPalette.isDark,
              value = formatNumber(totalStudentsCount.toLong(), strings.language),
              label = strings.totalStudentsLabel,
              onClick = onNavigateToStudents,
              modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_kpi_students"),
            )

            HomeDashboardKpiCard(
              icon = Icons.Rounded.AccountBalanceWallet,
              colors = kpiPalette.collected,
              isDark = kpiPalette.isDark,
              value = formatCurrency(feeCollectedAmount, strings),
              label = strings.homeThisMonthCollectedLabel,
              onClick = onNavigateToFees,
              modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_kpi_collected"),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            val dueColors = if (feeDueAmount > 0L) kpiPalette.dueActive else kpiPalette.dueCleared
            HomeDashboardKpiCard(
              icon = Icons.Rounded.HourglassBottom,
              colors = dueColors,
              isDark = kpiPalette.isDark,
              value = formatCurrency(feeDueAmount, strings),
              label = strings.dueAmountLabel,
              onClick = onNavigateToFees,
              modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_kpi_due"),
            )

            val presentRatioText =
              "${formatNumber(todayPresentCount.toLong(), strings.language)}/${formatNumber(todayTotalEligible.toLong(), strings.language)}"
            HomeDashboardKpiCard(
              icon = Icons.Rounded.CheckCircle,
              colors = kpiPalette.attendance,
              isDark = kpiPalette.isDark,
              value = presentRatioText,
              label = strings.homeTodayPresentRatioLabel,
              onClick = onNavigateToAttendance,
              modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_kpi_attendance"),
            )
          }
        }
      }

      // 3. Monthly Fee Progress Card ("চলতি মাসের বেতন" + % + progress bar + আদায় / মোট পাওনা)
      item {
        val animatedFeeFraction by
          animateFloatAsState(
            targetValue = (feeCollectionRatePercent.coerceIn(0, 100)) / 100f,
            animationSpec = tween(durationMillis = 550),
            label = "homeFeeBar",
          )

        HomeSectionCard(
          onClick = onNavigateToFees,
          modifier = Modifier.testTag("home_fee_summary_card"),
        ) {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier =
                    Modifier.size(30.dp)
                      .clip(RoundedCornerShape(9.dp))
                      .background(
                        status.successContainer.copy(alpha = if (status.isDark) 0.9f else 0.8f),
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = status.success,
                    modifier = Modifier.size(17.dp),
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = strings.homeCurrentMonthFeesTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Spacer(modifier = Modifier.width(8.dp))

              Surface(
                color = status.successContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, status.success.copy(alpha = 0.25f)),
              ) {
                Text(
                  text = "${formatNumber(feeCollectionRatePercent.toLong(), strings.language)}%",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = status.success,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Smooth rounded linear progress track
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(9.dp)
                  .clip(RoundedCornerShape(50))
                  .background(status.success.copy(alpha = 0.14f)),
            ) {
              if (animatedFeeFraction > 0f) {
                Box(
                  modifier =
                    Modifier.fillMaxWidth(animatedFeeFraction)
                      .fillMaxHeight()
                      .clip(RoundedCornerShape(50))
                      .background(status.success),
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  "${strings.collectedAmountLabel}: ${formatCurrency(feeCollectedAmount, strings)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = status.success,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text =
                  "${strings.homeTotalPayableLabel}: ${formatCurrency(feeExpectedAmount, strings)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // 4. Today's Attendance Summary Card (3 colored status pills + smooth attendance bar)
      item {
        val presentFractionTarget =
          if (todayTotalEligible > 0) (todayPresentCount.toFloat() / todayTotalEligible.toFloat())
          else 0f
        val absentFractionTarget =
          if (todayTotalEligible > 0) (todayAbsentCount.toFloat() / todayTotalEligible.toFloat())
          else 0f
        val animatedPresentFraction by
          animateFloatAsState(
            targetValue = presentFractionTarget.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 550),
            label = "homeAttendancePresentBar",
          )
        val animatedAbsentFraction by
          animateFloatAsState(
            targetValue = absentFractionTarget.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 550),
            label = "homeAttendanceAbsentBar",
          )

        HomeSectionCard(
          onClick = onNavigateToAttendance,
          modifier = Modifier.testTag("home_attendance_summary_card"),
        ) {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
            HomeCardHeader(
              icon = Icons.AutoMirrored.Rounded.FactCheck,
              iconTint = status.blue,
              iconContainerColor = status.blueContainer,
              title = strings.todayAttendanceTitle,
              actionLabel = strings.homeTakeAttendanceCta,
              onActionClick = onNavigateToAttendance,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              HomeAttendancePillChip(
                text =
                  "${strings.presentLabel} ${formatNumber(todayPresentCount.toLong(), strings.language)}",
                accentColor = status.success,
                containerColor = status.successContainer,
                modifier = Modifier.weight(1f),
              )
              HomeAttendancePillChip(
                text =
                  "${strings.absentLabel} ${formatNumber(todayAbsentCount.toLong(), strings.language)}",
                accentColor = status.danger,
                containerColor = status.dangerContainer,
                modifier = Modifier.weight(1f),
              )
              HomeAttendancePillChip(
                text =
                  "${strings.attendanceUnmarkedLabel} ${formatNumber(todayUnmarkedCount.toLong(), strings.language)}",
                accentColor = status.warning,
                containerColor = status.warningContainer,
                modifier = Modifier.weight(1f),
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(50))
                  .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(
                      alpha = if (status.isDark) 0.8f else 0.9f,
                    ),
                  ),
            ) {
              if (animatedPresentFraction > 0f) {
                Box(
                  modifier =
                    Modifier.fillMaxWidth(animatedPresentFraction)
                      .fillMaxHeight()
                      .background(status.success),
                )
              }
              if (animatedAbsentFraction > 0f) {
                val remaining = (1f - animatedPresentFraction).coerceAtLeast(0.001f)
                val relativeAbsent = (animatedAbsentFraction / remaining).coerceIn(0f, 1f)
                Box(
                  modifier =
                    Modifier.fillMaxWidth(relativeAbsent)
                      .fillMaxHeight()
                      .background(status.danger),
                )
              }
            }
          }
        }
      }

      // 5. Actionable Pending Dues Card (expandable inline drawer)
      item {
        PendingDuesCard(
          pendingDues = pendingDueSummaries,
          totalStudentsCount = totalStudentsCount,
          onCollectDue = { summary -> quickCollectingFor = summary },
        )
      }

      // 6. Configured Classes Strip
      if (classes.isNotEmpty() || classesState !is UiState.Success) {
        item {
          HomeSectionCard {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)) {
              HomeCardHeader(
                icon = Icons.Rounded.Class,
                iconTint = status.teal,
                iconContainerColor = status.tealContainer,
                title = strings.configuredClassesTitle,
                badgeText =
                  if (classes.isNotEmpty()) formatNumber(classes.size.toLong(), strings.language)
                  else null,
                actionLabel = if (classes.isNotEmpty()) strings.homeManageClassesCta else null,
                onActionClick = if (classes.isNotEmpty()) onOpenProfile else null,
              )

              Spacer(modifier = Modifier.height(12.dp))

              when (classesState) {
                is UiState.Loading -> {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp),
                  ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = strings.loadingMessage,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                is UiState.Error -> {
                  Text(
                    text = classesState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                  )
                }
                is UiState.Success -> {
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    classes.forEach { tutorClass ->
                      Surface(
                        color =
                          MaterialTheme.colorScheme.surfaceVariant.copy(
                            alpha = if (status.isDark) 0.6f else 0.62f,
                          ),
                        shape = RoundedCornerShape(50),
                        border =
                          BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                          ),
                      ) {
                        Row(
                          modifier =
                            Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Text(
                            text = tutorClass.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                          if (tutorClass.defaultMonthlyFee > 0L) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                              color =
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                              shape = RoundedCornerShape(50),
                            ) {
                              Text(
                                text = formatCurrency(tutorClass.defaultMonthlyFee, strings),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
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
        }
      }
    }
  }

  quickCollectingFor?.let { targetSummary ->
    CollectFeeDialog(
      summary = targetSummary,
      monthKey = monthKey,
      isSaving = isFeeSaving,
      onDismiss = { quickCollectingFor = null },
      onSave = { amount, date, method, notes ->
        onQuickRecordPayment(targetSummary.student, monthKey, amount, date, method, notes) {
          quickCollectingFor = null
        }
      },
    )
  }
}

@Composable
private fun HomeDashboardKpiCard(
  icon: ImageVector,
  colors: KpiCardColors,
  isDark: Boolean,
  value: String,
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 1.5.dp),
    border = BorderStroke(1.dp, colors.borderColor),
    modifier = modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
  ) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.linearGradient(colors = listOf(colors.topColor, colors.bottomColor)),
          ),
    ) {
      // Subtle diagonal glass highlight sheen matching the approved design
      Canvas(modifier = Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        val sheen =
          Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.68f, 0f)
            lineTo(w * 0.24f, h)
            lineTo(0f, h)
            close()
          }
        drawPath(
          path = sheen,
          color = Color.White.copy(alpha = if (isDark) 0.04f else 0.32f),
        )
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.iconBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = colors.iconTint,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(modifier = Modifier.width(9.dp))
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.9f else 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = value,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = colors.valueColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun HomeAttendancePillChip(
  text: String,
  accentColor: Color,
  containerColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      textAlign = TextAlign.Center,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
    )
  }
}
