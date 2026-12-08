package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.AttendanceStatus
import com.example.data.model.Student
import com.example.data.model.UiState
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.AttendanceRepository
import com.example.data.repository.FeeRepository
import com.example.data.repository.NetworkConnectivityMonitor
import com.example.data.repository.PendingSyncTracker
import com.example.data.repository.StudentRepository
import com.example.data.repository.TutorSettingsRepository
import com.example.data.repository.WriteOutcome
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.auth.signOutUser
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.OfflineSyncBanner
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AttendanceReportScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportPeriodMode
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudentEditorDialog
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.TutorKhataTheme
import com.example.ui.viewmodel.AttendanceViewModel
import com.example.ui.viewmodel.FeeViewModel
import com.example.ui.viewmodel.StudentViewModel
import com.example.ui.viewmodel.TutorSettingsViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_STUDENTS = "students"
const val ROUTE_FEES = "fees"
const val ROUTE_ATTENDANCE = "attendance"
const val ROUTE_ATTENDANCE_REPORT = "attendance_report"
const val ROUTE_PROFILE = "profile"
const val ROUTE_SETTINGS = "settings"

private data class BottomTabItem(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun TutorKhataApp() {
  val context = LocalContext.current
  val prefsRepo = remember(context) { AppPreferencesRepository(context) }
  val scope = rememberCoroutineScope()

  val initialTheme = remember(prefsRepo) { prefsRepo.currentThemeModeSync() }
  val initialLang = remember(prefsRepo) { prefsRepo.currentLanguageSync() }
  val themeMode by prefsRepo.themeModeFlow.collectAsStateWithLifecycle(initialValue = initialTheme)
  val language by prefsRepo.languageFlow.collectAsStateWithLifecycle(initialValue = initialLang)
  val strings = remember(language) { stringsFor(language) }

  val authFlow = remember { Firebase.auth.authStateFlow() }
  val activeUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  CompositionLocalProvider(LocalStrings provides strings) {
    TutorKhataTheme(themeMode = themeMode) {
      if (activeUser == null) {
        AuthScreen(
          currentLanguage = language,
          onLanguageChange = { newLang -> scope.launch { prefsRepo.setLanguage(newLang) } },
          onAuthSuccess = {},
        )
      } else {
        val signedInUser = checkNotNull(activeUser)
        key(signedInUser.uid) {
          AuthenticatedTutorShell(
            user = signedInUser,
            prefsRepo = prefsRepo,
            themeMode = themeMode,
            language = language,
            onThemeModeChange = { mode -> scope.launch { prefsRepo.setThemeMode(mode) } },
            onLanguageChange = { lang -> scope.launch { prefsRepo.setLanguage(lang) } },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedTutorShell(
  user: FirebaseUser,
  prefsRepo: AppPreferencesRepository,
  themeMode: AppThemeMode,
  language: AppLanguage,
  onThemeModeChange: (AppThemeMode) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
) {
  val strings = LocalStrings.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val pendingSyncTracker = remember(user.uid) { PendingSyncTracker() }
  val isOnline by
    remember(context) { NetworkConnectivityMonitor.observeIsOnline(context) }
      .collectAsStateWithLifecycle(initialValue = NetworkConnectivityMonitor.isOnline(context))
  val hasPendingWrites by pendingSyncTracker.hasPendingWrites.collectAsStateWithLifecycle()
  val isOnlineCheck: () -> Boolean = remember(context) {
    { NetworkConnectivityMonitor.isOnline(context.applicationContext) }
  }

  val sharedDb = remember(context) {
    val databaseId = context.applicationContext.getString(R.string.firestore_database_id)
    FirebaseFirestore.getInstance(databaseId)
  }

  val settingsViewModel: TutorSettingsViewModel =
    viewModel(
      key = user.uid,
      factory =
        viewModelFactory {
          initializer {
            TutorSettingsViewModel(
              repository =
                TutorSettingsRepository(
                  db = sharedDb,
                  pendingSyncTracker = pendingSyncTracker,
                  isOnlineProvider = isOnlineCheck,
                ),
              currentUserId = user.uid,
            )
          }
        },
    )

  val studentViewModel: StudentViewModel =
    viewModel(
      key = "${user.uid}_students",
      factory =
        viewModelFactory {
          initializer {
            val studentRepo =
              StudentRepository(
                db = sharedDb,
                pendingSyncTracker = pendingSyncTracker,
                isOnlineProvider = isOnlineCheck,
              )
            val feeRepo =
              FeeRepository(
                db = sharedDb,
                pendingSyncTracker = pendingSyncTracker,
                isOnlineProvider = isOnlineCheck,
              )
            val attendanceRepo =
              AttendanceRepository(
                db = sharedDb,
                pendingSyncTracker = pendingSyncTracker,
                isOnlineProvider = isOnlineCheck,
              )
            StudentViewModel(
              repository = studentRepo,
              feeRepository = feeRepo,
              attendanceRepository = attendanceRepo,
              currentUserId = user.uid,
            )
          }
        },
    )

  val feeViewModel: FeeViewModel =
    viewModel(
      key = "${user.uid}_fees",
      factory =
        viewModelFactory {
          initializer {
            FeeViewModel(
              feeRepository =
                FeeRepository(
                  db = sharedDb,
                  pendingSyncTracker = pendingSyncTracker,
                  isOnlineProvider = isOnlineCheck,
                ),
              studentRepository =
                StudentRepository(
                  db = sharedDb,
                  pendingSyncTracker = pendingSyncTracker,
                  isOnlineProvider = isOnlineCheck,
                ),
              currentUserId = user.uid,
              sharedStudentsState = studentViewModel.studentsState,
            )
          }
        },
    )

  val attendanceViewModel: AttendanceViewModel =
    viewModel(
      key = "${user.uid}_attendance",
      factory =
        viewModelFactory {
          initializer {
            AttendanceViewModel(
              attendanceRepository =
                AttendanceRepository(
                  db = sharedDb,
                  pendingSyncTracker = pendingSyncTracker,
                  isOnlineProvider = isOnlineCheck,
                ),
              studentRepository =
                StudentRepository(
                  db = sharedDb,
                  pendingSyncTracker = pendingSyncTracker,
                  isOnlineProvider = isOnlineCheck,
                ),
              currentUserId = user.uid,
              sharedStudentsState = studentViewModel.studentsState,
            )
          }
        },
    )

  val profileState by settingsViewModel.profileState.collectAsStateWithLifecycle()
  val classesState by settingsViewModel.classesState.collectAsStateWithLifecycle()

  val allStudentsState by studentViewModel.studentsState.collectAsStateWithLifecycle()
  val studentSearchQuery by studentViewModel.searchQuery.collectAsStateWithLifecycle()
  val isStudentSaving by studentViewModel.isSaving.collectAsStateWithLifecycle()

  val attendanceSearchQuery by attendanceViewModel.searchQuery.collectAsStateWithLifecycle()

  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val navRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

  val tabs =
    remember(strings) {
      listOf(
        BottomTabItem(
          route = ROUTE_HOME,
          label = strings.navHome,
          selectedIcon = Icons.Rounded.Home,
          unselectedIcon = Icons.Rounded.Home,
          testTag = "nav_home",
        ),
        BottomTabItem(
          route = ROUTE_STUDENTS,
          label = strings.navStudents,
          selectedIcon = Icons.Rounded.Group,
          unselectedIcon = Icons.Rounded.Group,
          testTag = "nav_students",
        ),
        BottomTabItem(
          route = ROUTE_FEES,
          label = strings.navFees,
          selectedIcon = Icons.Rounded.AccountBalanceWallet,
          unselectedIcon = Icons.Rounded.AccountBalanceWallet,
          testTag = "nav_fees",
        ),
        BottomTabItem(
          route = ROUTE_ATTENDANCE,
          label = strings.navAttendance,
          selectedIcon = Icons.AutoMirrored.Rounded.FactCheck,
          unselectedIcon = Icons.AutoMirrored.Rounded.FactCheck,
          testTag = "nav_attendance",
        ),
      )
    }

  val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
  val isOnSettings = navRoute == ROUTE_SETTINGS
  val isOnProfile = navRoute == ROUTE_PROFILE
  val isOnReport = navRoute == ROUTE_ATTENDANCE_REPORT
  val isOnSubScreen = isOnSettings || isOnProfile || isOnReport
  val currentRoute =
    when {
      isOnProfile -> ROUTE_PROFILE
      isOnSettings -> ROUTE_SETTINGS
      isOnReport -> ROUTE_ATTENDANCE_REPORT
      else -> tabs[pagerState.currentPage].route
    }
  var isStudentSearchVisible by remember { mutableStateOf(false) }
  var isAttendanceSearchVisible by remember { mutableStateOf(false) }
  var showStudentEditorOverlay by remember { mutableStateOf(false) }
  var editingStudentOverlay by remember { mutableStateOf<Student?>(null) }
  val initialPhotoPath = remember(prefsRepo, user.uid) { prefsRepo.currentProfilePhotoPathSync(user.uid) }
  val profilePhotoPath by
    prefsRepo.profilePhotoPathFlow(user.uid).collectAsStateWithLifecycle(initialValue = initialPhotoPath)

  LaunchedEffect(user.uid, user.photoUrl) {
    prefsRepo.importGoogleProfilePhotoIfNeeded(user.uid, user.photoUrl?.toString())
  }

  val systemDark = isSystemInDarkTheme()
  val isDarkTheme =
    when (themeMode) {
      AppThemeMode.SYSTEM -> systemDark
      AppThemeMode.LIGHT -> false
      AppThemeMode.DARK -> true
    }
  val view = LocalView.current
  if (!view.isInEditMode) {
    LaunchedEffect(isDarkTheme, currentRoute, showStudentEditorOverlay) {
      val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
      WindowCompat.getInsetsController(window, view).apply {
        isAppearanceLightStatusBars =
          !isDarkTheme && (currentRoute != ROUTE_HOME || showStudentEditorOverlay)
        isAppearanceLightNavigationBars = !isDarkTheme
      }
    }
  }

  val profile = (profileState as? UiState.Success)?.data
  val teacherDisplayName =
    profile?.teacherName?.takeIf { it.isNotBlank() }
      ?: user.displayName?.takeIf { it.isNotBlank() }
      ?: strings.defaultTutorTitle

  val classList = (classesState as? UiState.Success)?.data ?: emptyList()
  val isStudentsLoaded = allStudentsState is UiState.Success
  val totalStudentsCount = (allStudentsState as? UiState.Success)?.data?.size ?: 0
  val hasAnyStudentsOrLoading = !isStudentsLoaded || totalStudentsCount > 0
  val openAddStudentOverlay: () -> Unit = {
    editingStudentOverlay = null
    showStudentEditorOverlay = true
  }
  val instituteName = profile?.instituteName?.takeIf { it.isNotBlank() }

  val navigateToTab: (String) -> Unit = { route ->
    val targetIndex = tabs.indexOfFirst { it.route == route }.coerceAtLeast(0)
    if (isOnSubScreen) {
      navController.popBackStack(ROUTE_HOME, inclusive = false)
    }
    scope.launch {
      pagerState.scrollToPage(targetIndex)
    }
  }

  val navigateToProfile: () -> Unit = {
    if (!isOnProfile) {
      navController.navigate(ROUTE_PROFILE) { launchSingleTop = true }
    }
  }

  val navigateToSettings: () -> Unit = {
    if (!isOnSettings) {
      navController.navigate(ROUTE_SETTINGS) { launchSingleTop = true }
    }
  }

  val navigateToAttendanceReport: () -> Unit = {
    if (!isOnReport) {
      navController.navigate(ROUTE_ATTENDANCE_REPORT) { launchSingleTop = true }
    }
  }

  val handleSignOut: () -> Unit = {
    pendingSyncTracker.clearAll()
    val credentialManager = CredentialManager.create(context)
    signOutUser(credentialManager = credentialManager, scope = scope)
  }

  val saveFeedbackMessage: (Result<WriteOutcome>, String) -> String = { res, onlineMsg ->
    res.fold(
      onSuccess = { outcome ->
        if (outcome == WriteOutcome.QUEUED_OFFLINE) strings.savedOfflineSyncPendingMessage
        else onlineMsg
      },
      onFailure = { it.localizedMessage ?: "Error" },
    )
  }

  val deleteFeedbackMessage: (Result<WriteOutcome>, String) -> String = { res, onlineMsg ->
    res.fold(
      onSuccess = { outcome ->
        if (outcome == WriteOutcome.QUEUED_OFFLINE) strings.deletedOfflineSyncPendingMessage
        else onlineMsg
      },
      onFailure = { it.localizedMessage ?: "Error" },
    )
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    NavHost(
      navController = navController,
      startDestination = ROUTE_HOME,
      enterTransition = {
        slideInHorizontally(animationSpec = tween(180)) { it / 12 } +
          fadeIn(animationSpec = tween(150))
      },
      exitTransition = { fadeOut(animationSpec = tween(120)) },
      popEnterTransition = { fadeIn(animationSpec = tween(140)) },
      popExitTransition = {
        slideOutHorizontally(animationSpec = tween(160)) { it / 12 } +
          fadeOut(animationSpec = tween(120))
      },
      modifier = Modifier.fillMaxSize(),
    ) {
      composable(ROUTE_HOME) {
        val currentTabRoute = tabs[pagerState.currentPage].route
        BackHandler(enabled = pagerState.currentPage != 0) {
          scope.launch { pagerState.scrollToPage(0) }
        }
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.navigationBars,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          topBar = {
            if (currentTabRoute != ROUTE_HOME) {
              val topTitle =
                when (currentTabRoute) {
                  ROUTE_STUDENTS -> strings.navStudents
                  ROUTE_FEES -> strings.navFees
                  ROUTE_ATTENDANCE -> strings.navAttendance
                  else -> strings.appName
                }

              TopAppBar(
                colors =
                  TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                  ),
                title = {
                  when (currentTabRoute) {
                    ROUTE_STUDENTS -> {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                          text = topTitle,
                          style = MaterialTheme.typography.headlineSmall,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        if (totalStudentsCount > 0) {
                          Spacer(modifier = Modifier.width(8.dp))
                          Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50),
                          ) {
                            Text(
                              text = formatNumber(totalStudentsCount.toLong(), strings.language),
                              style = MaterialTheme.typography.labelMedium,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onPrimaryContainer,
                              modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            )
                          }
                        }
                      }
                    }
                    else -> {
                      Text(
                        text = topTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                },
                actions = {
                  if (currentTabRoute == ROUTE_STUDENTS) {
                    IconButton(
                      onClick = {
                        if (isStudentSearchVisible && studentSearchQuery.isNotEmpty()) {
                          studentViewModel.setSearchQuery("")
                        } else {
                          isStudentSearchVisible = !isStudentSearchVisible
                        }
                      },
                      modifier =
                        Modifier.minimumInteractiveComponentSize().testTag("students_search_toggle"),
                    ) {
                      Icon(
                        imageVector =
                          if (isStudentSearchVisible || studentSearchQuery.isNotEmpty())
                            Icons.Rounded.Close
                          else Icons.Rounded.Search,
                        contentDescription = strings.studentSearchPlaceholder,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  } else if (currentTabRoute == ROUTE_ATTENDANCE) {
                    IconButton(
                      onClick = {
                        if (isAttendanceSearchVisible && attendanceSearchQuery.isNotEmpty()) {
                          attendanceViewModel.setSearchQuery("")
                        } else {
                          isAttendanceSearchVisible = !isAttendanceSearchVisible
                        }
                      },
                      modifier =
                        Modifier.minimumInteractiveComponentSize().testTag("attendance_search_toggle"),
                    ) {
                      Icon(
                        imageVector =
                          if (isAttendanceSearchVisible || attendanceSearchQuery.isNotEmpty())
                            Icons.Rounded.Close
                          else Icons.Rounded.Search,
                        contentDescription = strings.attendanceSearchToggleDesc,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = navigateToProfile)
                        .semantics { contentDescription = strings.profileTitle }
                        .testTag("top_avatar_settings_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    AvatarInitialsBadge(
                      name = teacherDisplayName,
                      size = 36.dp,
                      cornerRadius = 18.dp,
                      photoPath = profilePhotoPath,
                    )
                  }
                },
              )
            }
          },
          bottomBar = {
            if (!useNavRail) {
              Column {
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                )
                NavigationBar(
                  containerColor = MaterialTheme.colorScheme.surface,
                  tonalElevation = 0.dp,
                ) {
                  tabs.forEach { tab ->
                    val selected = currentTabRoute == tab.route
                    NavigationBarItem(
                      selected = selected,
                      onClick = { navigateToTab(tab.route) },
                      icon = {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      },
                      label = {
                        Text(
                          text = tab.label,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                      },
                      colors =
                        NavigationBarItemDefaults.colors(
                          selectedIconColor = MaterialTheme.colorScheme.primary,
                          selectedTextColor = MaterialTheme.colorScheme.primary,
                          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                      modifier = Modifier.testTag(tab.testTag),
                    )
                  }
                }
              }
            }
          },
        ) { innerPadding ->
          Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            OfflineSyncBanner(
              isOnline = isOnline,
              hasPendingWrites = hasPendingWrites,
              modifier =
                if (currentTabRoute == ROUTE_HOME) Modifier.statusBarsPadding() else Modifier,
            )
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (useNavRail) {
              NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxHeight(),
              ) {
                Spacer(modifier = Modifier.weight(1f))
                tabs.forEach { tab ->
                  val selected = currentTabRoute == tab.route
                  NavigationRailItem(
                    selected = selected,
                    onClick = { navigateToTab(tab.route) },
                    icon = {
                      Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label, maxLines = 1) },
                    modifier = Modifier.testTag("${tab.testTag}_rail"),
                  )
                }
                Spacer(modifier = Modifier.weight(1f))
              }
            }

            HorizontalPager(
              state = pagerState,
              beyondViewportPageCount = 1,
              modifier = Modifier.weight(1f).fillMaxHeight(),
            ) { page ->
              when (page) {
                0 -> {
                  val currentMonthFeeOverviewState by
                    feeViewModel.currentMonthDashboardOverview.collectAsStateWithLifecycle()
                  val todayAttendanceOverviewState by
                    attendanceViewModel.todayDashboardOverview.collectAsStateWithLifecycle()
                  val isFeeSaving by feeViewModel.isSaving.collectAsStateWithLifecycle()
                  val currentMonthFeeOverview =
                    (currentMonthFeeOverviewState as? UiState.Success)?.data
                  val todayAttendanceOverview =
                    (todayAttendanceOverviewState as? UiState.Success)?.data

                  HomeScreen(
                    teacherDisplayName = teacherDisplayName,
                    profilePhotoPath = profilePhotoPath,
                    themeMode = themeMode,
                    language = language,
                    classesState = classesState,
                    totalStudentsCount = totalStudentsCount,
                    currentMonthFeeOverview = currentMonthFeeOverview,
                    todayPresentCount = todayAttendanceOverview?.presentCount ?: 0,
                    todayAbsentCount = todayAttendanceOverview?.absentCount ?: 0,
                    todayUnmarkedCount = todayAttendanceOverview?.unmarkedCount ?: totalStudentsCount,
                    isFeeSaving = isFeeSaving,
                    onThemeModeChange = onThemeModeChange,
                    onLanguageChange = onLanguageChange,
                    onOpenProfile = navigateToProfile,
                    onOpenSettings = navigateToSettings,
                    onSearchStudents = {
                      isStudentSearchVisible = true
                      navigateToTab(ROUTE_STUDENTS)
                    },
                    onSignOut = handleSignOut,
                    onNavigateToStudents = { navigateToTab(ROUTE_STUDENTS) },
                    onNavigateToFees = { navigateToTab(ROUTE_FEES) },
                    onNavigateToAttendance = { navigateToTab(ROUTE_ATTENDANCE) },
                    onQuickRecordPayment = { student, monthKey, amountPaid, paymentDate, paymentMethod, notes, onDone ->
                      feeViewModel.recordPayment(
                        student = student,
                        monthKey = monthKey,
                        amountPaid = amountPaid,
                        paymentDate = paymentDate,
                        paymentMethod = paymentMethod,
                        notes = notes,
                      ) { res ->
                        if (res.isSuccess) onDone()
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            saveFeedbackMessage(res, strings.paymentRecordedMessage)
                          )
                        }
                      }
                    },
                    isStudentsLoaded = isStudentsLoaded,
                    onAddStudentClick = openAddStudentOverlay,
                  )
                }
                1 -> {
                  val filteredStudentsState by
                    studentViewModel.filteredStudentsState.collectAsStateWithLifecycle()
                  val selectedClassFilter by
                    studentViewModel.selectedClassFilter.collectAsStateWithLifecycle()
                  val studentSortMode by studentViewModel.sortMode.collectAsStateWithLifecycle()
                  val selectedStudentHistoryState by
                    studentViewModel.selectedStudentHistory.collectAsStateWithLifecycle()
                  val currentMonthFeeOverviewState by
                    feeViewModel.currentMonthDashboardOverview.collectAsStateWithLifecycle()
                  val currentMonthFeeOverview =
                    (currentMonthFeeOverviewState as? UiState.Success)?.data

                  StudentsScreen(
                    allStudentsState = allStudentsState,
                    filteredStudentsState = filteredStudentsState,
                    classes = classList,
                    currentMonthFeeOverview = currentMonthFeeOverview,
                    searchQuery = studentSearchQuery,
                    selectedClassFilter = selectedClassFilter,
                    sortMode = studentSortMode,
                    isSearchVisible = isStudentSearchVisible,
                    selectedStudentHistoryState = selectedStudentHistoryState,
                    onSearchQueryChange = studentViewModel::setSearchQuery,
                    onCloseSearch = {
                      studentViewModel.setSearchQuery("")
                      isStudentSearchVisible = false
                    },
                    onClassFilterChange = studentViewModel::setClassFilter,
                    onSortModeChange = studentViewModel::setSortMode,
                    onSelectStudentForProfile = studentViewModel::selectStudentForProfile,
                    onClearFilters = studentViewModel::clearFilters,
                    isSaving = isStudentSaving,
                    onAddStudent = { roll, classId, className, name, gender, subject, fatherName, motherName, phone, fee, startDate, notes, photoBase64, onDone ->
                      studentViewModel.addStudent(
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
                      ) { res ->
                        if (res.isSuccess) onDone()
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            saveFeedbackMessage(res, strings.studentAddedMessage)
                          )
                        }
                      }
                    },
                    onUpdateStudent = { studentId, roll, classId, className, name, gender, subject, fatherName, motherName, phone, fee, startDate, notes, photoBase64, active, onDone ->
                      studentViewModel.updateStudent(
                        studentId,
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
                        active,
                      ) { res ->
                        if (res.isSuccess) onDone()
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            saveFeedbackMessage(res, strings.studentUpdatedMessage)
                          )
                        }
                      }
                    },
                    onDeleteStudent = { studentId ->
                      studentViewModel.deleteStudent(studentId) { res ->
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            deleteFeedbackMessage(res, strings.studentDeletedMessage)
                          )
                        }
                      }
                    },
                    onOpenStudentEditor = { target ->
                      editingStudentOverlay = target
                      showStudentEditorOverlay = true
                    },
                  )
                }
                2 -> {
                  val feeSelectedMonthKey by
                    feeViewModel.selectedMonthKey.collectAsStateWithLifecycle()
                  val feeOverviewState by
                    feeViewModel.selectedMonthOverview.collectAsStateWithLifecycle()
                  val feeStatusFilter by feeViewModel.statusFilter.collectAsStateWithLifecycle()
                  val feeClassFilter by feeViewModel.classFilter.collectAsStateWithLifecycle()
                  val isFeeSaving by feeViewModel.isSaving.collectAsStateWithLifecycle()

                  FeesScreen(
                    selectedMonthKey = feeSelectedMonthKey,
                    overviewState = feeOverviewState,
                    classes = classList,
                    statusFilter = feeStatusFilter,
                    classFilter = feeClassFilter,
                    teacherName = teacherDisplayName,
                    instituteName = instituteName,
                    isSaving = isFeeSaving,
                    onPreviousMonth = feeViewModel::goToPreviousMonth,
                    onNextMonth = feeViewModel::goToNextMonth,
                    onStatusFilterChange = feeViewModel::setStatusFilter,
                    onClassFilterChange = feeViewModel::setClassFilter,
                    onRecordPayment = { student, monthKey, amountPaid, paymentDate, paymentMethod, notes, onDone ->
                      feeViewModel.recordPayment(
                        student = student,
                        monthKey = monthKey,
                        amountPaid = amountPaid,
                        paymentDate = paymentDate,
                        paymentMethod = paymentMethod,
                        notes = notes,
                      ) { res ->
                        if (res.isSuccess) onDone()
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            saveFeedbackMessage(res, strings.paymentRecordedMessage)
                          )
                        }
                      }
                    },
                    onDeletePayment = { paymentId ->
                      feeViewModel.deletePayment(paymentId) { res ->
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            deleteFeedbackMessage(res, strings.paymentDeletedMessage)
                          )
                        }
                      }
                    },
                    hasAnyStudents = hasAnyStudentsOrLoading,
                    onAddStudentClick = openAddStudentOverlay,
                  )
                }
                else -> {
                  val attendanceSelectedDateKey by
                    attendanceViewModel.selectedDateKey.collectAsStateWithLifecycle()
                  val attendanceOverviewState by
                    attendanceViewModel.selectedDateOverview.collectAsStateWithLifecycle()
                  val attendanceRecordedDatesInWeek by
                    attendanceViewModel.recordedDatesInWeek.collectAsStateWithLifecycle()
                  val attendanceClassFilter by
                    attendanceViewModel.classFilter.collectAsStateWithLifecycle()
                  val attendanceStatusFilter by
                    attendanceViewModel.statusFilter.collectAsStateWithLifecycle()
                  val isAttendanceSaving by
                    attendanceViewModel.isSaving.collectAsStateWithLifecycle()

                  AttendanceScreen(
                    selectedDateKey = attendanceSelectedDateKey,
                    overviewState = attendanceOverviewState,
                    recordedDatesInWeek = attendanceRecordedDatesInWeek,
                    classes = classList,
                    classFilter = attendanceClassFilter,
                    statusFilter = attendanceStatusFilter,
                    searchQuery = attendanceSearchQuery,
                    isSearchVisible = isAttendanceSearchVisible,
                    isSaving = isAttendanceSaving,
                    onPreviousDay = attendanceViewModel::goToPreviousDay,
                    onNextDay = attendanceViewModel::goToNextDay,
                    onSelectDate = attendanceViewModel::setDateKey,
                    onJumpToToday = attendanceViewModel::goToToday,
                    onClassFilterChange = attendanceViewModel::setClassFilter,
                    onStatusFilterChange = attendanceViewModel::setStatusFilter,
                    onSearchQueryChange = attendanceViewModel::setSearchQuery,
                    onCloseSearch = {
                      attendanceViewModel.setSearchQuery("")
                      isAttendanceSearchVisible = false
                    },
                    onToggleAttendance = { item, status ->
                      attendanceViewModel.toggleStudentAttendance(item, status) { res ->
                        res.onFailure { err ->
                          scope.launch {
                            snackbarHostState.showSnackbar(err.localizedMessage ?: "Error")
                          }
                        }
                      }
                    },
                    onSaveNote = { item, status, notes, onDone ->
                      attendanceViewModel.saveAttendanceWithNote(item, status, notes) { res ->
                        if (res.isSuccess) onDone()
                        scope.launch {
                          snackbarHostState.showSnackbar(
                            saveFeedbackMessage(res, strings.attendanceNoteSavedMsg)
                          )
                        }
                      }
                    },
                    onMarkAllVisible = { students, status ->
                      attendanceViewModel.markAllVisible(students, status) { res ->
                        scope.launch {
                          val onlineMsg =
                            if (status == AttendanceStatus.PRESENT) {
                              strings.attendanceMarkedAllPresentMsg
                            } else {
                              strings.attendanceMarkedAllAbsentMsg
                            }
                          snackbarHostState.showSnackbar(saveFeedbackMessage(res, onlineMsg))
                        }
                      }
                    },
                    onOpenReport = navigateToAttendanceReport,
                    hasAnyStudents = hasAnyStudentsOrLoading,
                    onAddStudentClick = openAddStudentOverlay,
                  )
                }
              }
            }
          }
          }
        }
      }
      composable(ROUTE_ATTENDANCE_REPORT) {
        BackHandler { navController.popBackStack() }
        var activePeriod by remember { mutableStateOf(ReportPeriodMode.MONTHLY) }
        val attendanceSelectedDateKey by
          attendanceViewModel.selectedDateKey.collectAsStateWithLifecycle()
        val attendanceOverviewState by
          attendanceViewModel.selectedDateOverview.collectAsStateWithLifecycle()
        val attendanceClassFilter by
          attendanceViewModel.classFilter.collectAsStateWithLifecycle()
        val attendanceSelectedMonthKey by
          attendanceViewModel.selectedMonthKey.collectAsStateWithLifecycle()
        val attendanceMonthlyOverviewState by
          attendanceViewModel.selectedMonthOverview.collectAsStateWithLifecycle()
        val attendanceSelectedYear by
          attendanceViewModel.selectedYear.collectAsStateWithLifecycle()
        val attendanceYearlyOverviewState by
          if (activePeriod == ReportPeriodMode.YEARLY) {
            attendanceViewModel.selectedYearOverview.collectAsStateWithLifecycle()
          } else {
            remember { mutableStateOf(UiState.Loading) }
          }

        AttendanceReportScreen(
          selectedDateKey = attendanceSelectedDateKey,
          dailyOverviewState = attendanceOverviewState,
          selectedMonthKey = attendanceSelectedMonthKey,
          monthlyOverviewState = attendanceMonthlyOverviewState,
          selectedYear = attendanceSelectedYear,
          yearlyOverviewState = attendanceYearlyOverviewState,
          classes = classList,
          classFilter = attendanceClassFilter,
          teacherName = teacherDisplayName,
          instituteName = instituteName,
          onBack = { navController.popBackStack() },
          onSelectDate = attendanceViewModel::setDateKey,
          onSelectMonth = attendanceViewModel::setReportMonth,
          onSelectMonthKey = attendanceViewModel::setReportMonthKey,
          onSelectYear = attendanceViewModel::setReportYear,
          onClassFilterChange = attendanceViewModel::setClassFilter,
          onPeriodModeChange = { activePeriod = it },
        )
      }
      composable(ROUTE_PROFILE) {
        BackHandler { navController.popBackStack() }
        val profileSnackbarState = remember { SnackbarHostState() }
        val isSaving by settingsViewModel.isSaving.collectAsStateWithLifecycle()
        val currentMonthFeeOverviewState by
          feeViewModel.currentMonthDashboardOverview.collectAsStateWithLifecycle()
        val currentMonthFeeOverview =
          (currentMonthFeeOverviewState as? UiState.Success)?.data
        ProfileScreen(
          modifier = Modifier.fillMaxSize(),
          profileState = profileState,
          classesState = classesState,
          totalStudentsCount = totalStudentsCount,
          currentMonthCollected = currentMonthFeeOverview?.totalCollected ?: 0L,
          isSaving = isSaving,
          userEmail = user.email,
          fallbackDisplayName = user.displayName,
          profilePhotoPath = profilePhotoPath,
          onSelectProfilePhoto = { uri ->
            scope.launch {
              val res = prefsRepo.saveProfilePhoto(user.uid, uri)
              profileSnackbarState.showSnackbar(
                if (res.isSuccess) strings.photoUpdatedMessage
                else strings.photoPickErrorMessage
              )
            }
          },
          onRemoveProfilePhoto = {
            scope.launch {
              prefsRepo.removeProfilePhoto(user.uid)
              profileSnackbarState.showSnackbar(strings.photoRemovedMessage)
            }
          },
          onSaveProfile = { name, qualification, institute, phone, subjects, onDone ->
            settingsViewModel.saveTeacherProfile(
              teacherName = name,
              qualification = qualification,
              instituteName = institute,
              phone = phone,
              subjectSpecialty = subjects,
            ) { res ->
              if (res.isSuccess) onDone()
              scope.launch {
                profileSnackbarState.showSnackbar(
                  saveFeedbackMessage(res, strings.profileSavedMessage)
                )
              }
            }
          },
          onAddClass = { name, fee ->
            settingsViewModel.addClass(name, fee, classList.size) { res ->
              scope.launch {
                profileSnackbarState.showSnackbar(
                  saveFeedbackMessage(res, strings.classAddedMessage)
                )
              }
            }
          },
          onUpdateClass = { classId, name, fee, sortOrder ->
            settingsViewModel.updateClass(classId, name, fee, sortOrder) { res ->
              scope.launch {
                profileSnackbarState.showSnackbar(
                  saveFeedbackMessage(res, strings.classUpdatedMessage)
                )
              }
            }
          },
          onDeleteClass = { classId ->
            settingsViewModel.deleteClass(classId) { res ->
              scope.launch {
                profileSnackbarState.showSnackbar(
                  deleteFeedbackMessage(res, strings.classDeletedMessage)
                )
              }
            }
          },
          onAddPresetClasses = {
            settingsViewModel.addPresetClasses(classList.size) { res ->
              scope.launch {
                profileSnackbarState.showSnackbar(
                  saveFeedbackMessage(res, strings.presetClassesAddedMessage)
                )
              }
            }
          },
          onSignOut = handleSignOut,
          onBack = { navController.popBackStack() },
          isOnline = isOnline,
          hasPendingWrites = hasPendingWrites,
          snackbarHostState = profileSnackbarState,
        )
      }
      composable(ROUTE_SETTINGS) {
        BackHandler { navController.popBackStack() }
        Scaffold(
          modifier = Modifier.fillMaxSize(),
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.navigationBars,
          topBar = {
            TopAppBar(
              colors =
                TopAppBarDefaults.topAppBarColors(
                  containerColor = MaterialTheme.colorScheme.background,
                  titleContentColor = MaterialTheme.colorScheme.onBackground,
                ),
              navigationIcon = {
                IconButton(
                  onClick = { navController.popBackStack() },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("settings_back_button"),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = strings.backContentDesc,
                  )
                }
              },
              title = {
                Text(
                  text = strings.settingsTitle,
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              },
            )
          },
        ) { settingsPadding ->
          SettingsScreen(
            modifier = Modifier.fillMaxSize().padding(settingsPadding),
            teacherDisplayName = teacherDisplayName,
            userEmail = user.email,
            profilePhotoPath = profilePhotoPath,
            currentThemeMode = themeMode,
            currentLanguage = language,
            onThemeModeChange = onThemeModeChange,
            onLanguageChange = onLanguageChange,
            onOpenProfile = {
              navController.navigate(ROUTE_PROFILE) {
                launchSingleTop = true
              }
            },
          )
        }
      }
    }

    AnimatedVisibility(
      visible = showStudentEditorOverlay,
      enter = slideInVertically(initialOffsetY = { it / 8 }) + fadeIn(tween(160)),
      exit = slideOutVertically(targetOffsetY = { it / 8 }) + fadeOut(tween(120)),
    ) {
      StudentEditorDialog(
        initialStudent = editingStudentOverlay,
        availableClasses = classList,
        isSaving = isStudentSaving,
        onDismiss = { showStudentEditorOverlay = false },
        onSave = { roll, classId, className, name, gender, subject, fatherName, motherName, phone, fee, startDate, notes, photoBase64 ->
          val current = editingStudentOverlay
          if (current == null) {
            studentViewModel.addStudent(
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
            ) { res ->
              if (res.isSuccess) showStudentEditorOverlay = false
              scope.launch {
                snackbarHostState.showSnackbar(
                  saveFeedbackMessage(res, strings.studentAddedMessage)
                )
              }
            }
          } else {
            studentViewModel.updateStudent(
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
            ) { res ->
              if (res.isSuccess) showStudentEditorOverlay = false
              scope.launch {
                snackbarHostState.showSnackbar(
                  saveFeedbackMessage(res, strings.studentUpdatedMessage)
                )
              }
            }
          }
        },
      )
    }
  }
}
