package com.example.ui.i18n

import androidx.compose.runtime.compositionLocalOf
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

enum class AppLanguage {
  BENGALI,
  ENGLISH,
}

enum class AppThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

interface AppStrings {
  val language: AppLanguage
  val appName: String
  val appTagline: String
  // Navigation
  val navHome: String
  val navStudents: String
  val navFees: String
  val navAttendance: String
  val menuMoreOptions: String
  val menuSettings: String
  val menuSignOut: String
  val backContentDesc: String
  // Auth
  val authHeadline: String
  val authSubtitle: String
  val authFeatureStudents: String
  val authFeatureFees: String
  val authFeatureAttendance: String
  val authSignInButton: String
  val authSigningIn: String
  val authPrivacyNote: String
  // Home Preview (Step 1)
  val greetingMorning: String
  val greetingAfternoon: String
  val greetingEvening: String
  val greetingNight: String
  val defaultTutorTitle: String
  val feeCollectionRateTitle: String
  val totalStudentsLabel: String
  val collectedAmountLabel: String
  val dueAmountLabel: String
  val todayAttendanceTitle: String
  val presentLabel: String
  val absentLabel: String
  val configuredClassesTitle: String
  val setupQuickActionTitle: String
  val setupQuickActionSubtitle: String
  val openSettingsCta: String
  val noClassesAddedYet: String
  val addClassShortcut: String
  val currencyPrefix: String
  val perMonthSuffix: String
  // Placeholder screens for upcoming steps
  val studentsUpcomingTitle: String
  val studentsUpcomingDesc: String
  val feesUpcomingTitle: String
  val feesUpcomingDesc: String
  val attendanceUpcomingTitle: String
  val attendanceUpcomingDesc: String
  val stepReadyBadge: String
  // Settings & Profile
  val settingsTitle: String
  val profileTitle: String
  val teacherIdentitySection: String
  val teacherNameLabel: String
  val teacherQualificationLabel: String
  val teacherQualificationPlaceholder: String
  val instituteNameLabel: String
  val teacherInstitutePlaceholder: String
  val phoneLabel: String
  val subjectSpecialtyLabel: String
  val teacherSubjectsPlaceholder: String
  val saveProfileButton: String
  val saveShortLabel: String
  val editProfileButton: String
  val profileEditTitle: String
  val doneEditingButton: String
  val changePhotoOption: String
  val removePhotoOption: String
  val tapPhotoToChangeHint: String
  val photoUpdatedMessage: String
  val photoRemovedMessage: String
  val photoPickErrorMessage: String
  val profileStatsStudents: String
  val profileStatsClasses: String
  val profileStatsCollected: String
  val profileDetailsTitle: String
  val notAddedYet: String
  val addQualificationPrompt: String
  val addInstitutePrompt: String
  val addPhonePrompt: String
  val addSubjectsPrompt: String
  val addClassShortButton: String
  val aboutAppSection: String
  val appVersionLabel: String
  val openProfileButton: String
  val savingText: String
  val profileSavedMessage: String
  val teacherNameRequiredError: String
  val classSetupSection: String
  val classSetupSubtitle: String
  val addClassButton: String
  val addPresetClassesButton: String
  val editClassTitle: String
  val newClassTitle: String
  val classNameLabel: String
  val classNamePlaceholder: String
  val defaultFeeLabel: String
  val classNameRequiredError: String
  val invalidFeeError: String
  val deleteClassTitle: String
  val deleteClassConfirmMessage: String
  val saveButton: String
  val cancelButton: String
  val deleteButton: String
  val editContentDesc: String
  val editShortLabel: String
  val deleteContentDesc: String
  val classAddedMessage: String
  val classUpdatedMessage: String
  val classDeletedMessage: String
  val presetClassesAddedMessage: String
  val appearanceSection: String
  val themeLabel: String
  val themeSystem: String
  val themeLight: String
  val themeDark: String
  val languageLabel: String
  val languageBengali: String
  val languageEnglish: String
  val accountSection: String
  val signedInAs: String
  val signOutButton: String
  val retryButton: String
  val loadingMessage: String
  // Student Management (Step 2)
  val studentSearchPlaceholder: String
  val clearSearchContentDesc: String
  val allClassesFilter: String
  val addStudentFab: String
  val totalShownPrefix: String
  val studentsCountSuffix: String
  val noStudentsTitle: String
  val noStudentsDesc: String
  val addFirstStudentButton: String
  val noSearchResultsTitle: String
  val noSearchResultsDesc: String
  val clearFiltersButton: String
  val newStudentTitle: String
  val editStudentTitle: String
  val studentRollLabel: String
  val studentRollPlaceholder: String
  val studentClassLabel: String
  val studentNameLabel: String
  val studentSubjectLabel: String
  val studentSubjectPlaceholder: String
  val studentParentLabel: String
  val studentPhoneLabel: String
  val studentMonthlyFeeLabel: String
  val studentStartDateLabel: String
  val studentNotesLabel: String
  val studentRollRequiredError: String
  val studentClassRequiredError: String
  val studentNameRequiredError: String
  val studentAddedMessage: String
  val studentUpdatedMessage: String
  val studentDeletedMessage: String
  val deleteStudentTitle: String
  val deleteStudentConfirmMessage: String
  val rollBadgePrefix: String
  val startDatePrefix: String
  val guardianPrefix: String
  val callGuardianButton: String
  val studentDetailsTitle: String
  val okButton: String
  // Fee Management (Step 3)
  val feesSummaryModeTab: String
  val feesHistoryModeTab: String
  val feeExpectedLabel: String
  val feeStatusAll: String
  val feeStatusDue: String
  val feeStatusPartial: String
  val feeStatusPaid: String
  val collectFeeButton: String
  val addMoreFeeButton: String
  val paidAmountLabel: String
  val monthlyFeeShortLabel: String
  val collectFeeDialogTitle: String
  val feeAmountLabel: String
  val paymentDateLabel: String
  val paymentMethodLabel: String
  val paymentNotesLabel: String
  val paymentNotesPlaceholder: String
  val methodCash: String
  val methodBkash: String
  val methodNagad: String
  val methodBank: String
  val methodOther: String
  val invalidPaymentAmountError: String
  val paymentRecordedMessage: String
  val paymentDeletedMessage: String
  val deletePaymentTitle: String
  val deletePaymentConfirmMessage: String
  val noFeeStudentsTitle: String
  val noFeeStudentsDesc: String
  val noFilteredFeesTitle: String
  val noFilteredFeesDesc: String
  val noPaymentsThisMonthTitle: String
  val noPaymentsThisMonthDesc: String
  val previousMonthContentDesc: String
  val nextMonthContentDesc: String
  val receiptsCountLabel: String
  val useFullDueChip: String
  val studentPaymentHistoryTitle: String
  // Daily Attendance (Step 4)
  val attendancePreviousDayDesc: String
  val attendanceNextDayDesc: String
  val attendancePickDateDesc: String
  val attendanceTodayButton: String
  val attendanceUnmarkedLabel: String
  val attendanceRateLabel: String
  val attendanceFilterAll: String
  val attendanceFilterPresent: String
  val attendanceFilterAbsent: String
  val attendanceFilterUnmarked: String
  val markAllPresentButton: String
  val markAllAbsentButton: String
  val attendanceMarkedAllPresentMsg: String
  val attendanceMarkedAllAbsentMsg: String
  val noAttendanceStudentsTitle: String
  val noAttendanceStudentsDesc: String
  val noFilteredAttendanceTitle: String
  val noFilteredAttendanceDesc: String
  // Home Dashboard Polish (Step 5)
  val homeViewDetailsCta: String
  val homeTakeAttendanceCta: String
  val homeQuickActionsTitle: String
  val homeQuickStudents: String
  val homeQuickFees: String
  val homeQuickAttendance: String
  val homeManageClassesCta: String
  // Premium Redesign Additions
  val homePendingDuesTitle: String
  val homePendingDuesSubtitle: String
  val homeAllFeesSettledTitle: String
  val homeAllFeesSettledDesc: String
  val homeClassesCountLabel: String
  val homeRevealCollectionCta: String
  val homeSearchStudentsDesc: String
  val homeCurrentMonthFeesTitle: String
  val studentSortRoll: String
  val studentSortName: String
  val studentAttendanceStatsTitle: String
  val studentMonthlyCalendarTitle: String
  val studentNoMonthAttendanceYet: String
  val studentCalendarNoteLegend: String
  val studentFeeHistoryTitle: String
  val studentTotalPaidLabel: String
  val studentTotalDueLabel: String
  val studentAllDuesCleared: String
  val studentRemainingDuePrefix: String
  val studentInstallmentsCountSuffix: String
  val studentShowMoreMonthsLabel: String
  val studentShowLessMonthsLabel: String
  val studentNoPaymentsYet: String
  val studentNoAttendanceYet: String
  val sendSmsButton: String
  val shareReceiptButton: String
  val digitalReceiptTitle: String
  val receiptPaidStamp: String
  val receiptNumberLabel: String
  val quickHalfDueChip: String
  val attendanceAllDoneBadge: String
  val attendanceWeekStripPrevDesc: String
  val attendanceWeekStripNextDesc: String
  val topSubtitleStudents: String
  val topSubtitleFees: String
  val topSubtitleAttendance: String
  val topSubtitleSettings: String
  val homeDashboardTitle: String
  val homeThisMonthCollectedLabel: String
  val homeTodayPresentRatioLabel: String
  val homeTotalPayableLabel: String
  val homePendingDuesTotalPrefix: String
  val homeExpandListLabel: String
  val homeCollapseListLabel: String
  val studentSheetAddSubtitle: String
  val studentSheetEditSubtitle: String
  val studentGenderLabel: String
  val studentGenderMale: String
  val studentGenderFemale: String
  val studentNamePlaceholder: String
  val studentRollOptionalLabel: String
  val studentClassHint: String
  val studentSubjectHtmlPlaceholder: String
  val studentPhonePlaceholder: String
  val studentFeeAmountLabel: String
  val studentFeePlaceholder: String
  val studentStartDateSimpleLabel: String
  val studentMoreInfoTitle: String
  val studentMoreInfoHint: String
  val studentFatherNameLabel: String
  val studentFatherNamePlaceholder: String
  val studentMotherNameLabel: String
  val studentMotherNamePlaceholder: String
  val studentNotesPlaceholder: String
  val studentPhotoOptionalHint: String
  val studentPhotoAddLabel: String
  val studentPhotoChangeLabel: String
  val studentPhotoRemoveLabel: String
  // Attendance Redesign Additions
  val attendanceSearchPlaceholder: String
  val attendanceSearchToggleDesc: String
  val attendanceRemainingPresentButton: String
  val attendanceNoteDialogTitle: String
  val attendanceNotePlaceholder: String
  val attendanceNoteSavedMsg: String
  val attendanceNoteChipSick: String
  val attendanceNoteChipLeave: String
  val attendanceNoteChipLate: String
  val attendanceNoteChipFamily: String
  val attendanceDateLabel: String
  val attendanceConfirmAllAbsentTitle: String
  val attendanceConfirmAllAbsentMsg: String
  val attendanceConfirmButton: String
  val attendanceClearFilterLabel: String
  val attendanceDailyModeTab: String
  val attendanceMonthlyModeTab: String
  val attendanceTodayLedgerPill: String
  val attendanceSelectedDayPill: String
  val attendanceTotalClassesPrefix: String
  val attendanceDaysSuffix: String
  val attendanceAvgRateLabel: String
  val attendanceNoMonthlyRecordsTitle: String
  val attendanceNoMonthlyRecordsDesc: String
  val attendanceNoStudentMonthlyHistory: String
  val attendanceBackToTodayButton: String
  val attendanceActiveFilterPrefix: String
  val attendanceStudentsUnit: String
  val attendanceTimesSuffix: String
  val attendanceNoActiveStudentsTitle: String
  val attendanceNoActiveStudentsDesc: String
  val attendanceGoToDailyButton: String
  // Attendance Reports Screen
  val attendanceReportModeTab: String
  val reportTitle: String
  val reportClassPrefix: String
  val reportDailySubtitle: String
  val reportMonthlySubtitle: String
  val reportYearlySubtitle: String
  val reportTabDaily: String
  val reportTabMonthly: String
  val reportTabYearly: String
  val reportWorkingDaysLabel: String
  val reportColumnRoll: String
  val reportColumnName: String
  val reportColumnStatus: String
  val reportColumnRate: String
  val reportDayAndTimeSection: String
  val reportMonthlyBreakdownSection: String
  val reportTimePrefix: String
  val reportViewAndDownloadButton: String
  val reportSharePdfDesc: String
  val reportNoRecordsForDate: String
  val reportNoRecordsForYear: String
  val reportPdfGeneratingMsg: String
  val reportPdfErrorMsg: String
  val reportYearSuffix: String
  // Offline-first & Sync Status
  val offlineBannerStatus: String
  val offlinePendingBannerStatus: String
  val syncingBannerStatus: String
  val savedOfflineSyncPendingMessage: String
  val deletedOfflineSyncPendingMessage: String
}

object BnStrings : AppStrings {
  override val language = AppLanguage.BENGALI
  override val appName = "টিউটর খাতা"
  override val appTagline = "প্রাইভেট টিউটরের স্মার্ট সহকারী"
  override val navHome = "হোম"
  override val navStudents = "শিক্ষার্থী"
  override val navFees = "বেতন"
  override val navAttendance = "হাজিরা"
  override val menuMoreOptions = "আরও অপশন"
  override val menuSettings = "সেটিংস"
  override val menuSignOut = "সাইন আউট"
  override val backContentDesc = "ফিরে যান"
  override val authHeadline = "আপনার টিউশনের সব হিসাব এখন এক খাতায়"
  override val authSubtitle =
    "শিক্ষার্থীদের তথ্য, মাসিক বেতন-বকেয়া এবং প্রতিদিনের হাজিরা গুছিয়ে রাখুন সহজে ও নিরাপদে।"
  override val authFeatureStudents = "শিক্ষার্থী তালিকা"
  override val authFeatureFees = "বেতন ও বকেয়া"
  override val authFeatureAttendance = "দৈনিক হাজিরা"
  override val authSignInButton = "Google দিয়ে প্রবেশ করুন"
  override val authSigningIn = "প্রবেশ করা হচ্ছে..."
  override val authPrivacyNote = "আপনার সব তথ্য আপনার নিজস্ব Google অ্যাকাউন্টে সুরক্ষিত থাকবে।"
  override val greetingMorning = "শুভ সকাল"
  override val greetingAfternoon = "শুভ অপরাহ্ণ"
  override val greetingEvening = "শুভ সন্ধ্যা"
  override val greetingNight = "শুভ রাত্রি"
  override val defaultTutorTitle = "প্রিয় শিক্ষক"
  override val feeCollectionRateTitle = "এ মাসের বেতন আদায়ের হার"
  override val totalStudentsLabel = "মোট শিক্ষার্থী"
  override val collectedAmountLabel = "আদায়"
  override val dueAmountLabel = "বকেয়া"
  override val todayAttendanceTitle = "আজকের হাজিরার সারাংশ"
  override val presentLabel = "উপস্থিত"
  override val absentLabel = "অনুপস্থিত"
  override val configuredClassesTitle = "আপনার নির্ধারিত শ্রেণিসমূহ"
  override val setupQuickActionTitle = "শুরু করার প্রস্তুতি"
  override val setupQuickActionSubtitle =
    "প্রথমে সেটিংস থেকে আপনার পরিচয় ও পড়ানোর শ্রেণিসমূহ যুক্ত করে নিন।"
  override val openSettingsCta = "সেটিংস খুলুন"
  override val noClassesAddedYet = "এখনো কোনো শ্রেণি যুক্ত করা হয়নি।"
  override val addClassShortcut = "শ্রেণি সেটআপ করুন"
  override val currencyPrefix = "৳"
  override val perMonthSuffix = "/মাস"
  override val studentsUpcomingTitle = "শিক্ষার্থী ব্যবস্থাপনা"
  override val studentsUpcomingDesc =
    "পরবর্তী ধাপে (ধাপ ২) এখান থেকে শিক্ষার্থী যোগ, এডিট, ডিলিট এবং নাম বা শ্রেণি অনুযায়ী খোঁজার সুবিধা যুক্ত হবে।"
  override val feesUpcomingTitle = "বেতন ও বকেয়ার হিসাব"
  override val feesUpcomingDesc =
    "ধাপ ৩-এ প্রতি মাসের বেতন গ্রহণ, পেমেন্ট স্ট্যাটাস ও বকেয়ার বিস্তারিত হিসাব যুক্ত হবে।"
  override val attendanceUpcomingTitle = "দৈনিক হাজিরা খাতা"
  override val attendanceUpcomingDesc =
    "ধাপ ৪-এ প্রতিদিনের উপস্থিত বা অনুপস্থিত চিহ্ন দেওয়ার সুবিধা যুক্ত হবে।"
  override val stepReadyBadge = "কাঠামো প্রস্তুত"
  override val settingsTitle = "সেটিংস"
  override val profileTitle = "শিক্ষকের প্রোফাইল"
  override val teacherIdentitySection = "শিক্ষকের পরিচয়"
  override val teacherNameLabel = "শিক্ষকের নাম *"
  override val teacherQualificationLabel = "শিক্ষাগত যোগ্যতা"
  override val teacherQualificationPlaceholder = "যেমন: গণিত অনার্স, বি.এসসি বা এম.এ"
  override val instituteNameLabel = "প্রতিষ্ঠান / ব্যাচের নাম"
  override val teacherInstitutePlaceholder = "যেমন: আল-আমিন কোচিং সেন্টার"
  override val phoneLabel = "মোবাইল নম্বর"
  override val subjectSpecialtyLabel = "পড়ানোর বিষয়সমূহ"
  override val teacherSubjectsPlaceholder = "যেমন: গণিত, ইংরেজি, বিজ্ঞান"
  override val saveProfileButton = "পরিচয় সংরক্ষণ করুন"
  override val saveShortLabel = "সংরক্ষণ"
  override val editProfileButton = "সম্পাদনা করুন"
  override val profileEditTitle = "প্রোফাইল সম্পাদনা"
  override val doneEditingButton = "সম্পন্ন"
  override val changePhotoOption = "ছবি বদলান"
  override val removePhotoOption = "ছবি সরান"
  override val tapPhotoToChangeHint = "প্রোফাইল ছবি"
  override val photoUpdatedMessage = "প্রোফাইল ছবি আপডেট হয়েছে"
  override val photoRemovedMessage = "প্রোফাইল ছবি মুছে ফেলা হয়েছে"
  override val photoPickErrorMessage = "ছবি লোড করা যায়নি, আবার চেষ্টা করুন"
  override val profileStatsStudents = "শিক্ষার্থী"
  override val profileStatsClasses = "শ্রেণি"
  override val profileStatsCollected = "এ মাসের আদায়"
  override val profileDetailsTitle = "ব্যক্তিগত তথ্য"
  override val notAddedYet = "যোগ করা হয়নি"
  override val addQualificationPrompt = "+ যোগ্যতা যোগ করুন"
  override val addInstitutePrompt = "+ প্রতিষ্ঠান যোগ করুন"
  override val addPhonePrompt = "+ মোবাইল নম্বর যোগ করুন"
  override val addSubjectsPrompt = "+ বিষয়সমূহ যোগ করুন"
  override val addClassShortButton = "শ্রেণি যোগ"
  override val aboutAppSection = "অ্যাপ সম্পর্কে"
  override val appVersionLabel = "সংস্করণ"
  override val openProfileButton = "শিক্ষকের প্রোফাইল দেখুন"
  override val savingText = "সংরক্ষণ হচ্ছে..."
  override val profileSavedMessage = "শিক্ষকের পরিচয় সংরক্ষিত হয়েছে"
  override val teacherNameRequiredError = "অনুগ্রহ করে শিক্ষকের নাম লিখুন"
  override val classSetupSection = "শ্রেণি সেটআপ"
  override val classSetupSubtitle = "আপনি যে শ্রেণি বা ব্যাচগুলো পড়ান সেগুলো যোগ ও সম্পাদনা করুন।"
  override val addClassButton = "নতুন শ্রেণি"
  override val addPresetClassesButton = "৬ষ্ঠ–১০ম শ্রেণি যোগ করুন"
  override val editClassTitle = "শ্রেণি সম্পাদনা"
  override val newClassTitle = "নতুন শ্রেণি যোগ করুন"
  override val classNameLabel = "শ্রেণি বা ব্যাচের নাম *"
  override val classNamePlaceholder = "যেমন: ৮ম শ্রেণি বা HSC গণিত"
  override val defaultFeeLabel = "ডিফল্ট মাসিক বেতন (৳)"
  override val classNameRequiredError = "শ্রেণির নাম লিখুন"
  override val invalidFeeError = "সঠিক বেতনের পরিমাণ লিখুন"
  override val deleteClassTitle = "শ্রেণি মুছে ফেলবেন?"
  override val deleteClassConfirmMessage = "আপনি কি নিশ্চিতভাবে এই শ্রেণিটি তালিকা থেকে মুছে ফেলতে চান?"
  override val saveButton = "সংরক্ষণ করুন"
  override val cancelButton = "বাতিল"
  override val deleteButton = "মুছে ফেলুন"
  override val editContentDesc = "সম্পাদনা করুন"
  override val editShortLabel = "সম্পাদনা"
  override val deleteContentDesc = "মুছে ফেলুন"
  override val classAddedMessage = "নতুন শ্রেণি যুক্ত হয়েছে"
  override val classUpdatedMessage = "শ্রেণির তথ্য আপডেট হয়েছে"
  override val classDeletedMessage = "শ্রেণি মুছে ফেলা হয়েছে"
  override val presetClassesAddedMessage = "প্রাথমিক শ্রেণিসমূহ যুক্ত হয়েছে"
  override val appearanceSection = "থিম ও ভাষা"
  override val themeLabel = "অ্যাপের থিম"
  override val themeSystem = "সিস্টেম"
  override val themeLight = "হালকা"
  override val themeDark = "গাঢ়"
  override val languageLabel = "অ্যাপের ভাষা"
  override val languageBengali = "বাংলা"
  override val languageEnglish = "English"
  override val accountSection = "অ্যাকাউন্ট"
  override val signedInAs = "সংযুক্ত অ্যাকাউন্ট"
  override val signOutButton = "সাইন আউট করুন"
  override val retryButton = "আবার চেষ্টা করুন"
  override val loadingMessage = "তথ্য লোড হচ্ছে..."
  override val studentSearchPlaceholder = "নাম, রোল বা ফোন নম্বর দিয়ে খুঁজুন..."
  override val clearSearchContentDesc = "অনুসন্ধান মুছুন"
  override val allClassesFilter = "সব শ্রেণি"
  override val addStudentFab = "শিক্ষার্থী যোগ"
  override val totalShownPrefix = "মোট শিক্ষার্থী"
  override val studentsCountSuffix = "জন"
  override val noStudentsTitle = "এখনো কোনো শিক্ষার্থী নেই"
  override val noStudentsDesc = "আপনার টিউশনের প্রথম শিক্ষার্থী যোগ করে হিসাব রাখা শুরু করুন।"
  override val addFirstStudentButton = "প্রথম শিক্ষার্থী যোগ করুন"
  override val noSearchResultsTitle = "কোনো শিক্ষার্থী পাওয়া যায়নি"
  override val noSearchResultsDesc = "খোঁজার শব্দ বা শ্রেণির ফিল্টার পরিবর্তন করে আবার দেখুন।"
  override val clearFiltersButton = "ফিল্টার মুছুন"
  override val newStudentTitle = "নতুন শিক্ষার্থী যোগ করুন"
  override val editStudentTitle = "শিক্ষার্থীর তথ্য সম্পাদনা"
  override val studentRollLabel = "রোল নম্বর *"
  override val studentRollPlaceholder = "যেমন: ০১"
  override val studentClassLabel = "শ্রেণি *"
  override val studentNameLabel = "শিক্ষার্থীর নাম *"
  override val studentSubjectLabel = "বিষয়"
  override val studentSubjectPlaceholder = "যেমন: গণিত, বিজ্ঞান"
  override val studentParentLabel = "পিতা-মাতার নাম"
  override val studentPhoneLabel = "ফোন নম্বর"
  override val studentMonthlyFeeLabel = "মাসিক বেতন (৳)"
  override val studentStartDateLabel = "শুরুর তারিখ *"
  override val studentNotesLabel = "মন্তব্য"
  override val studentRollRequiredError = "অনুগ্রহ করে রোল নম্বর লিখুন"
  override val studentClassRequiredError = "অনুগ্রহ করে শ্রেণি নির্বাচন বা লিখুন"
  override val studentNameRequiredError = "অনুগ্রহ করে শিক্ষার্থীর নাম লিখুন"
  override val studentAddedMessage = "নতুন শিক্ষার্থী যুক্ত হয়েছে"
  override val studentUpdatedMessage = "শিক্ষার্থীর তথ্য আপডেট হয়েছে"
  override val studentDeletedMessage = "শিক্ষার্থী মুছে ফেলা হয়েছে"
  override val deleteStudentTitle = "শিক্ষার্থী মুছে ফেলবেন?"
  override val deleteStudentConfirmMessage = "আপনি কি নিশ্চিতভাবে এই শিক্ষার্থীর তথ্য মুছে ফেলতে চান?"
  override val rollBadgePrefix = "রোল"
  override val startDatePrefix = "শুরু:"
  override val guardianPrefix = "অভিভাবক:"
  override val callGuardianButton = "কল করুন"
  override val studentDetailsTitle = "শিক্ষার্থীর বিবরণ"
  override val okButton = "ঠিক আছে"
  override val feesSummaryModeTab = "হিসাব"
  override val feesHistoryModeTab = "লেনদেন"
  override val feeExpectedLabel = "মোট প্রাপ্য"
  override val feeStatusAll = "সব"
  override val feeStatusDue = "বকেয়া"
  override val feeStatusPartial = "আংশিক"
  override val feeStatusPaid = "পরিশোধিত"
  override val collectFeeButton = "বেতন নিন"
  override val addMoreFeeButton = "আরও জমা"
  override val paidAmountLabel = "জমা"
  override val monthlyFeeShortLabel = "মাসিক"
  override val collectFeeDialogTitle = "বেতন গ্রহণ"
  override val feeAmountLabel = "বেতনের পরিমাণ (৳) *"
  override val paymentDateLabel = "জমা দেওয়ার তারিখ"
  override val paymentMethodLabel = "পেমেন্ট মাধ্যম"
  override val paymentNotesLabel = "মন্তব্য (ঐচ্ছিক)"
  override val paymentNotesPlaceholder = "যেমন: রশিদ নম্বর বা অর্ধেক বেতন"
  override val methodCash = "নগদ"
  override val methodBkash = "বিকাশ"
  override val methodNagad = "নগদ (Nagad)"
  override val methodBank = "ব্যাংক"
  override val methodOther = "অন্যান্য"
  override val invalidPaymentAmountError = "অনুগ্রহ করে ১ বা তার বেশি সঠিক পরিমাণ লিখুন"
  override val paymentRecordedMessage = "বেতন জমা হয়েছে"
  override val paymentDeletedMessage = "পেমেন্ট রশিদ মুছে ফেলা হয়েছে"
  override val deletePaymentTitle = "রশিদ মুছে ফেলবেন?"
  override val deletePaymentConfirmMessage = "আপনি কি নিশ্চিতভাবে এই পেমেন্ট রশিদটি মুছে ফেলতে চান?"
  override val noFeeStudentsTitle = "এই মাসে কোনো শিক্ষার্থী নেই"
  override val noFeeStudentsDesc = "শিক্ষার্থী ট্যাব থেকে শিক্ষার্থী যোগ করুন অথবা আগের/পরের মাস দেখুন।"
  override val noFilteredFeesTitle = "এই ফিল্টারে কোনো হিসাব নেই"
  override val noFilteredFeesDesc = "স্ট্যাটাস বা শ্রেণির ফিল্টার পরিবর্তন করে দেখুন।"
  override val noPaymentsThisMonthTitle = "এই মাসে এখনো কোনো বেতন জমা হয়নি"
  override val noPaymentsThisMonthDesc =
    "'হিসাব' ট্যাব থেকে শিক্ষার্থীর পাশে থাকা 'বেতন নিন' বোতামে ট্যাপ করে বেতন জমা নিন।"
  override val previousMonthContentDesc = "আগের মাস"
  override val nextMonthContentDesc = "পরের মাস"
  override val receiptsCountLabel = "টি রশিদ"
  override val useFullDueChip = "পুরো বকেয়া"
  override val studentPaymentHistoryTitle = "এই মাসের রশিদসমূহ"
  override val attendancePreviousDayDesc = "আগের দিন"
  override val attendanceNextDayDesc = "পরের দিন"
  override val attendancePickDateDesc = "তারিখ নির্বাচন করুন"
  override val attendanceTodayButton = "আজ"
  override val attendanceUnmarkedLabel = "বাকি"
  override val attendanceRateLabel = "উপস্থিতির হার"
  override val attendanceFilterAll = "সব"
  override val attendanceFilterPresent = "উপস্থিত"
  override val attendanceFilterAbsent = "অনুপস্থিত"
  override val attendanceFilterUnmarked = "বাকি"
  override val markAllPresentButton = "সবাই উপস্থিত"
  override val markAllAbsentButton = "সবাই অনুপস্থিত"
  override val attendanceMarkedAllPresentMsg = "সবার উপস্থিতি চিহ্নিত হয়েছে"
  override val attendanceMarkedAllAbsentMsg = "সবার অনুপস্থিতি চিহ্নিত হয়েছে"
  override val noAttendanceStudentsTitle = "এই তারিখে কোনো শিক্ষার্থী নেই"
  override val noAttendanceStudentsDesc = "শিক্ষার্থী ট্যাব থেকে শিক্ষার্থী যোগ করুন অথবা অন্য তারিখ দেখুন।"
  override val noFilteredAttendanceTitle = "এই ফিল্টারে কোনো শিক্ষার্থী নেই"
  override val noFilteredAttendanceDesc = "উপস্থিতি বা শ্রেণির ফিল্টার পরিবর্তন করে দেখুন।"
  override val homeViewDetailsCta = "বিস্তারিত"
  override val homeTakeAttendanceCta = "হাজিরা নিন"
  override val homeQuickActionsTitle = "দ্রুত নেভিগেশন"
  override val homeQuickStudents = "শিক্ষার্থী"
  override val homeQuickFees = "বেতন আদায়"
  override val homeQuickAttendance = "হাজিরা নিন"
  override val homeManageClassesCta = "পরিচালনা"
  override val homePendingDuesTitle = "চলতি মাসের বকেয়া তালিকা"
  override val homePendingDuesSubtitle = "দ্রুত বেতন আদায়ের জন্য ট্যাপ করুন"
  override val homeAllFeesSettledTitle = "এ মাসের সব বেতন আদায় সম্পন্ন!"
  override val homeAllFeesSettledDesc = "এই মুহূর্তে কোনো শিক্ষার্থীর বকেয়া নেই।"
  override val homeClassesCountLabel = "শ্রেণি"
  override val homeRevealCollectionCta = "আদায় দেখুন"
  override val homeSearchStudentsDesc = "শিক্ষার্থী খুঁজুন"
  override val homeCurrentMonthFeesTitle = "চলতি মাসের বেতন"
  override val studentSortRoll = "রোল"
  override val studentSortName = "নাম"
  override val studentAttendanceStatsTitle = "হাজিরার সারসংক্ষেপ"
  override val studentMonthlyCalendarTitle = "মাসিক হাজিরা"
  override val studentNoMonthAttendanceYet = "এই মাসে কোনো হাজিরা নেই"
  override val studentCalendarNoteLegend = "নোট"
  override val studentFeeHistoryTitle = "বেতনের লেনদেন"
  override val studentTotalPaidLabel = "মোট আদায়"
  override val studentTotalDueLabel = "মোট বকেয়া"
  override val studentAllDuesCleared = "সব পরিশোধিত"
  override val studentRemainingDuePrefix = "বাকি"
  override val studentInstallmentsCountSuffix = "টি কিস্তি • বিস্তারিত দেখুন"
  override val studentShowMoreMonthsLabel = "সব মাস দেখুন"
  override val studentShowLessMonthsLabel = "কম দেখুন"
  override val studentNoPaymentsYet = "এখনো কোনো বেতন জমা হয়নি।"
  override val studentNoAttendanceYet = "এখনো কোনো হাজিরা নথিভুক্ত হয়নি।"
  override val sendSmsButton = "মেসেজ"
  override val shareReceiptButton = "রশিদ শেয়ার"
  override val digitalReceiptTitle = "বেতন জমার রশিদ"
  override val receiptPaidStamp = "পরিশোধিত"
  override val receiptNumberLabel = "রশিদ নং"
  override val quickHalfDueChip = "অর্ধেক"
  override val attendanceAllDoneBadge = "সবাই চিহ্নিত"
  override val attendanceWeekStripPrevDesc = "আগের সপ্তাহ"
  override val attendanceWeekStripNextDesc = "পরের সপ্তাহ"
  override val topSubtitleStudents = "শিক্ষার্থী ডিরেক্টরি"
  override val topSubtitleFees = "মাসিক বেতন ও বকেয়া"
  override val topSubtitleAttendance = "দৈনিক হাজিরা খাতা"
  override val topSubtitleSettings = "অ্যাপ ও শিক্ষক সেটআপ"
  override val homeDashboardTitle = "আজকের ড্যাশবোর্ড"
  override val homeThisMonthCollectedLabel = "এ মাসে আদায়"
  override val homeTodayPresentRatioLabel = "আজ উপস্থিত"
  override val homeTotalPayableLabel = "মোট পাওনা"
  override val homePendingDuesTotalPrefix = "মোট বাকি"
  override val homeExpandListLabel = "দেখুন"
  override val homeCollapseListLabel = "বন্ধ করুন"
  override val studentSheetAddSubtitle = "শিক্ষার্থীর তথ্য পূরণ করুন"
  override val studentSheetEditSubtitle = "শিক্ষার্থীর তথ্য হালনাগাদ করুন"
  override val studentGenderLabel = "শিক্ষার্থীর ধরন *"
  override val studentGenderMale = "ছাত্র"
  override val studentGenderFemale = "ছাত্রী"
  override val studentNamePlaceholder = "শিক্ষার্থীর নাম লিখুন"
  override val studentRollOptionalLabel = "রোল নম্বর"
  override val studentClassHint = "শ্রেণি"
  override val studentSubjectHtmlPlaceholder = "বিষয় লিখুন"
  override val studentPhonePlaceholder = "01XXXXXXXXX"
  override val studentFeeAmountLabel = "টাকার পরিমাণ"
  override val studentFeePlaceholder = "টাকা"
  override val studentStartDateSimpleLabel = "শুরুর তারিখ"
  override val studentMoreInfoTitle = "আরও তথ্য"
  override val studentMoreInfoHint = "পিতা, মাতা, মন্তব্য"
  override val studentFatherNameLabel = "পিতার নাম"
  override val studentFatherNamePlaceholder = "পিতার নাম লিখুন"
  override val studentMotherNameLabel = "মাতার নাম"
  override val studentMotherNamePlaceholder = "মাতার নাম লিখুন"
  override val studentNotesPlaceholder = "প্রয়োজনীয় মন্তব্য লিখুন"
  override val studentPhotoOptionalHint = "শিক্ষার্থীর ছবি (ঐচ্ছিক)"
  override val studentPhotoAddLabel = "ছবি যোগ"
  override val studentPhotoChangeLabel = "ছবি বদলান"
  override val studentPhotoRemoveLabel = "সরান"
  override val attendanceSearchPlaceholder = "নাম বা রোল দিয়ে খুঁজুন..."
  override val attendanceSearchToggleDesc = "শিক্ষার্থী খুঁজুন"
  override val attendanceRemainingPresentButton = "বাকিদের উপস্থিত"
  override val attendanceNoteDialogTitle = "হাজিরার নোট"
  override val attendanceNotePlaceholder = "কারণ বা মন্তব্য লিখুন (যেমন: অসুস্থ)"
  override val attendanceNoteSavedMsg = "হাজিরার নোট সংরক্ষিত হয়েছে"
  override val attendanceNoteChipSick = "অসুস্থ"
  override val attendanceNoteChipLeave = "ছুটি"
  override val attendanceNoteChipLate = "দেরি"
  override val attendanceNoteChipFamily = "পারিবারিক কাজ"
  override val attendanceDateLabel = "তারিখ"
  override val attendanceConfirmAllAbsentTitle = "সবাইকে অনুপস্থিত করবেন?"
  override val attendanceConfirmAllAbsentMsg = "তালিকায় থাকা সকল শিক্ষার্থীকে অনুপস্থিত হিসেবে চিহ্নিত করা হবে।"
  override val attendanceConfirmButton = "হ্যাঁ, চিহ্নিত করুন"
  override val attendanceClearFilterLabel = "সব দেখুন"
  override val attendanceDailyModeTab = "দৈনিক"
  override val attendanceMonthlyModeTab = "মাসিক হিসাব"
  override val attendanceTodayLedgerPill = "আজকের খাতা"
  override val attendanceSelectedDayPill = "নির্বাচিত দিন"
  override val attendanceTotalClassesPrefix = "মোট ক্লাস"
  override val attendanceDaysSuffix = "দিন"
  override val attendanceAvgRateLabel = "গড় উপস্থিতি"
  override val attendanceNoMonthlyRecordsTitle = "এই মাসে কোনো হাজিরা নেওয়া হয়নি"
  override val attendanceNoMonthlyRecordsDesc =
    "দৈনিক ট্যাব থেকে হাজিরা নিন অথবা আগের/পরের মাস দেখুন।"
  override val attendanceNoStudentMonthlyHistory = "এই মাসে কোনো হাজিরার রেকর্ড নেই"
  override val attendanceBackToTodayButton = "আজে ফিরুন"
  override val attendanceActiveFilterPrefix = "ফিল্টার:"
  override val attendanceStudentsUnit = "জন"
  override val attendanceTimesSuffix = " বার"
  override val attendanceNoActiveStudentsTitle = "এই তারিখে কোনো সক্রিয় শিক্ষার্থী নেই"
  override val attendanceNoActiveStudentsDesc =
    "বর্তমান শিক্ষার্থীদের শুরুর তারিখ এই তারিখের পরে। অন্য তারিখ দেখুন বা আজে ফিরে যান।"
  override val attendanceGoToDailyButton = "দৈনিক হাজিরায় যান"
  override val attendanceReportModeTab = "রিপোর্ট"
  override val reportTitle = "রিপোর্ট"
  override val reportClassPrefix = "শ্রেণি:"
  override val reportDailySubtitle = "দৈনিক রিপোর্ট"
  override val reportMonthlySubtitle = "মাসিক রিপোর্ট"
  override val reportYearlySubtitle = "বার্ষিক রিপোর্ট"
  override val reportTabDaily = "দৈনিক"
  override val reportTabMonthly = "মাসিক"
  override val reportTabYearly = "বার্ষিক"
  override val reportWorkingDaysLabel = "কার্যদিবস"
  override val reportColumnRoll = "রোল"
  override val reportColumnName = "নাম"
  override val reportColumnStatus = "অবস্থা"
  override val reportColumnRate = "হার"
  override val reportDayAndTimeSection = "দিন ও সময়"
  override val reportMonthlyBreakdownSection = "মাসভিত্তিক সারাংশ"
  override val reportTimePrefix = "সময়:"
  override val reportViewAndDownloadButton = "দেখুন ও ডাউনলোড"
  override val reportSharePdfDesc = "PDF শেয়ার করুন"
  override val reportNoRecordsForDate = "এই তারিখে কোনো হাজিরার রেকর্ড নেই"
  override val reportNoRecordsForYear = "এই বছরে কোনো হাজিরার রেকর্ড নেই"
  override val reportPdfGeneratingMsg = "PDF তৈরি হচ্ছে..."
  override val reportPdfErrorMsg = "PDF তৈরি করা যায়নি, আবার চেষ্টা করুন"
  override val reportYearSuffix = "সাল"
  override val offlineBannerStatus = "অফলাইন মোড • নতুন তথ্য ফোনে জমা হচ্ছে"
  override val offlinePendingBannerStatus = "অফলাইন মোড • নেট এলে সিঙ্ক হবে"
  override val syncingBannerStatus = "ক্লাউডে সিঙ্ক হচ্ছে..."
  override val savedOfflineSyncPendingMessage = "অফলাইনে সংরক্ষিত হয়েছে — নেট এলে অটো সিঙ্ক হবে"
  override val deletedOfflineSyncPendingMessage = "অফলাইনে মুছে ফেলা হয়েছে — নেট এলে সিঙ্ক হবে"
}

object EnStrings : AppStrings {
  override val language = AppLanguage.ENGLISH
  override val appName = "Tutor Khata"
  override val appTagline = "Smart companion for private tutors"
  override val navHome = "Home"
  override val navStudents = "Students"
  override val navFees = "Fees"
  override val navAttendance = "Attendance"
  override val menuMoreOptions = "More options"
  override val menuSettings = "Settings"
  override val menuSignOut = "Sign Out"
  override val backContentDesc = "Go back"
  override val authHeadline = "Your entire tuition ledger, neatly organized"
  override val authSubtitle =
    "Manage student profiles, monthly fees & dues, and daily attendance effortlessly."
  override val authFeatureStudents = "Students"
  override val authFeatureFees = "Fees & Dues"
  override val authFeatureAttendance = "Attendance"
  override val authSignInButton = "Continue with Google"
  override val authSigningIn = "Signing in..."
  override val authPrivacyNote = "Your records stay privately synced to your own Google account."
  override val greetingMorning = "Good Morning"
  override val greetingAfternoon = "Good Afternoon"
  override val greetingEvening = "Good Evening"
  override val greetingNight = "Good Night"
  override val defaultTutorTitle = "Tutor"
  override val feeCollectionRateTitle = "This Month's Fee Collection"
  override val totalStudentsLabel = "Total Students"
  override val collectedAmountLabel = "Collected"
  override val dueAmountLabel = "Due"
  override val todayAttendanceTitle = "Today's Attendance Summary"
  override val presentLabel = "Present"
  override val absentLabel = "Absent"
  override val configuredClassesTitle = "Configured Classes"
  override val setupQuickActionTitle = "Getting Started"
  override val setupQuickActionSubtitle =
    "Set up your tutor profile and teaching classes in Settings first."
  override val openSettingsCta = "Open Settings"
  override val noClassesAddedYet = "No classes added yet."
  override val addClassShortcut = "Set Up Classes"
  override val currencyPrefix = "৳"
  override val perMonthSuffix = "/mo"
  override val studentsUpcomingTitle = "Student Directory"
  override val studentsUpcomingDesc =
    "In Step 2, you will be able to add, edit, delete, search, and filter students by class."
  override val feesUpcomingTitle = "Monthly Fees & Dues"
  override val feesUpcomingDesc =
    "In Step 3, you will be able to collect monthly tuition fees and track pending dues."
  override val attendanceUpcomingTitle = "Daily Attendance Register"
  override val attendanceUpcomingDesc =
    "In Step 4, you will be able to mark daily present and absent status per class."
  override val stepReadyBadge = "Shell Ready"
  override val settingsTitle = "Settings"
  override val profileTitle = "Teacher Profile"
  override val teacherIdentitySection = "Teacher Identity"
  override val teacherNameLabel = "Teacher Name *"
  override val teacherQualificationLabel = "Qualification"
  override val teacherQualificationPlaceholder = "e.g., B.Sc in Math, M.A"
  override val instituteNameLabel = "Coaching / Batch Name"
  override val teacherInstitutePlaceholder = "e.g., Scholars Coaching Center"
  override val phoneLabel = "Phone Number"
  override val subjectSpecialtyLabel = "Subjects Taught"
  override val teacherSubjectsPlaceholder = "e.g., Math, English, Science"
  override val saveProfileButton = "Save Profile"
  override val saveShortLabel = "Save"
  override val editProfileButton = "Edit Profile"
  override val profileEditTitle = "Edit Profile"
  override val doneEditingButton = "Done"
  override val changePhotoOption = "Change Photo"
  override val removePhotoOption = "Remove Photo"
  override val tapPhotoToChangeHint = "Profile Photo"
  override val photoUpdatedMessage = "Profile photo updated"
  override val photoRemovedMessage = "Profile photo removed"
  override val photoPickErrorMessage = "Could not load photo, please try again"
  override val profileStatsStudents = "Students"
  override val profileStatsClasses = "Classes"
  override val profileStatsCollected = "Collected"
  override val profileDetailsTitle = "Personal Details"
  override val notAddedYet = "Not added"
  override val addQualificationPrompt = "+ Add qualification"
  override val addInstitutePrompt = "+ Add institute"
  override val addPhonePrompt = "+ Add phone number"
  override val addSubjectsPrompt = "+ Add subjects"
  override val addClassShortButton = "Add Class"
  override val aboutAppSection = "About App"
  override val appVersionLabel = "Version"
  override val openProfileButton = "View Teacher Profile"
  override val savingText = "Saving..."
  override val profileSavedMessage = "Teacher profile saved"
  override val teacherNameRequiredError = "Please enter teacher name"
  override val classSetupSection = "Class Setup"
  override val classSetupSubtitle = "Add and manage the classes or batches you teach."
  override val addClassButton = "New Class"
  override val addPresetClassesButton = "Add Class 6–10"
  override val editClassTitle = "Edit Class"
  override val newClassTitle = "Add New Class"
  override val classNameLabel = "Class or Batch Name *"
  override val classNamePlaceholder = "e.g., Class 8 or HSC Math"
  override val defaultFeeLabel = "Default Monthly Fee (৳)"
  override val classNameRequiredError = "Please enter a class name"
  override val invalidFeeError = "Please enter a valid fee amount"
  override val deleteClassTitle = "Delete Class?"
  override val deleteClassConfirmMessage = "Are you sure you want to remove this class from your list?"
  override val saveButton = "Save"
  override val cancelButton = "Cancel"
  override val deleteButton = "Delete"
  override val editContentDesc = "Edit"
  override val editShortLabel = "Edit"
  override val deleteContentDesc = "Delete"
  override val classAddedMessage = "Class added"
  override val classUpdatedMessage = "Class updated"
  override val classDeletedMessage = "Class removed"
  override val presetClassesAddedMessage = "Default classes added"
  override val appearanceSection = "Theme & Language"
  override val themeLabel = "App Theme"
  override val themeSystem = "System"
  override val themeLight = "Light"
  override val themeDark = "Dark"
  override val languageLabel = "App Language"
  override val languageBengali = "বাংলা"
  override val languageEnglish = "English"
  override val accountSection = "Account"
  override val signedInAs = "Signed in as"
  override val signOutButton = "Sign Out"
  override val retryButton = "Retry"
  override val loadingMessage = "Loading data..."
  override val studentSearchPlaceholder = "Search by name, roll or phone..."
  override val clearSearchContentDesc = "Clear search"
  override val allClassesFilter = "All Classes"
  override val addStudentFab = "Add Student"
  override val totalShownPrefix = "Students"
  override val studentsCountSuffix = ""
  override val noStudentsTitle = "No students yet"
  override val noStudentsDesc = "Add your first student to start tracking profiles, fees, and attendance."
  override val addFirstStudentButton = "Add First Student"
  override val noSearchResultsTitle = "No matching students"
  override val noSearchResultsDesc = "Try adjusting your search query or selected class filter."
  override val clearFiltersButton = "Clear Filters"
  override val newStudentTitle = "Add New Student"
  override val editStudentTitle = "Edit Student"
  override val studentRollLabel = "Roll Number *"
  override val studentRollPlaceholder = "e.g., 01"
  override val studentClassLabel = "Class *"
  override val studentNameLabel = "Student Name *"
  override val studentSubjectLabel = "Subjects"
  override val studentSubjectPlaceholder = "e.g., Math, Science"
  override val studentParentLabel = "Parent / Guardian Name"
  override val studentPhoneLabel = "Phone Number"
  override val studentMonthlyFeeLabel = "Monthly Fee (৳)"
  override val studentStartDateLabel = "Start Date *"
  override val studentNotesLabel = "Notes / Remarks"
  override val studentRollRequiredError = "Please enter roll number"
  override val studentClassRequiredError = "Please select or enter a class"
  override val studentNameRequiredError = "Please enter student name"
  override val studentAddedMessage = "Student added"
  override val studentUpdatedMessage = "Student updated"
  override val studentDeletedMessage = "Student deleted"
  override val deleteStudentTitle = "Delete Student?"
  override val deleteStudentConfirmMessage = "Are you sure you want to delete this student record?"
  override val rollBadgePrefix = "Roll"
  override val startDatePrefix = "Started:"
  override val guardianPrefix = "Guardian:"
  override val callGuardianButton = "Call"
  override val studentDetailsTitle = "Student Details"
  override val okButton = "OK"
  override val feesSummaryModeTab = "Summary"
  override val feesHistoryModeTab = "Receipts"
  override val feeExpectedLabel = "Expected"
  override val feeStatusAll = "All"
  override val feeStatusDue = "Due"
  override val feeStatusPartial = "Partial"
  override val feeStatusPaid = "Paid"
  override val collectFeeButton = "Collect"
  override val addMoreFeeButton = "Add Pay"
  override val paidAmountLabel = "Paid"
  override val monthlyFeeShortLabel = "Fee"
  override val collectFeeDialogTitle = "Collect Monthly Fee"
  override val feeAmountLabel = "Amount Paid (৳) *"
  override val paymentDateLabel = "Payment Date"
  override val paymentMethodLabel = "Payment Method"
  override val paymentNotesLabel = "Notes (Optional)"
  override val paymentNotesPlaceholder = "e.g. Receipt # or partial note"
  override val methodCash = "Cash"
  override val methodBkash = "bKash"
  override val methodNagad = "Nagad"
  override val methodBank = "Bank"
  override val methodOther = "Other"
  override val invalidPaymentAmountError = "Please enter a valid amount (1 or more)"
  override val paymentRecordedMessage = "Payment recorded"
  override val paymentDeletedMessage = "Payment receipt deleted"
  override val deletePaymentTitle = "Delete Receipt?"
  override val deletePaymentConfirmMessage = "Are you sure you want to delete this payment receipt?"
  override val noFeeStudentsTitle = "No students for this month"
  override val noFeeStudentsDesc = "Add students in the Students tab or switch months."
  override val noFilteredFeesTitle = "No matching fee records"
  override val noFilteredFeesDesc = "Try changing the status or class filter."
  override val noPaymentsThisMonthTitle = "No payments recorded this month"
  override val noPaymentsThisMonthDesc =
    "Switch to Summary and tap Collect next to a student to record a payment."
  override val previousMonthContentDesc = "Previous month"
  override val nextMonthContentDesc = "Next month"
  override val receiptsCountLabel = "receipts"
  override val useFullDueChip = "Full Due"
  override val studentPaymentHistoryTitle = "Receipts This Month"
  override val attendancePreviousDayDesc = "Previous day"
  override val attendanceNextDayDesc = "Next day"
  override val attendancePickDateDesc = "Pick date"
  override val attendanceTodayButton = "Today"
  override val attendanceUnmarkedLabel = "Unmarked"
  override val attendanceRateLabel = "Attendance Rate"
  override val attendanceFilterAll = "All"
  override val attendanceFilterPresent = "Present"
  override val attendanceFilterAbsent = "Absent"
  override val attendanceFilterUnmarked = "Unmarked"
  override val markAllPresentButton = "All Present"
  override val markAllAbsentButton = "All Absent"
  override val attendanceMarkedAllPresentMsg = "Marked all visible students present"
  override val attendanceMarkedAllAbsentMsg = "Marked all visible students absent"
  override val noAttendanceStudentsTitle = "No students for this date"
  override val noAttendanceStudentsDesc = "Add students in the Students tab or select another date."
  override val noFilteredAttendanceTitle = "No matching students"
  override val noFilteredAttendanceDesc = "Try changing the status or class filter."
  override val homeViewDetailsCta = "Details"
  override val homeTakeAttendanceCta = "Mark Now"
  override val homeQuickActionsTitle = "Quick Actions"
  override val homeQuickStudents = "Students"
  override val homeQuickFees = "Collect Fee"
  override val homeQuickAttendance = "Attendance"
  override val homeManageClassesCta = "Manage"
  override val homePendingDuesTitle = "Pending Dues This Month"
  override val homePendingDuesSubtitle = "Tap to collect tuition quickly"
  override val homeAllFeesSettledTitle = "All fees collected for this month!"
  override val homeAllFeesSettledDesc = "No pending student dues right now."
  override val homeClassesCountLabel = "Classes"
  override val homeRevealCollectionCta = "Tap for Income"
  override val homeSearchStudentsDesc = "Search students"
  override val homeCurrentMonthFeesTitle = "Monthly Fees"
  override val studentSortRoll = "Roll"
  override val studentSortName = "Name"
  override val studentAttendanceStatsTitle = "Attendance Record"
  override val studentMonthlyCalendarTitle = "Monthly Attendance"
  override val studentNoMonthAttendanceYet = "No attendance recorded this month"
  override val studentCalendarNoteLegend = "Note"
  override val studentFeeHistoryTitle = "Payment History"
  override val studentTotalPaidLabel = "Total Paid"
  override val studentTotalDueLabel = "Total Due"
  override val studentAllDuesCleared = "All Settled"
  override val studentRemainingDuePrefix = "Due"
  override val studentInstallmentsCountSuffix = " payments • Tap to view"
  override val studentShowMoreMonthsLabel = "Show all months"
  override val studentShowLessMonthsLabel = "Show less"
  override val studentNoPaymentsYet = "No fee payments recorded yet."
  override val studentNoAttendanceYet = "No attendance records yet."
  override val sendSmsButton = "Message"
  override val shareReceiptButton = "Share Receipt"
  override val digitalReceiptTitle = "Tuition Payment Receipt"
  override val receiptPaidStamp = "PAID"
  override val receiptNumberLabel = "Receipt #"
  override val quickHalfDueChip = "Half"
  override val attendanceAllDoneBadge = "All Marked"
  override val attendanceWeekStripPrevDesc = "Previous week"
  override val attendanceWeekStripNextDesc = "Next week"
  override val topSubtitleStudents = "Student Directory"
  override val topSubtitleFees = "Monthly Fees & Dues"
  override val topSubtitleAttendance = "Daily Attendance"
  override val topSubtitleSettings = "App & Profile Setup"
  override val homeDashboardTitle = "Today's Dashboard"
  override val homeThisMonthCollectedLabel = "Collected This Month"
  override val homeTodayPresentRatioLabel = "Present Today"
  override val homeTotalPayableLabel = "Total Payable"
  override val homePendingDuesTotalPrefix = "Total due"
  override val homeExpandListLabel = "View"
  override val homeCollapseListLabel = "Hide"
  override val studentSheetAddSubtitle = "Fill in student details"
  override val studentSheetEditSubtitle = "Update student details"
  override val studentGenderLabel = "Student Type *"
  override val studentGenderMale = "Male"
  override val studentGenderFemale = "Female"
  override val studentNamePlaceholder = "Enter student name"
  override val studentRollOptionalLabel = "Roll Number"
  override val studentClassHint = "Class"
  override val studentSubjectHtmlPlaceholder = "Enter subject"
  override val studentPhonePlaceholder = "01XXXXXXXXX"
  override val studentFeeAmountLabel = "Fee Amount"
  override val studentFeePlaceholder = "Amount"
  override val studentStartDateSimpleLabel = "Start Date"
  override val studentMoreInfoTitle = "More Info"
  override val studentMoreInfoHint = "Father, Mother, Notes"
  override val studentFatherNameLabel = "Father's Name"
  override val studentFatherNamePlaceholder = "Enter father's name"
  override val studentMotherNameLabel = "Mother's Name"
  override val studentMotherNamePlaceholder = "Enter mother's name"
  override val studentNotesPlaceholder = "Enter notes if any"
  override val studentPhotoOptionalHint = "Student Photo (Optional)"
  override val studentPhotoAddLabel = "Add Photo"
  override val studentPhotoChangeLabel = "Change Photo"
  override val studentPhotoRemoveLabel = "Remove"
  override val attendanceSearchPlaceholder = "Search by name or roll..."
  override val attendanceSearchToggleDesc = "Search students"
  override val attendanceRemainingPresentButton = "Remaining Present"
  override val attendanceNoteDialogTitle = "Attendance Note"
  override val attendanceNotePlaceholder = "Add a reason or note (e.g. Sick)"
  override val attendanceNoteSavedMsg = "Attendance note saved"
  override val attendanceNoteChipSick = "Sick"
  override val attendanceNoteChipLeave = "On Leave"
  override val attendanceNoteChipLate = "Late"
  override val attendanceNoteChipFamily = "Family Work"
  override val attendanceDateLabel = "Date"
  override val attendanceConfirmAllAbsentTitle = "Mark all absent?"
  override val attendanceConfirmAllAbsentMsg = "All visible students will be marked absent for this date."
  override val attendanceConfirmButton = "Mark Absent"
  override val attendanceClearFilterLabel = "Show All"
  override val attendanceDailyModeTab = "Daily"
  override val attendanceMonthlyModeTab = "Monthly"
  override val attendanceTodayLedgerPill = "Today's Ledger"
  override val attendanceSelectedDayPill = "Selected Day"
  override val attendanceTotalClassesPrefix = "Total Classes"
  override val attendanceDaysSuffix = "days"
  override val attendanceAvgRateLabel = "Avg Attendance"
  override val attendanceNoMonthlyRecordsTitle = "No attendance recorded this month"
  override val attendanceNoMonthlyRecordsDesc =
    "Mark daily attendance or switch to another month."
  override val attendanceNoStudentMonthlyHistory = "No attendance records in this month"
  override val attendanceBackToTodayButton = "Back to Today"
  override val attendanceActiveFilterPrefix = "Filter:"
  override val attendanceStudentsUnit = "students"
  override val attendanceTimesSuffix = ""
  override val attendanceNoActiveStudentsTitle = "No active students on this date"
  override val attendanceNoActiveStudentsDesc =
    "Current students start after this date. Check another date or return to today."
  override val attendanceGoToDailyButton = "Go to Daily Attendance"
  override val attendanceReportModeTab = "Reports"
  override val reportTitle = "Reports"
  override val reportClassPrefix = "Class:"
  override val reportDailySubtitle = "Daily Report"
  override val reportMonthlySubtitle = "Monthly Report"
  override val reportYearlySubtitle = "Yearly Report"
  override val reportTabDaily = "Daily"
  override val reportTabMonthly = "Monthly"
  override val reportTabYearly = "Yearly"
  override val reportWorkingDaysLabel = "Working Days"
  override val reportColumnRoll = "Roll"
  override val reportColumnName = "Name"
  override val reportColumnStatus = "Status"
  override val reportColumnRate = "Rate"
  override val reportDayAndTimeSection = "Date & Time"
  override val reportMonthlyBreakdownSection = "Monthly Breakdown"
  override val reportTimePrefix = "Time:"
  override val reportViewAndDownloadButton = "View & Download"
  override val reportSharePdfDesc = "Share PDF"
  override val reportNoRecordsForDate = "No attendance recorded on this date"
  override val reportNoRecordsForYear = "No attendance recorded in this year"
  override val reportPdfGeneratingMsg = "Generating PDF..."
  override val reportPdfErrorMsg = "Could not generate PDF, please try again"
  override val reportYearSuffix = "Year"
  override val offlineBannerStatus = "Offline mode • Changes saved on device"
  override val offlinePendingBannerStatus = "Offline mode • Sync pending"
  override val syncingBannerStatus = "Syncing to cloud..."
  override val savedOfflineSyncPendingMessage = "Saved offline — will auto-sync when online"
  override val deletedOfflineSyncPendingMessage = "Deleted offline — will sync when online"
}

val LocalStrings = compositionLocalOf<AppStrings> { BnStrings }

fun stringsFor(language: AppLanguage): AppStrings =
  when (language) {
    AppLanguage.BENGALI -> BnStrings
    AppLanguage.ENGLISH -> EnStrings
  }

fun String.toBengaliDigits(): String {
  val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
  val sb = StringBuilder(length)
  for (ch in this) {
    if (ch in '0'..'9') sb.append(bnDigits[ch - '0']) else sb.append(ch)
  }
  return sb.toString()
}

fun formatNumber(value: Long, language: AppLanguage): String {
  val formatted = NumberFormat.getNumberInstance(Locale.US).format(value)
  return if (language == AppLanguage.BENGALI) formatted.toBengaliDigits() else formatted
}

fun formatCurrency(amount: Long, strings: AppStrings): String {
  return "${strings.currencyPrefix} ${formatNumber(amount, strings.language)}"
}

fun formatTodayDate(language: AppLanguage): String {
  val cal = Calendar.getInstance()
  val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
  val day = cal.get(Calendar.DAY_OF_MONTH)
  val month = cal.get(Calendar.MONTH)
  val year = cal.get(Calendar.YEAR)

  return if (language == AppLanguage.BENGALI) {
    val bnDays =
      arrayOf(
        "রবিবার",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "শুক্রবার",
        "শনিবার",
      )
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    val dayStr = day.toString().toBengaliDigits()
    val yearStr = year.toString().toBengaliDigits()
    "${bnDays[dayOfWeek - 1]}, $dayStr ${bnMonths[month]} $yearStr"
  } else {
    val enDays =
      arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val enMonths =
      arrayOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )
    "${enDays[dayOfWeek - 1]}, $day ${enMonths[month]} $year"
  }
}

fun formatTodayDayMonth(language: AppLanguage): String {
  val cal = Calendar.getInstance()
  val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
  val day = cal.get(Calendar.DAY_OF_MONTH)
  val month = cal.get(Calendar.MONTH)

  return if (language == AppLanguage.BENGALI) {
    val bnDays =
      arrayOf(
        "রবিবার",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "শুক্রবার",
        "শনিবার",
      )
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    "${bnDays[dayOfWeek - 1]}, ${day.toString().toBengaliDigits()} ${bnMonths[month]}"
  } else {
    val enDays =
      arrayOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val enMonths =
      arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    "${enDays[dayOfWeek - 1]}, $day ${enMonths[month]}"
  }
}

fun String.toEnglishDigits(): String {
  val sb = StringBuilder(length)
  for (ch in this) {
    if (ch in '০'..'৯') sb.append(('0'.code + (ch.code - '০'.code)).toChar()) else sb.append(ch)
  }
  return sb.toString()
}

fun todayIsoDate(): String {
  val cal = Calendar.getInstance()
  val y = cal.get(Calendar.YEAR)
  val m = cal.get(Calendar.MONTH) + 1
  val d = cal.get(Calendar.DAY_OF_MONTH)
  return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}

fun isoDateFromMillis(millis: Long): String {
  val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
  cal.timeInMillis = millis
  val y = cal.get(Calendar.YEAR)
  val m = cal.get(Calendar.MONTH) + 1
  val d = cal.get(Calendar.DAY_OF_MONTH)
  return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
}

fun millisFromIsoDate(isoDate: String): Long? {
  val parts = isoDate.split("-")
  if (parts.size != 3) return null
  val y = parts[0].toIntOrNull() ?: return null
  val m = parts[1].toIntOrNull() ?: return null
  val d = parts[2].toIntOrNull() ?: return null
  val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
  cal.clear()
  cal.set(y, m - 1, d, 0, 0, 0)
  return cal.timeInMillis
}

fun formatIsoDate(isoDate: String, language: AppLanguage): String {
  val parts = isoDate.split("-")
  if (parts.size != 3) return isoDate
  val y = parts[0].toIntOrNull() ?: return isoDate
  val m = (parts[1].toIntOrNull() ?: return isoDate) - 1
  val d = parts[2].toIntOrNull() ?: return isoDate
  if (m !in 0..11) return isoDate
  return if (language == AppLanguage.BENGALI) {
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    "${d.toString().toBengaliDigits()} ${bnMonths[m]} ${y.toString().toBengaliDigits()}"
  } else {
    val enMonths =
      arrayOf(
        "Jan",
        "Feb",
        "Mar",
        "Apr",
        "May",
        "Jun",
        "Jul",
        "Aug",
        "Sep",
        "Oct",
        "Nov",
        "Dec",
      )
    "$d ${enMonths[m]} $y"
  }
}

fun greetingForCurrentHour(strings: AppStrings): String {
  val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
  return when (hour) {
    in 5..11 -> strings.greetingMorning
    in 12..16 -> strings.greetingAfternoon
    in 17..19 -> strings.greetingEvening
    else -> strings.greetingNight
  }
}

fun currentMonthKey(): String {
  val cal = Calendar.getInstance()
  val y = cal.get(Calendar.YEAR)
  val m = cal.get(Calendar.MONTH) + 1
  return String.format(Locale.US, "%04d-%02d", y, m)
}

fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
  val parts = monthKey.split("-")
  val cal = Calendar.getInstance()
  if (parts.size == 2) {
    val y = parts[0].toIntOrNull()
    val m = parts[1].toIntOrNull()
    if (y != null && m != null && m in 1..12) {
      cal.clear()
      cal.set(y, m - 1, 1)
    }
  }
  cal.add(Calendar.MONTH, deltaMonths)
  val newY = cal.get(Calendar.YEAR)
  val newM = cal.get(Calendar.MONTH) + 1
  return String.format(Locale.US, "%04d-%02d", newY, newM)
}

fun formatMonthKey(monthKey: String, language: AppLanguage): String {
  val parts = monthKey.split("-")
  if (parts.size != 2) return monthKey
  val y = parts[0].toIntOrNull() ?: return monthKey
  val m = (parts[1].toIntOrNull() ?: return monthKey) - 1
  if (m !in 0..11) return monthKey
  return if (language == AppLanguage.BENGALI) {
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    "${bnMonths[m]} ${y.toString().toBengaliDigits()}"
  } else {
    val enMonths =
      arrayOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )
    "${enMonths[m]} $y"
  }
}

fun formatMonthNameOnly(monthKey: String, language: AppLanguage): String {
  val parts = monthKey.split("-")
  if (parts.size != 2) return monthKey
  val m = (parts[1].toIntOrNull() ?: return monthKey) - 1
  if (m !in 0..11) return monthKey
  return if (language == AppLanguage.BENGALI) {
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    bnMonths[m]
  } else {
    val enMonths =
      arrayOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )
    enMonths[m]
  }
}

fun paymentMethodLabel(methodName: String, strings: AppStrings): String =
  when (methodName) {
    "CASH" -> strings.methodCash
    "BKASH" -> strings.methodBkash
    "NAGAD" -> strings.methodNagad
    "BANK" -> strings.methodBank
    else -> strings.methodOther
  }

fun shiftIsoDate(isoDate: String, deltaDays: Int): String {
  val cal = Calendar.getInstance()
  val parts = isoDate.split("-")
  if (parts.size == 3) {
    val y = parts[0].toIntOrNull()
    val m = parts[1].toIntOrNull()
    val d = parts[2].toIntOrNull()
    if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
      cal.clear()
      cal.set(y, m - 1, d)
    }
  }
  cal.add(Calendar.DAY_OF_MONTH, deltaDays)
  val newY = cal.get(Calendar.YEAR)
  val newM = cal.get(Calendar.MONTH) + 1
  val newD = cal.get(Calendar.DAY_OF_MONTH)
  return String.format(Locale.US, "%04d-%02d-%02d", newY, newM, newD)
}

fun formatIsoDateWithWeekday(isoDate: String, language: AppLanguage): String {
  val parts = isoDate.split("-")
  if (parts.size != 3) return isoDate
  val y = parts[0].toIntOrNull() ?: return isoDate
  val m = (parts[1].toIntOrNull() ?: return isoDate) - 1
  val d = parts[2].toIntOrNull() ?: return isoDate
  if (m !in 0..11) return isoDate
  val cal = Calendar.getInstance()
  cal.clear()
  cal.set(y, m, d)
  val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
  return if (language == AppLanguage.BENGALI) {
    val bnDays =
      arrayOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
    val bnMonths =
      arrayOf(
        "জানু",
        "ফেব্রু",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টে",
        "অক্টো",
        "নভে",
        "ডিসে",
      )
    "${bnDays[dayOfWeek - 1]}, ${d.toString().toBengaliDigits()} ${bnMonths[m]} ${y.toString().toBengaliDigits()}"
  } else {
    val enDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val enMonths =
      arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    "${enDays[dayOfWeek - 1]}, $d ${enMonths[m]} $y"
  }
}

fun formatIsoDateFullMonthWithWeekday(isoDate: String, language: AppLanguage): String {
  val parts = isoDate.split("-")
  if (parts.size != 3) return isoDate
  val y = parts[0].toIntOrNull() ?: return isoDate
  val m = (parts[1].toIntOrNull() ?: return isoDate) - 1
  val d = parts[2].toIntOrNull() ?: return isoDate
  if (m !in 0..11) return isoDate
  val cal = Calendar.getInstance()
  cal.clear()
  cal.set(y, m, d)
  val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
  return if (language == AppLanguage.BENGALI) {
    val bnDays = arrayOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
    val bnMonths =
      arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর",
      )
    "${bnDays[dayOfWeek - 1]}, ${d.toString().toBengaliDigits()} ${bnMonths[m]} ${y.toString().toBengaliDigits()}"
  } else {
    val enDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val enMonths =
      arrayOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )
    "${enDays[dayOfWeek - 1]}, $d ${enMonths[m]} $y"
  }
}

data class WeekDayItem(
  val dateKey: String,
  val shortWeekday: String,
  val dayNumber: String,
)

fun weekDaysAround(isoDate: String, language: AppLanguage): List<WeekDayItem> {
  val cal = Calendar.getInstance()
  val parts = isoDate.split("-")
  if (parts.size == 3) {
    val y = parts[0].toIntOrNull()
    val m = parts[1].toIntOrNull()
    val d = parts[2].toIntOrNull()
    if (y != null && m != null && d != null && m in 1..12 && d in 1..31) {
      cal.clear()
      cal.set(y, m - 1, d)
    }
  }
  // Start week on Saturday (Bangladesh school week Sat-Fri)
  val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1..Sat=7
  val offsetToSat = if (dow == Calendar.SATURDAY) 0 else -dow
  cal.add(Calendar.DAY_OF_MONTH, offsetToSat)

  val bnDays = arrayOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
  val enDays = arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

  return (0..6).map {
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH) + 1
    val d = cal.get(Calendar.DAY_OF_MONTH)
    val dIdx = cal.get(Calendar.DAY_OF_WEEK) - 1
    val key = String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    val dayStr = if (language == AppLanguage.BENGALI) d.toString().toBengaliDigits() else d.toString()
    val wdStr = if (language == AppLanguage.BENGALI) bnDays[dIdx] else enDays[dIdx]
    cal.add(Calendar.DAY_OF_MONTH, 1)
    WeekDayItem(dateKey = key, shortWeekday = wdStr, dayNumber = dayStr)
  }
}

fun monthBounds(monthKey: String): Pair<String, String> {
  val parts = monthKey.split("-")
  val cal = Calendar.getInstance()
  val y = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
  val m = (parts.getOrNull(1)?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)).coerceIn(1, 12)
  cal.clear()
  cal.set(y, m - 1, 1)
  val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  val start = String.format(Locale.US, "%04d-%02d-01", y, m)
  val end = String.format(Locale.US, "%04d-%02d-%02d", y, m, maxDay)
  return start to end
}

fun formatIsoDateShortDayAndMonth(isoDate: String, language: AppLanguage): Pair<String, String> {
  val parts = isoDate.split("-")
  if (parts.size != 3) return isoDate to ""
  val m = (parts[1].toIntOrNull() ?: return isoDate to "") - 1
  val d = parts[2].toIntOrNull() ?: return isoDate to ""
  if (m !in 0..11) return isoDate to ""
  return if (language == AppLanguage.BENGALI) {
    val bnShortMonths =
      arrayOf(
        "জানু",
        "ফেব্রু",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টে",
        "অক্টো",
        "নভে",
        "ডিসে",
      )
    d.toString().toBengaliDigits() to bnShortMonths[m]
  } else {
    val enShortMonths =
      arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    d.toString() to enShortMonths[m]
  }
}

fun currentYearNumber(): Int = Calendar.getInstance().get(Calendar.YEAR)

fun buildMonthKey(year: Int, month1to12: Int): String =
  String.format(Locale.US, "%04d-%02d", year, month1to12.coerceIn(1, 12))

fun parseMonthKeyYearAndMonth(monthKey: String): Pair<Int, Int> {
  val parts = monthKey.split("-")
  val fallback = Calendar.getInstance()
  val y = parts.getOrNull(0)?.toIntOrNull() ?: fallback.get(Calendar.YEAR)
  val m = (parts.getOrNull(1)?.toIntOrNull() ?: (fallback.get(Calendar.MONTH) + 1)).coerceIn(1, 12)
  return y to m
}

fun formatMonthNumberName(month1to12: Int, language: AppLanguage): String =
  formatMonthNameOnly(buildMonthKey(2026, month1to12), language)

fun formatNumericSlashDate(isoDate: String, language: AppLanguage): String {
  val parts = isoDate.split("-")
  if (parts.size != 3) return isoDate
  val y = parts[0].toIntOrNull() ?: return isoDate
  val m = parts[1].toIntOrNull() ?: return isoDate
  val d = parts[2].toIntOrNull() ?: return isoDate
  val raw = "$d/$m/$y"
  return if (language == AppLanguage.BENGALI) raw.toBengaliDigits() else raw
}

fun formatTimestampTime(millis: Long, language: AppLanguage): String {
  val fmt = java.text.SimpleDateFormat("h:mm a", Locale.US)
  val raw = fmt.format(java.util.Date(millis))
  return if (language == AppLanguage.BENGALI) raw.toBengaliDigits() else raw
}

fun weekdayHeadersSatToFri(language: AppLanguage): List<String> =
  if (language == AppLanguage.BENGALI) {
    listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র")
  } else {
    listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
  }

/**
 * Returns (leadingEmptyCells, daysInMonth) for a Saturday-first 7-column calendar grid.
 */
fun monthCalendarLeadingBlanksAndDays(monthKey: String): Pair<Int, Int> {
  val (year, month1to12) = parseMonthKeyYearAndMonth(monthKey)
  val cal = Calendar.getInstance()
  cal.clear()
  cal.set(year, month1to12 - 1, 1)
  val dow = cal.get(Calendar.DAY_OF_WEEK) // Sun=1 .. Sat=7
  val leadingBlanks = if (dow == Calendar.SATURDAY) 0 else dow
  val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
  return leadingBlanks to maxDay
}


