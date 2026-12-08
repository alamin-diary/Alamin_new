package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.FeePayment
import com.example.data.model.PaymentMethod
import com.example.data.model.Student
import com.example.data.model.StudentFeeStatus
import com.example.data.model.StudentGender
import com.example.data.model.TeacherProfile
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.OfflineSyncBanner
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.shiftMonthKey
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AttendanceReportScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudentEditorDialog
import com.example.ui.screens.StudentProfileSheet
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.buildStudentMonthlyFeeLedgerSummary
import com.example.ui.theme.TutorKhataTheme
import com.example.ui.viewmodel.AttendanceFilterStatus
import com.example.ui.viewmodel.DailyAttendanceOverview
import com.example.ui.viewmodel.FeeFilterStatus
import com.example.ui.viewmodel.MonthlyAttendanceOverview
import com.example.ui.viewmodel.MonthlyFeeOverview
import com.example.ui.viewmodel.StudentDailyAttendanceItem
import com.example.ui.viewmodel.StudentMonthlyAttendanceSummary
import com.example.ui.viewmodel.StudentMonthlyFeeSummary
import com.example.ui.viewmodel.StudentProfileHistory
import com.example.ui.viewmodel.StudentSortMode
import com.example.ui.viewmodel.YearlyAttendanceOverview
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class UiCrashCheckTest {

  @get:Rule val composeTestRule = createComposeRule()

  private val sampleClass =
    TutorClass(id = "c1", userId = "u1", name = "৯ম শ্রেণি", defaultMonthlyFee = 1500L, sortOrder = 0)

  private val sampleStudent =
    Student(
      id = "s1",
      userId = "u1",
      roll = "",
      classId = "c1",
      className = "৯ম শ্রেণি",
      name = "রাকিব হাসান",
      gender = StudentGender.MALE.name,
      subject = "গণিত",
      parentName = "আব্দুল করিম",
      fatherName = "আব্দুল করিম",
      motherName = "রহিমা বেগম",
      phone = "01711223344",
      monthlyFee = 1500L,
      startDate = "2026-12-01",
      notes = "নিয়মিত",
      photoBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==",
      active = true,
    )

  private val sampleOverview =
    MonthlyFeeOverview(
      monthKey = "2026-12",
      totalExpected = 1500L,
      totalCollected = 0L,
      totalDue = 1500L,
      collectionRatePercent = 0,
      paidCount = 0,
      partialCount = 0,
      dueCount = 1,
      studentSummaries =
        listOf(
          StudentMonthlyFeeSummary(
            student = sampleStudent,
            expectedFee = 1500L,
            paidAmount = 0L,
            dueAmount = 1500L,
            status = StudentFeeStatus.DUE,
            payments = emptyList(),
          )
        ),
      payments = emptyList(),
    )

  private val sampleAttendanceOverview =
    DailyAttendanceOverview(
      dateKey = "2026-12-07",
      totalStudents = 1,
      presentCount = 1,
      absentCount = 0,
      unmarkedCount = 0,
      attendanceRatePercent = 100,
      items =
        listOf(
          StudentDailyAttendanceItem(
            student = sampleStudent,
            status = AttendanceStatus.PRESENT,
            record = null,
          )
        ),
    )

  @Test
  fun homeScreen_rendersAndExpandsPendingDuesWithoutCrash() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.DARK) {
          HomeScreen(
            teacherDisplayName = "আলামিন",
            profilePhotoPath = null,
            themeMode = AppThemeMode.DARK,
            language = AppLanguage.BENGALI,
            classesState = UiState.Success(listOf(sampleClass)),
            totalStudentsCount = 1,
            currentMonthFeeOverview = sampleOverview,
            todayPresentCount = 1,
            todayAbsentCount = 0,
            todayUnmarkedCount = 0,
            isFeeSaving = false,
            onThemeModeChange = {},
            onLanguageChange = {},
            onOpenProfile = {},
            onOpenSettings = {},
            onSearchStudents = {},
            onSignOut = {},
            onNavigateToStudents = {},
            onNavigateToFees = {},
            onNavigateToAttendance = {},
            onQuickRecordPayment = { _, _, _, _, _, _, _ -> },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule
      .onNode(hasScrollAction())
      .performScrollToNode(hasTestTag("home_pending_dues_toggle"))
    composeTestRule.onNodeWithTag("home_pending_dues_toggle").performClick()
    composeTestRule.waitForIdle()
    composeTestRule
      .onNode(hasScrollAction())
      .performScrollToNode(hasTestTag("home_pending_dues_drawer_content"))
    composeTestRule.onNodeWithTag("home_pending_dues_drawer_content").assertExists()
  }

  @Test
  fun studentsScreen_and_studentEditorDialog_renderAndInteractWithoutCrash() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.DARK) {
          StudentsScreen(
            allStudentsState = UiState.Success(listOf(sampleStudent)),
            filteredStudentsState = UiState.Success(listOf(sampleStudent)),
            classes = listOf(sampleClass),
            currentMonthFeeOverview = sampleOverview,
            searchQuery = "",
            selectedClassFilter = null,
            sortMode = StudentSortMode.ROLL,
            isSearchVisible = false,
            selectedStudentHistoryState = UiState.Success(StudentProfileHistory()),
            onSearchQueryChange = {},
            onCloseSearch = {},
            onClassFilterChange = {},
            onSortModeChange = {},
            onSelectStudentForProfile = {},
            onClearFilters = {},
            isSaving = false,
            onAddStudent = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            onUpdateStudent = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteStudent = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("add_student_fab").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_editor_fullscreen").assertExists()
    composeTestRule.onNodeWithTag("student_photo_picker").assertExists()
    composeTestRule.onNode(androidx.compose.ui.test.hasText("বিষয় লিখুন")).assertExists()
    composeTestRule.onNodeWithTag("student_name_input").performScrollTo().performTextInput("নাজমুল ইসলাম")
    composeTestRule.onNodeWithTag("student_gender_female").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("student_class_dropdown_trigger").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_more_info_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_father_input").performScrollTo().performTextInput("রফিকুল ইসলাম")
    composeTestRule.onNodeWithTag("student_mother_input").performScrollTo().performTextInput("সালমা খাতুন")
    composeTestRule.onNodeWithTag("save_student_button").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun studentEditorDialog_and_profileSheet_lightMode_renderWithoutCrash() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          StudentEditorDialog(
            initialStudent = sampleStudent,
            availableClasses = listOf(sampleClass),
            isSaving = false,
            onDismiss = {},
            onSave = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("student_photo_remove").assertExists()
    composeTestRule.onNodeWithTag("student_photo_remove").performClick()
    composeTestRule.onNodeWithTag("student_start_date_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun studentProfileSheet_rendersWithoutCrash() {
    val month = currentMonthKey()
    val nextMonth = shiftMonthKey(month, 1)
    val payments =
      listOf(
        FeePayment(
          id = "p1",
          userId = "u1",
          studentId = "s1",
          studentName = sampleStudent.name,
          className = sampleStudent.className,
          monthKey = nextMonth,
          amountPaid = 1000L,
          paymentDate = "${month}-08",
          paymentMethod = PaymentMethod.CASH.name,
        ),
        FeePayment(
          id = "p2",
          userId = "u1",
          studentId = "s1",
          studentName = sampleStudent.name,
          className = sampleStudent.className,
          monthKey = month,
          amountPaid = 750L,
          paymentDate = "${month}-08",
          paymentMethod = PaymentMethod.CASH.name,
        ),
        FeePayment(
          id = "p3",
          userId = "u1",
          studentId = "s1",
          studentName = sampleStudent.name,
          className = sampleStudent.className,
          monthKey = month,
          amountPaid = 750L,
          paymentDate = "${month}-05",
          paymentMethod = PaymentMethod.BKASH.name,
        ),
      )
    val history =
      StudentProfileHistory(
        payments = payments,
        attendanceRecords =
          listOf(
            AttendanceRecord(
              id = "${month}-07_s1",
              userId = "u1",
              studentId = "s1",
              studentName = sampleStudent.name,
              className = sampleStudent.className,
              dateKey = "${month}-07",
              status = AttendanceStatus.ABSENT.name,
              notes = "অসুস্থ",
            ),
            AttendanceRecord(
              id = "${month}-08_s1",
              userId = "u1",
              studentId = "s1",
              studentName = sampleStudent.name,
              className = sampleStudent.className,
              dateKey = "${month}-08",
              status = AttendanceStatus.PRESENT.name,
            ),
          ),
        presentCount = 1,
        absentCount = 1,
        attendanceRatePercent = 50,
        totalPaidAmount = 2500L,
      )
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.DARK) {
          StudentProfileSheet(
            student = sampleStudent,
            historyState = UiState.Success(history),
            onDismiss = {},
            onEdit = {},
            onDelete = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_hero_card").assertExists()
    composeTestRule.onNodeWithTag("profile_edit_button").assertExists()
    composeTestRule.onNodeWithTag("profile_delete_button").assertExists()
    composeTestRule.onNodeWithTag("profile_call_button").assertExists()
    composeTestRule.onNodeWithTag("profile_sms_button").assertExists()
    composeTestRule.onNodeWithTag("profile_attendance_calendar_card").assertExists()
    composeTestRule.onNodeWithTag("profile_calendar_prev_month").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_calendar_next_month").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_fee_ledger_card").performScrollTo().assertExists()
    composeTestRule.onNodeWithTag("profile_fee_total_paid").assertExists()
    composeTestRule.onNodeWithTag("profile_fee_total_due").assertExists()
    composeTestRule.onNodeWithTag("profile_fee_month_$month").performScrollTo().performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun buildStudentMonthlyFeeLedgerSummary_computesPartialDueAndGroupsInstallments() {
    val student = sampleStudent.copy(monthlyFee = 2000L, startDate = "2026-10-05")
    val payments =
      listOf(
        FeePayment(id = "p1", monthKey = "2027-02", amountPaid = 1000L, paymentDate = "2026-12-08"),
        FeePayment(id = "p2", monthKey = "2027-01", amountPaid = 2000L, paymentDate = "2026-12-08"),
        FeePayment(id = "p3", monthKey = "2026-12", amountPaid = 1000L, paymentDate = "2026-12-08"),
        FeePayment(id = "p4", monthKey = "2026-12", amountPaid = 1000L, paymentDate = "2026-12-06"),
        FeePayment(id = "p5", monthKey = "2026-10", amountPaid = 2000L, paymentDate = "2026-10-10"),
      )

    val ledger =
      buildStudentMonthlyFeeLedgerSummary(
        student = student,
        payments = payments,
        currentMonth = "2026-12",
      )

    assertEquals(7000L, ledger.totalPaid)
    // 2027-02 partial due (1000) + 2026-11 unpaid due (2000) = 3000
    assertEquals(3000L, ledger.totalDue)
    assertEquals(listOf("2027-02", "2027-01", "2026-12", "2026-11", "2026-10"), ledger.months.map { it.monthKey })

    val feb = ledger.months[0]
    assertEquals(StudentFeeStatus.PARTIAL, feb.status)
    assertEquals(1000L, feb.paidAmount)
    assertEquals(1000L, feb.dueAmount)

    val dec = ledger.months[2]
    assertEquals(StudentFeeStatus.PAID, dec.status)
    assertEquals(2000L, dec.paidAmount)
    assertEquals(0L, dec.dueAmount)
    assertEquals(2, dec.payments.size)

    val nov = ledger.months[3]
    assertEquals(StudentFeeStatus.DUE, nov.status)
    assertEquals(0L, nov.paidAmount)
    assertEquals(2000L, nov.dueAmount)
  }

  @Test
  fun feesScreen_rendersWithoutCrash() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.ENGLISH)) {
        TutorKhataTheme(themeMode = AppThemeMode.DARK) {
          FeesScreen(
            selectedMonthKey = "2026-12",
            overviewState = UiState.Success(sampleOverview),
            classes = listOf(sampleClass),
            statusFilter = FeeFilterStatus.ALL,
            classFilter = null,
            teacherName = "Alamin",
            instituteName = "Tutor Khata",
            isSaving = false,
            onPreviousMonth = {},
            onNextMonth = {},
            onStatusFilterChange = {},
            onClassFilterChange = {},
            onRecordPayment = { _, _, _, _, _, _, _ -> },
            onDeletePayment = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
  }

  @Test
  fun attendanceScreen_rendersWithoutCrash() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          AttendanceScreen(
            selectedDateKey = "2026-12-07",
            overviewState = UiState.Success(sampleAttendanceOverview),
            recordedDatesInWeek = setOf("2026-12-07"),
            classes = listOf(sampleClass),
            classFilter = null,
            statusFilter = AttendanceFilterStatus.ALL,
            searchQuery = "",
            isSearchVisible = true,
            isSaving = false,
            onPreviousDay = {},
            onNextDay = {},
            onSelectDate = {},
            onJumpToToday = {},
            onClassFilterChange = {},
            onStatusFilterChange = {},
            onSearchQueryChange = {},
            onCloseSearch = {},
            onToggleAttendance = { _, _ -> },
            onSaveNote = { _, _, _, onDone -> onDone() },
            onMarkAllVisible = { _, _ -> },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_search_input").assertExists()
    composeTestRule.onNodeWithTag("mark_present_${sampleStudent.id}").assertExists()
    composeTestRule.onNodeWithTag("mark_absent_${sampleStudent.id}").assertExists()
    composeTestRule.onNodeWithTag("attendance_note_trigger_${sampleStudent.id}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_note_input").assertExists()
    composeTestRule.onNodeWithTag("attendance_note_save_button").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun preferencesRepo_respectsUserManagedPhotoFlag_onGoogleImport() {
    val context =
      androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val repo = com.example.data.preferences.AppPreferencesRepository(context)
    kotlinx.coroutines.runBlocking {
      val uid = "uid_google_test"
      org.junit.Assert.assertFalse(repo.isProfilePhotoUserManagedSync(uid))
      repo.removeProfilePhoto(uid)
      org.junit.Assert.assertTrue(repo.isProfilePhotoUserManagedSync(uid))
      val imported =
        repo.importGoogleProfilePhotoIfNeeded(uid, "https://lh3.googleusercontent.com/a/test=s96-c")
      org.junit.Assert.assertFalse(imported)
    }
  }

  private fun emptyFeeOverview() =
    MonthlyFeeOverview(
      monthKey = "2026-12",
      totalExpected = 0L,
      totalCollected = 0L,
      totalDue = 0L,
      collectionRatePercent = 0,
      paidCount = 0,
      partialCount = 0,
      dueCount = 0,
      studentSummaries = emptyList(),
      payments = emptyList(),
    )

  private fun emptyAttendanceOverview() =
    DailyAttendanceOverview(
      dateKey = "2026-12-07",
      totalStudents = 0,
      presentCount = 0,
      absentCount = 0,
      unmarkedCount = 0,
      attendanceRatePercent = 0,
      items = emptyList(),
    )

  @Test
  fun studentsScreen_zeroStudents_showsCardButtonAndHidesFab() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          StudentsScreen(
            allStudentsState = UiState.Success(emptyList()),
            filteredStudentsState = UiState.Success(emptyList()),
            classes = emptyList(),
            currentMonthFeeOverview = emptyFeeOverview(),
            searchQuery = "",
            selectedClassFilter = null,
            sortMode = StudentSortMode.ROLL,
            isSearchVisible = false,
            selectedStudentHistoryState = UiState.Success(StudentProfileHistory()),
            onSearchQueryChange = {},
            onCloseSearch = {},
            onClassFilterChange = {},
            onSortModeChange = {},
            onSelectStudentForProfile = {},
            onClearFilters = {},
            isSaving = false,
            onAddStudent = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            onUpdateStudent = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteStudent = {},
            onOpenStudentEditor = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("empty_add_student_button").assertExists()
    composeTestRule.onNodeWithTag("add_student_fab").assertDoesNotExist()
  }

  @Test
  fun homeFeesAttendance_zeroStudents_showAddStudentCtaOnlyWhenEmpty() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          HomeScreen(
            teacherDisplayName = "আলামিন",
            profilePhotoPath = null,
            themeMode = AppThemeMode.LIGHT,
            language = AppLanguage.BENGALI,
            classesState = UiState.Success(emptyList()),
            totalStudentsCount = 0,
            currentMonthFeeOverview = emptyFeeOverview(),
            todayPresentCount = 0,
            todayAbsentCount = 0,
            todayUnmarkedCount = 0,
            isFeeSaving = false,
            onThemeModeChange = {},
            onLanguageChange = {},
            onOpenProfile = {},
            onOpenSettings = {},
            onSearchStudents = {},
            onSignOut = {},
            onNavigateToStudents = {},
            onNavigateToFees = {},
            onNavigateToAttendance = {},
            onQuickRecordPayment = { _, _, _, _, _, _, _ -> },
            isStudentsLoaded = true,
            onAddStudentClick = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_empty_add_student_button").assertExists()
  }

  @Test
  fun feesAndAttendance_zeroStudents_showEmptyAddStudentButton() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          FeesScreen(
            selectedMonthKey = "2026-12",
            overviewState = UiState.Success(emptyFeeOverview()),
            classes = emptyList(),
            statusFilter = FeeFilterStatus.ALL,
            classFilter = null,
            teacherName = "আলামিন",
            instituteName = null,
            isSaving = false,
            onPreviousMonth = {},
            onNextMonth = {},
            onStatusFilterChange = {},
            onClassFilterChange = {},
            onRecordPayment = { _, _, _, _, _, _, _ -> },
            onDeletePayment = {},
            hasAnyStudents = false,
            onAddStudentClick = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fees_empty_add_student_button").assertExists()
  }

  @Test
  fun attendance_zeroStudents_showsEmptyAddStudentButton() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          AttendanceScreen(
            selectedDateKey = "2026-12-07",
            overviewState = UiState.Success(emptyAttendanceOverview()),
            recordedDatesInWeek = emptySet(),
            classes = emptyList(),
            classFilter = null,
            statusFilter = AttendanceFilterStatus.ALL,
            isSaving = false,
            onPreviousDay = {},
            onNextDay = {},
            onSelectDate = {},
            onJumpToToday = {},
            onClassFilterChange = {},
            onStatusFilterChange = {},
            onToggleAttendance = { _, _ -> },
            onMarkAllVisible = { _, _ -> },
            hasAnyStudents = false,
            onAddStudentClick = {},
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_empty_add_student_button").assertExists()
  }

  @Test
  fun attendance_reportModeChip_triggersReportAndReportScreenSwitchesPeriods() {
    val monthlyOverview =
      MonthlyAttendanceOverview(
        monthKey = "2026-11",
        totalClassDays = 2,
        totalPresent = 1,
        totalAbsent = 1,
        averageRatePercent = 50,
        studentSummaries =
          listOf(
            StudentMonthlyAttendanceSummary(
              student = sampleStudent,
              presentCount = 1,
              absentCount = 1,
              attendanceRatePercent = 50,
              records =
                listOf(
                  AttendanceRecord(
                    id = "2026-11-22_s1",
                    userId = "u1",
                    studentId = "s1",
                    studentName = sampleStudent.name,
                    className = sampleStudent.className,
                    dateKey = "2026-11-22",
                    status = AttendanceStatus.PRESENT.name,
                  ),
                  AttendanceRecord(
                    id = "2026-11-24_s1",
                    userId = "u1",
                    studentId = "s1",
                    studentName = sampleStudent.name,
                    className = sampleStudent.className,
                    dateKey = "2026-11-24",
                    status = AttendanceStatus.ABSENT.name,
                    notes = "অসুস্থ",
                  ),
                ),
            )
          ),
      )

    val yearlyOverview =
      YearlyAttendanceOverview(
        year = 2026,
        totalClassDays = 2,
        totalPresent = 1,
        totalAbsent = 1,
        averageRatePercent = 50,
        studentSummaries = monthlyOverview.studentSummaries,
      )
    var openedReport = false
    val showReport = androidx.compose.runtime.mutableStateOf(false)
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          if (!showReport.value) {
            AttendanceScreen(
              selectedDateKey = "2026-12-07",
              overviewState = UiState.Success(sampleAttendanceOverview),
              recordedDatesInWeek = setOf("2026-12-07"),
              classes = listOf(sampleClass),
              classFilter = null,
              statusFilter = AttendanceFilterStatus.ALL,
              isSaving = false,
              onPreviousDay = {},
              onNextDay = {},
              onSelectDate = {},
              onJumpToToday = {},
              onClassFilterChange = {},
              onStatusFilterChange = {},
              onToggleAttendance = { _, _ -> },
              onMarkAllVisible = { _, _ -> },
              onOpenReport = {
                openedReport = true
                showReport.value = true
              },
            )
          } else {
            AttendanceReportScreen(
              selectedDateKey = "2026-12-07",
              dailyOverviewState = UiState.Success(sampleAttendanceOverview),
              selectedMonthKey = "2026-11",
              monthlyOverviewState = UiState.Success(monthlyOverview),
              selectedYear = 2026,
              yearlyOverviewState = UiState.Success(yearlyOverview),
              classes = listOf(sampleClass),
              classFilter = null,
              teacherName = "আলামিন",
              instituteName = null,
              onBack = {},
              onSelectDate = {},
              onSelectMonth = { _, _ -> },
              onSelectMonthKey = {},
              onSelectYear = {},
              onClassFilterChange = {},
            )
          }
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_mode_report").performClick()
    composeTestRule.waitForIdle()
    assertTrue(openedReport)
    composeTestRule.onNodeWithTag("report_download_pdf_button").assertExists()
    composeTestRule.onNodeWithTag("report_tab_daily").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("report_date_dropdown").assertExists()
    composeTestRule.onNodeWithTag("report_tab_yearly").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("report_yearly_year_dropdown").assertExists()
    composeTestRule.onNodeWithTag("report_download_pdf_button").assertExists()
  }

  @Test
  fun attendance_filteredToggle_pinsRowAndShowsClearBanner() {
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          val statusState =
            androidx.compose.runtime.remember {
              androidx.compose.runtime.mutableStateOf<AttendanceStatus?>(AttendanceStatus.PRESENT)
            }
          val filterState =
            androidx.compose.runtime.remember {
              androidx.compose.runtime.mutableStateOf(AttendanceFilterStatus.PRESENT)
            }
          val status = statusState.value
          val liveOverview =
            DailyAttendanceOverview(
              dateKey = "2026-12-07",
              totalStudents = 1,
              presentCount = if (status == AttendanceStatus.PRESENT) 1 else 0,
              absentCount = if (status == AttendanceStatus.ABSENT) 1 else 0,
              unmarkedCount = if (status == null) 1 else 0,
              attendanceRatePercent = if (status == AttendanceStatus.PRESENT) 100 else 0,
              items =
                listOf(
                  StudentDailyAttendanceItem(
                    student = sampleStudent,
                    status = status,
                    record = null,
                  )
                ),
            )
          AttendanceScreen(
            selectedDateKey = "2026-12-07",
            overviewState = UiState.Success(liveOverview),
            recordedDatesInWeek = setOf("2026-12-07"),
            classes = listOf(sampleClass),
            classFilter = null,
            statusFilter = filterState.value,
            isSaving = false,
            onPreviousDay = {},
            onNextDay = {},
            onSelectDate = {},
            onJumpToToday = {},
            onClassFilterChange = {},
            onStatusFilterChange = { filterState.value = it },
            onToggleAttendance = { _, target ->
              statusState.value = if (statusState.value == target) null else target
            },
            onMarkAllVisible = { _, _ -> },
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_clear_filter_banner").assertExists()
    composeTestRule.onNodeWithTag("mark_absent_${sampleStudent.id}").performClick()
    composeTestRule.waitForIdle()
    // Row remains pinned and visible even though filter is PRESENT and status changed to ABSENT
    composeTestRule.onNodeWithTag("attendance_student_card_${sampleStudent.id}").assertExists()
    composeTestRule.onNodeWithTag("attendance_clear_filter_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_clear_filter_banner").assertDoesNotExist()
  }

  @Test
  fun attendance_dailyPastDateAndReportNoRecords_hideZeroStatsAndPdfButton() {
    val noRecordsMonthly =
      MonthlyAttendanceOverview(
        monthKey = "2027-01",
        totalClassDays = 0,
        totalPresent = 0,
        totalAbsent = 0,
        averageRatePercent = 0,
        studentSummaries =
          listOf(
            StudentMonthlyAttendanceSummary(
              student = sampleStudent,
              presentCount = 0,
              absentCount = 0,
              attendanceRatePercent = 0,
              records = emptyList(),
            )
          ),
      )
    val noRecordsYearly =
      YearlyAttendanceOverview(
        year = 2027,
        totalClassDays = 0,
        totalPresent = 0,
        totalAbsent = 0,
        averageRatePercent = 0,
        studentSummaries = noRecordsMonthly.studentSummaries,
      )

    val showReport = androidx.compose.runtime.mutableStateOf(false)
    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          if (!showReport.value) {
            AttendanceScreen(
              selectedDateKey = "2026-11-01",
              overviewState = UiState.Success(emptyAttendanceOverview()),
              recordedDatesInWeek = emptySet(),
              classes = listOf(sampleClass),
              classFilter = null,
              statusFilter = AttendanceFilterStatus.ALL,
              isSaving = false,
              onPreviousDay = {},
              onNextDay = {},
              onSelectDate = {},
              onJumpToToday = {},
              onClassFilterChange = {},
              onStatusFilterChange = {},
              onToggleAttendance = { _, _ -> },
              onMarkAllVisible = { _, _ -> },
              hasAnyStudents = true,
              onAddStudentClick = {},
            )
          } else {
            AttendanceReportScreen(
              selectedDateKey = "2026-11-01",
              dailyOverviewState = UiState.Success(emptyAttendanceOverview()),
              selectedMonthKey = "2027-01",
              monthlyOverviewState = UiState.Success(noRecordsMonthly),
              selectedYear = 2027,
              yearlyOverviewState = UiState.Success(noRecordsYearly),
              classes = listOf(sampleClass),
              classFilter = null,
              teacherName = "আলামিন",
              instituteName = null,
              onBack = {},
              onSelectDate = {},
              onSelectMonth = { _, _ -> },
              onSelectMonthKey = {},
              onSelectYear = {},
              onClassFilterChange = {},
            )
          }
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("attendance_filter_present").assertDoesNotExist()
    composeTestRule.onNodeWithTag("attendance_empty_back_to_today_button").assertExists()

    showReport.value = true
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("report_download_pdf_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("report_tab_yearly").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("report_download_pdf_button").assertDoesNotExist()
  }

  @Test
  fun profileScreen_viewAndEditModes_saveQualification() {
    var savedQualification = ""
    var savedName = ""
    val profile =
      TeacherProfile(
        id = "u1",
        teacherName = "মোহাম্মদ আলামিন",
        qualification = "গণিত অনার্স",
        instituteName = "আলোর পথ কোচিং",
        phone = "01711111111",
        subjectSpecialty = "গণিত, পদার্থবিজ্ঞান",
      )

    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.DARK) {
          ProfileScreen(
            profileState = UiState.Success(profile),
            classesState = UiState.Success(listOf(sampleClass)),
            totalStudentsCount = 12,
            currentMonthCollected = 18000L,
            isSaving = false,
            userEmail = "teacher@example.com",
            fallbackDisplayName = "মোহাম্মদ আলামিন",
            profilePhotoPath = null,
            onSelectProfilePhoto = {},
            onRemoveProfilePhoto = {},
            onSaveProfile = { name, qualification, _, _, _, onDone ->
              savedName = name
              savedQualification = qualification
              onDone()
            },
            onAddClass = { _, _ -> },
            onUpdateClass = { _, _, _, _ -> },
            onDeleteClass = {},
            onAddPresetClasses = {},
            onSignOut = {},
            onBack = {},
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("teacher_profile_hero_card").assertExists()
    composeTestRule.onNodeWithTag("edit_profile_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("teacher_qualification_input").assertExists()
    composeTestRule
      .onNodeWithTag("teacher_qualification_input")
      .performTextReplacement("এম.এসসি (গণিত)")
    composeTestRule.onNodeWithTag("save_profile_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals("মোহাম্মদ আলামিন", savedName)
    assertEquals("এম.এসসি (গণিত)", savedQualification)
    composeTestRule.onNodeWithTag("teacher_profile_hero_card").assertExists()
  }

  @Test
  fun offlineSyncBanner_and_nonBlockingDismissWhileSaving_workCorrectly() {
    val isOnlineState = androidx.compose.runtime.mutableStateOf(true)
    val hasPendingState = androidx.compose.runtime.mutableStateOf(false)
    var dismissedWhileSaving = false

    composeTestRule.setContent {
      CompositionLocalProvider(LocalStrings provides stringsFor(AppLanguage.BENGALI)) {
        TutorKhataTheme(themeMode = AppThemeMode.LIGHT) {
          androidx.compose.foundation.layout.Column {
            OfflineSyncBanner(
              isOnline = isOnlineState.value,
              hasPendingWrites = hasPendingState.value,
            )
            StudentEditorDialog(
              initialStudent = null,
              availableClasses = listOf(sampleClass),
              isSaving = true,
              onDismiss = { dismissedWhileSaving = true },
              onSave = { _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_sync_banner").assertDoesNotExist()

    isOnlineState.value = false
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_sync_banner").assertExists()

    isOnlineState.value = true
    hasPendingState.value = true
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_sync_banner").assertExists()

    hasPendingState.value = false
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("offline_sync_banner").assertDoesNotExist()

    // Even when isSaving = true, Close button must still dismiss without trapping user
    composeTestRule.onNodeWithTag("close_student_sheet").performClick()
    composeTestRule.waitForIdle()
    assertTrue(dismissedWhileSaving)
  }
}
