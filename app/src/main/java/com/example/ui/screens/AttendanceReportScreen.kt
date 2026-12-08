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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceStatus
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.PremiumEmptyStateCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.currentYearNumber
import com.example.ui.i18n.formatIsoDateFullMonthWithWeekday
import com.example.ui.i18n.formatMonthKey
import com.example.ui.i18n.formatMonthNumberName
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.formatNumericSlashDate
import com.example.ui.i18n.formatTimestampTime
import com.example.ui.i18n.isoDateFromMillis
import com.example.ui.i18n.millisFromIsoDate
import com.example.ui.i18n.parseMonthKeyYearAndMonth
import com.example.ui.i18n.toBengaliDigits
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.DailyAttendanceOverview
import com.example.ui.viewmodel.MonthlyAttendanceOverview
import com.example.ui.viewmodel.YearlyAttendanceOverview
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceReportScreen(
  selectedDateKey: String,
  dailyOverviewState: UiState<DailyAttendanceOverview>,
  selectedMonthKey: String,
  monthlyOverviewState: UiState<MonthlyAttendanceOverview>,
  selectedYear: Int,
  yearlyOverviewState: UiState<YearlyAttendanceOverview>,
  classes: List<TutorClass>,
  classFilter: String?,
  teacherName: String,
  instituteName: String?,
  onBack: () -> Unit,
  onSelectDate: (String) -> Unit,
  onSelectMonth: (Int, Int) -> Unit,
  onSelectMonthKey: (String) -> Unit,
  onSelectYear: (Int) -> Unit,
  onClassFilterChange: (String?) -> Unit,
  onPeriodModeChange: (ReportPeriodMode) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var periodMode by rememberSaveable { mutableStateOf(ReportPeriodMode.MONTHLY) }
  androidx.compose.runtime.LaunchedEffect(periodMode) { onPeriodModeChange(periodMode) }
  var showDatePicker by remember { mutableStateOf(false) }
  var classMenuExpanded by remember { mutableStateOf(false) }
  var isExportingPdf by remember { mutableStateOf(false) }

  val classDisplayLabel = classFilter ?: strings.allClassesFilter

  val availableClasses =
    remember(classes, dailyOverviewState, monthlyOverviewState, yearlyOverviewState) {
      val ordered = LinkedHashSet<String>()
      classes.forEach { if (it.name.isNotBlank()) ordered.add(it.name) }
      (dailyOverviewState as? UiState.Success)?.data?.items?.forEach {
        if (it.student.className.isNotBlank()) ordered.add(it.student.className)
      }
      (monthlyOverviewState as? UiState.Success)?.data?.studentSummaries?.forEach {
        if (it.student.className.isNotBlank()) ordered.add(it.student.className)
      }
      (yearlyOverviewState as? UiState.Success)?.data?.studentSummaries?.forEach {
        if (it.student.className.isNotBlank()) ordered.add(it.student.className)
      }
      ordered.toList()
    }

  val baseYear = currentYearNumber()
  val yearOptions =
    remember(baseYear, selectedYear, selectedMonthKey) {
      val (mYear, _) = parseMonthKeyYearAndMonth(selectedMonthKey)
      ((baseYear - 3)..(baseYear + 1)).plus(selectedYear).plus(mYear).distinct().sorted()
        .map { yr ->
          val label =
            if (strings.language == AppLanguage.BENGALI) yr.toString().toBengaliDigits()
            else yr.toString()
          yr to label
        }
    }

  val monthOptions =
    remember(strings.language) {
      (1..12).map { m -> m to formatMonthNumberName(m, strings.language) }
    }

  // Scoped Daily data
  val dailyOverview = (dailyOverviewState as? UiState.Success)?.data
  val scopedDailyItems =
    remember(dailyOverview, classFilter) {
      val items = dailyOverview?.items.orEmpty()
      if (classFilter == null) items
      else items.filter { it.student.className.equals(classFilter, ignoreCase = true) }
    }
  val scopedDailyHasAnyMarks =
    remember(scopedDailyItems) { scopedDailyItems.any { it.status != null } }

  // Scoped Monthly data
  val monthlyOverview = (monthlyOverviewState as? UiState.Success)?.data
  val scopedMonthlySummaries =
    remember(monthlyOverview, classFilter) {
      val list = monthlyOverview?.studentSummaries.orEmpty()
      if (classFilter == null) list
      else list.filter { it.student.className.equals(classFilter, ignoreCase = true) }
    }
  val scopedMonthClassDays =
    remember(scopedMonthlySummaries) {
      scopedMonthlySummaries
        .flatMap { it.records }
        .mapNotNull { it.dateKey.takeIf(String::isNotBlank) }
        .distinct()
        .size
    }
  val scopedMonthAvgRate =
    remember(scopedMonthlySummaries) {
      val p = scopedMonthlySummaries.sumOf { it.presentCount }
      val a = scopedMonthlySummaries.sumOf { it.absentCount }
      val total = p + a
      if (total > 0) ((p.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    }
  val scopedMonthDayLogs =
    remember(scopedMonthlySummaries) {
      scopedMonthlySummaries
        .flatMap { it.records }
        .filter { it.dateKey.isNotBlank() }
        .groupBy { it.dateKey }
        .entries
        .sortedBy { it.key }
        .map { (dateKey, records) ->
          dateKey to records.mapNotNull { it.updatedAt?.toDate()?.time }.maxOrNull()
        }
    }

  // Scoped Yearly data
  val yearlyOverview = (yearlyOverviewState as? UiState.Success)?.data
  val scopedYearlySummaries =
    remember(yearlyOverview, classFilter) {
      val list = yearlyOverview?.studentSummaries.orEmpty()
      if (classFilter == null) list
      else list.filter { it.student.className.equals(classFilter, ignoreCase = true) }
    }
  val scopedYearClassDays =
    remember(scopedYearlySummaries) {
      scopedYearlySummaries
        .flatMap { it.records }
        .mapNotNull { it.dateKey.takeIf(String::isNotBlank) }
        .distinct()
        .size
    }
  val scopedYearAvgRate =
    remember(scopedYearlySummaries) {
      val p = scopedYearlySummaries.sumOf { it.presentCount }
      val a = scopedYearlySummaries.sumOf { it.absentCount }
      val total = p + a
      if (total > 0) ((p.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
    }
  val scopedYearMonthBreakdown =
    remember(scopedYearlySummaries) {
      scopedYearlySummaries
        .flatMap { it.records }
        .filter { it.dateKey.length >= 7 }
        .groupBy { it.dateKey.substring(0, 7) }
        .entries
        .sortedBy { it.key }
        .map { (monthKey, records) ->
          val days = records.mapNotNull { it.dateKey.takeIf(String::isNotBlank) }.distinct().size
          val p = records.count { it.status == AttendanceStatus.PRESENT.name }
          val a = records.count { it.status == AttendanceStatus.ABSENT.name }
          val total = p + a
          val rate =
            if (total > 0) ((p.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
          Triple(monthKey, days, rate)
        }
    }

  val canExportPdf =
    when (periodMode) {
      ReportPeriodMode.DAILY -> dailyOverview != null && scopedDailyHasAnyMarks
      ReportPeriodMode.MONTHLY -> monthlyOverview != null && scopedMonthClassDays > 0
      ReportPeriodMode.YEARLY -> yearlyOverview != null && scopedYearClassDays > 0
    }

  fun buildPdfPayload(): AttendanceReportPdfPayload? {
    val instHeader = instituteName?.takeIf { it.isNotBlank() } ?: strings.appName
    val footer = teacherName
    return when (periodMode) {
      ReportPeriodMode.DAILY -> {
        if (dailyOverview == null || !scopedDailyHasAnyMarks) null
        else {
          AttendanceReportPdfPayload.Daily(
            fileBaseName = "attendance_daily_$selectedDateKey",
            title = strings.reportDailySubtitle,
            subtitle = strings.reportTitle,
            classLabel = classDisplayLabel,
            instituteHeader = instHeader,
            teacherFooter = footer,
            dateDisplay = formatIsoDateFullMonthWithWeekday(selectedDateKey, strings.language),
            timeDisplay =
              dailyOverview.lastMarkedAtMillis?.let { formatTimestampTime(it, strings.language) },
            rows =
              scopedDailyItems.map { item ->
                val r = item.student.roll.trim()
                val rollStr =
                  if (r.isBlank()) "-"
                  else if (strings.language == AppLanguage.BENGALI) r.toBengaliDigits() else r
                val (stText, isP) =
                  when (item.status) {
                    AttendanceStatus.PRESENT -> strings.presentLabel to true
                    AttendanceStatus.ABSENT -> strings.absentLabel to false
                    null -> strings.attendanceUnmarkedLabel to null
                  }
                DailyPdfRow(
                  roll = rollStr,
                  name = item.student.name,
                  statusText = stText,
                  isPresent = isP,
                )
              },
          )
        }
      }
      ReportPeriodMode.MONTHLY -> {
        if (monthlyOverview == null || scopedMonthClassDays == 0) null
        else {
          AttendanceReportPdfPayload.SummaryLedger(
            fileBaseName = "attendance_monthly_$selectedMonthKey",
            title = strings.reportMonthlySubtitle,
            subtitle = strings.reportTitle,
            classLabel = classDisplayLabel,
            instituteHeader = instHeader,
            teacherFooter = footer,
            periodDisplay = formatMonthKey(selectedMonthKey, strings.language),
            workingDaysLabel = strings.reportWorkingDaysLabel,
            workingDaysValue = formatNumber(scopedMonthClassDays.toLong(), strings.language),
            avgRateLabel = strings.attendanceAvgRateLabel,
            avgRateValue = "${formatNumber(scopedMonthAvgRate.toLong(), strings.language)}%",
            rows =
              scopedMonthlySummaries.map { summary ->
                val r = summary.student.roll.trim()
                val rollStr =
                  if (r.isBlank()) "-"
                  else if (strings.language == AppLanguage.BENGALI) r.toBengaliDigits() else r
                SummaryPdfRow(
                  roll = rollStr,
                  name = summary.student.name,
                  presentText = formatNumber(summary.presentCount.toLong(), strings.language),
                  absentText = formatNumber(summary.absentCount.toLong(), strings.language),
                  rateText =
                    "${formatNumber(summary.attendanceRatePercent.toLong(), strings.language)}%",
                )
              },
          )
        }
      }
      ReportPeriodMode.YEARLY -> {
        if (yearlyOverview == null || scopedYearClassDays == 0) null
        else {
          val yearStr =
            if (strings.language == AppLanguage.BENGALI) selectedYear.toString().toBengaliDigits()
            else selectedYear.toString()
          AttendanceReportPdfPayload.SummaryLedger(
            fileBaseName = "attendance_yearly_$selectedYear",
            title = strings.reportYearlySubtitle,
            subtitle = strings.reportTitle,
            classLabel = classDisplayLabel,
            instituteHeader = instHeader,
            teacherFooter = footer,
            periodDisplay = "$yearStr (${strings.reportYearSuffix})",
            workingDaysLabel = strings.reportWorkingDaysLabel,
            workingDaysValue = formatNumber(scopedYearClassDays.toLong(), strings.language),
            avgRateLabel = strings.attendanceAvgRateLabel,
            avgRateValue = "${formatNumber(scopedYearAvgRate.toLong(), strings.language)}%",
            rows =
              scopedYearlySummaries.map { summary ->
                val r = summary.student.roll.trim()
                val rollStr =
                  if (r.isBlank()) "-"
                  else if (strings.language == AppLanguage.BENGALI) r.toBengaliDigits() else r
                SummaryPdfRow(
                  roll = rollStr,
                  name = summary.student.name,
                  presentText = formatNumber(summary.presentCount.toLong(), strings.language),
                  absentText = formatNumber(summary.absentCount.toLong(), strings.language),
                  rateText =
                    "${formatNumber(summary.attendanceRatePercent.toLong(), strings.language)}%",
                )
              },
          )
        }
      }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    bottomBar = {
      if (canExportPdf) {
        Surface(
          color = MaterialTheme.colorScheme.background,
          tonalElevation = 2.dp,
        ) {
          Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(
              modifier =
                Modifier.widthIn(max = 720.dp)
                  .fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Button(
                onClick = {
                  val payload = buildPdfPayload() ?: return@Button
                  val res = openReportPrintPreviewAndDownload(context, payload, strings)
                  res.onFailure {
                    scope.launch { snackbarHostState.showSnackbar(strings.reportPdfErrorMsg) }
                  }
                },
                enabled = !isExportingPdf,
                shape = RoundedCornerShape(14.dp),
                modifier =
                  Modifier.weight(1f).height(50.dp).testTag("report_download_pdf_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Download,
                  contentDescription = null,
                  modifier = Modifier.size(19.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = strings.reportViewAndDownloadButton,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
              }

              OutlinedButton(
                onClick = {
                  val payload = buildPdfPayload() ?: return@OutlinedButton
                  if (!isExportingPdf) {
                    isExportingPdf = true
                    scope.launch {
                      val res =
                        withContext(Dispatchers.IO) {
                          shareReportPdfFile(context, payload, strings)
                        }
                      isExportingPdf = false
                      res.onFailure {
                        snackbarHostState.showSnackbar(strings.reportPdfErrorMsg)
                      }
                    }
                  }
                },
                enabled = !isExportingPdf,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(50.dp).testTag("report_share_pdf_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Share,
                  contentDescription = strings.reportSharePdfDesc,
                  modifier = Modifier.size(19.dp),
                )
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 720.dp).align(Alignment.TopCenter),
      ) {
        // 1. Top Header Bar (Back button, centered Title, Class Pill)
        Row(
          modifier =
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = CircleShape,
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("report_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.backContentDesc,
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          Text(
            text = strings.reportTitle,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          Box {
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
              shape = RoundedCornerShape(50),
              border =
                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
              modifier =
                Modifier.heightIn(min = 40.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable(role = Role.Button) { classMenuExpanded = true }
                  .testTag("report_class_dropdown"),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(8.dp).clip(CircleShape).background(statusPalette.success),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = classDisplayLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowDown,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(16.dp),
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
              availableClasses.forEach { clsName ->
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

        // 2. Subtitle & 3-Tab Switcher
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val periodSubtitle =
            when (periodMode) {
              ReportPeriodMode.DAILY -> strings.reportDailySubtitle
              ReportPeriodMode.MONTHLY -> strings.reportMonthlySubtitle
              ReportPeriodMode.YEARLY -> strings.reportYearlySubtitle
            }
          Text(
            text =
              buildAnnotatedString {
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                  append("${strings.reportClassPrefix} ")
                }
                withStyle(
                  SpanStyle(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                  )
                ) {
                  append(classDisplayLabel)
                }
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                  append(" • $periodSubtitle")
                }
              },
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ReportPeriodTabButton(
              label = strings.reportTabDaily,
              selected = periodMode == ReportPeriodMode.DAILY,
              onClick = { periodMode = ReportPeriodMode.DAILY },
              modifier = Modifier.weight(1f).testTag("report_tab_daily"),
            )
            ReportPeriodTabButton(
              label = strings.reportTabMonthly,
              selected = periodMode == ReportPeriodMode.MONTHLY,
              onClick = { periodMode = ReportPeriodMode.MONTHLY },
              modifier = Modifier.weight(1f).testTag("report_tab_monthly"),
            )
            ReportPeriodTabButton(
              label = strings.reportTabYearly,
              selected = periodMode == ReportPeriodMode.YEARLY,
              onClick = { periodMode = ReportPeriodMode.YEARLY },
              modifier = Modifier.weight(1f).testTag("report_tab_yearly"),
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 3. Report Body
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          when (periodMode) {
            ReportPeriodMode.DAILY -> {
              item {
                Surface(
                  color = MaterialTheme.colorScheme.surface,
                  shape = RoundedCornerShape(14.dp),
                  border =
                    if (statusPalette.isDark) {
                      BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                      )
                    } else null,
                  shadowElevation = if (statusPalette.isDark) 0.dp else 1.5.dp,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 50.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .clickable(role = Role.Button) { showDatePicker = true }
                      .testTag("report_date_dropdown"),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                      modifier = Modifier.weight(1f),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text =
                          formatIsoDateFullMonthWithWeekday(selectedDateKey, strings.language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Icon(
                      imageVector = Icons.Rounded.KeyboardArrowDown,
                      contentDescription = strings.attendancePickDateDesc,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }

              when (dailyOverviewState) {
                is UiState.Loading -> {
                  item {
                    Box(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      CircularProgressIndicator()
                    }
                  }
                }
                is UiState.Error -> {
                  item {
                    Text(
                      text = dailyOverviewState.message,
                      color = MaterialTheme.colorScheme.error,
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                  }
                }
                is UiState.Success -> {
                  if (scopedDailyItems.isEmpty() || !scopedDailyHasAnyMarks) {
                    item {
                      PremiumEmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        title = strings.reportNoRecordsForDate,
                        description = strings.attendanceNoMonthlyRecordsDesc,
                      )
                    }
                  } else {
                    item {
                      ReportDailyLedgerTable(items = scopedDailyItems)
                    }
                    dailyOverview?.lastMarkedAtMillis?.let { millis ->
                      item {
                        Text(
                          text =
                            "${strings.reportTimePrefix} ${formatTimestampTime(millis, strings.language)}",
                          style = MaterialTheme.typography.bodyMedium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    }
                  }
                }
              }
            }

            ReportPeriodMode.MONTHLY -> {
              item {
                val (curMonthYear, curMonthNum) = parseMonthKeyYearAndMonth(selectedMonthKey)
                val selectedMonthName = formatMonthNumberName(curMonthNum, strings.language)
                val selectedMonthYearText =
                  if (strings.language == AppLanguage.BENGALI) {
                    curMonthYear.toString().toBengaliDigits()
                  } else {
                    curMonthYear.toString()
                  }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  ReportDropdownField(
                    selectedLabel = selectedMonthName,
                    options = monthOptions,
                    onSelect = { monthNum -> onSelectMonth(curMonthYear, monthNum) },
                    modifier = Modifier.weight(0.62f).testTag("report_month_dropdown"),
                  )
                  ReportDropdownField(
                    selectedLabel = selectedMonthYearText,
                    options = yearOptions,
                    onSelect = { yearNum -> onSelectMonth(yearNum, curMonthNum) },
                    modifier = Modifier.weight(0.38f).testTag("report_year_dropdown"),
                  )
                }
              }

              when (monthlyOverviewState) {
                is UiState.Loading -> {
                  item {
                    Box(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      CircularProgressIndicator()
                    }
                  }
                }
                is UiState.Error -> {
                  item {
                    Text(
                      text = monthlyOverviewState.message,
                      color = MaterialTheme.colorScheme.error,
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                  }
                }
                is UiState.Success -> {
                  if (scopedMonthClassDays == 0) {
                    item {
                      PremiumEmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        title = strings.attendanceNoMonthlyRecordsTitle,
                        description = strings.attendanceNoMonthlyRecordsDesc,
                      )
                    }
                  } else {
                    val avgColor =
                      when {
                        scopedMonthAvgRate >= 80 -> statusPalette.success
                        scopedMonthAvgRate >= 50 -> statusPalette.warning
                        else -> statusPalette.danger
                      }
                    item {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                      ) {
                        ReportSummaryMetricCard(
                          label = strings.reportWorkingDaysLabel,
                          valueText =
                            formatNumber(scopedMonthClassDays.toLong(), strings.language),
                          valueColor = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.weight(1f),
                        )
                        ReportSummaryMetricCard(
                          label = strings.attendanceAvgRateLabel,
                          valueText =
                            "${formatNumber(scopedMonthAvgRate.toLong(), strings.language)}%",
                          valueColor = avgColor,
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }

                    item {
                      ReportSummaryLedgerTable(summaries = scopedMonthlySummaries)
                    }

                    if (scopedMonthDayLogs.isNotEmpty()) {
                      item {
                        Text(
                          text = strings.reportDayAndTimeSection,
                          style = MaterialTheme.typography.titleSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          modifier = Modifier.padding(top = 4.dp),
                        )
                      }
                      items(scopedMonthDayLogs, key = { it.first }) { (dateKey, timeMillis) ->
                        ReportBreakdownPillRow(
                          leftText = formatNumericSlashDate(dateKey, strings.language),
                          rightText =
                            timeMillis?.let { formatTimestampTime(it, strings.language) } ?: "—",
                          onClick = {
                            onSelectDate(dateKey)
                            periodMode = ReportPeriodMode.DAILY
                          },
                        )
                      }
                    }
                  }
                }
              }
            }

            ReportPeriodMode.YEARLY -> {
              item {
                val yearLabel =
                  if (strings.language == AppLanguage.BENGALI) {
                    "${selectedYear.toString().toBengaliDigits()} ${strings.reportYearSuffix}"
                  } else {
                    "$selectedYear"
                  }
                ReportDropdownField(
                  selectedLabel = yearLabel,
                  options = yearOptions,
                  onSelect = onSelectYear,
                  modifier = Modifier.fillMaxWidth().testTag("report_yearly_year_dropdown"),
                )
              }

              when (yearlyOverviewState) {
                is UiState.Loading -> {
                  item {
                    Box(
                      modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                      contentAlignment = Alignment.Center,
                    ) {
                      CircularProgressIndicator()
                    }
                  }
                }
                is UiState.Error -> {
                  item {
                    Text(
                      text = yearlyOverviewState.message,
                      color = MaterialTheme.colorScheme.error,
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth().padding(24.dp),
                    )
                  }
                }
                is UiState.Success -> {
                  if (scopedYearClassDays == 0) {
                    item {
                      PremiumEmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        title = strings.reportNoRecordsForYear,
                        description = strings.attendanceNoMonthlyRecordsDesc,
                      )
                    }
                  } else {
                    val avgColor =
                      when {
                        scopedYearAvgRate >= 80 -> statusPalette.success
                        scopedYearAvgRate >= 50 -> statusPalette.warning
                        else -> statusPalette.danger
                      }
                    item {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                      ) {
                        ReportSummaryMetricCard(
                          label = strings.reportWorkingDaysLabel,
                          valueText =
                            formatNumber(scopedYearClassDays.toLong(), strings.language),
                          valueColor = MaterialTheme.colorScheme.onSurface,
                          modifier = Modifier.weight(1f),
                        )
                        ReportSummaryMetricCard(
                          label = strings.attendanceAvgRateLabel,
                          valueText =
                            "${formatNumber(scopedYearAvgRate.toLong(), strings.language)}%",
                          valueColor = avgColor,
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }

                    item {
                      ReportSummaryLedgerTable(summaries = scopedYearlySummaries)
                    }

                    if (scopedYearMonthBreakdown.isNotEmpty()) {
                      item {
                        Text(
                          text = strings.reportMonthlyBreakdownSection,
                          style = MaterialTheme.typography.titleSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          modifier = Modifier.padding(top = 4.dp),
                        )
                      }
                      items(scopedYearMonthBreakdown, key = { it.first }) { (mKey, days, rate) ->
                        ReportBreakdownPillRow(
                          leftText = formatMonthKey(mKey, strings.language),
                          rightText =
                            "${formatNumber(days.toLong(), strings.language)} ${strings.attendanceDaysSuffix} • ${formatNumber(rate.toLong(), strings.language)}%",
                          onClick = {
                            onSelectMonthKey(mKey)
                            periodMode = ReportPeriodMode.MONTHLY
                          },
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
