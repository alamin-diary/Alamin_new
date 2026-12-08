package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.i18n.AppThemeMode

data class TutorStatusPalette(
  val isDark: Boolean,
  val success: Color,
  val successContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val danger: Color,
  val dangerContainer: Color,
  val duePill: Color,
  val duePillContainer: Color,
  val duePillBorder: Color,
  val blue: Color,
  val blueContainer: Color,
  val purple: Color,
  val purpleContainer: Color,
  val teal: Color,
  val tealContainer: Color,
  val orange: Color,
  val orangeContainer: Color,
)

private fun buildTutorStatusPalette(isDark: Boolean): TutorStatusPalette =
  if (isDark) {
    TutorStatusPalette(
      isDark = true,
      success = SuccessEmeraldDark,
      successContainer = SuccessEmeraldTintDark,
      warning = WarningAmberDark,
      warningContainer = WarningAmberTintDark,
      danger = ErrorDark,
      dangerContainer = ErrorCrimsonTintDark,
      duePill = DuePeachDark,
      duePillContainer = DuePeachTintDark,
      duePillBorder = DuePeachDark.copy(alpha = 0.35f),
      blue = BadgeBlueDark,
      blueContainer = BadgeBlueBgDark,
      purple = BadgePurpleDark,
      purpleContainer = BadgePurpleBgDark,
      teal = BadgeTealDark,
      tealContainer = BadgeTealBgDark,
      orange = BadgeOrangeDark,
      orangeContainer = BadgeOrangeBgDark,
    )
  } else {
    TutorStatusPalette(
      isDark = false,
      success = SuccessEmerald,
      successContainer = SuccessEmeraldTint,
      warning = WarningAmber,
      warningContainer = WarningAmberTint,
      danger = CrimsonError,
      dangerContainer = CrimsonContainer,
      duePill = DuePeach,
      duePillContainer = DuePeachTint,
      duePillBorder = DuePeachBorder.copy(alpha = 0.55f),
      blue = BadgeBlueLight,
      blueContainer = BadgeBlueBgLight,
      purple = BadgePurpleLight,
      purpleContainer = BadgePurpleBgLight,
      teal = BadgeTealLight,
      tealContainer = BadgeTealBgLight,
      orange = BadgeOrangeLight,
      orangeContainer = BadgeOrangeBgLight,
    )
  }

private val LightTutorStatusPalette = buildTutorStatusPalette(isDark = false)
private val DarkTutorStatusPalette = buildTutorStatusPalette(isDark = true)
private val LocalTutorStatusPalette = staticCompositionLocalOf { LightTutorStatusPalette }

@Composable
fun tutorStatusPalette(): TutorStatusPalette = LocalTutorStatusPalette.current

data class KpiCardColors(
  val topColor: Color,
  val bottomColor: Color,
  val borderColor: Color,
  val iconBg: Color,
  val iconTint: Color,
  val valueColor: Color,
)

data class TutorKpiPalette(
  val isDark: Boolean,
  val students: KpiCardColors,
  val collected: KpiCardColors,
  val dueActive: KpiCardColors,
  val dueCleared: KpiCardColors,
  val attendance: KpiCardColors,
)

private fun buildTutorKpiPalette(isDark: Boolean): TutorKpiPalette =
  if (isDark) {
    val cleared =
      KpiCardColors(
        topColor = KpiCollectedDarkTop,
        bottomColor = KpiCollectedDarkBottom,
        borderColor = KpiCollectedDarkBorder.copy(alpha = 0.45f),
        iconBg = KpiCollectedDarkIconBg,
        iconTint = SuccessEmeraldDark,
        valueColor = SuccessEmeraldDark,
      )
    TutorKpiPalette(
      isDark = true,
      students =
        KpiCardColors(
          topColor = KpiStudentsDarkTop,
          bottomColor = KpiStudentsDarkBottom,
          borderColor = KpiStudentsDarkBorder.copy(alpha = 0.42f),
          iconBg = KpiStudentsDarkIconBg,
          iconTint = SkyIndigoDark,
          valueColor = LightInkDark,
        ),
      collected = cleared,
      dueActive =
        KpiCardColors(
          topColor = KpiDueDarkTop,
          bottomColor = KpiDueDarkBottom,
          borderColor = KpiDueDarkBorder.copy(alpha = 0.44f),
          iconBg = KpiDueDarkIconBg,
          iconTint = WarningAmberDark,
          valueColor = WarningAmberDark,
        ),
      dueCleared = cleared,
      attendance =
        KpiCardColors(
          topColor = KpiAttendanceDarkTop,
          bottomColor = KpiAttendanceDarkBottom,
          borderColor = KpiAttendanceDarkBorder.copy(alpha = 0.44f),
          iconBg = KpiAttendanceDarkIconBg,
          iconTint = KpiAttendanceDarkIconTint,
          valueColor = LightInkDark,
        ),
    )
  } else {
    val cleared =
      KpiCardColors(
        topColor = KpiCollectedLightTop,
        bottomColor = KpiCollectedLightBottom,
        borderColor = KpiCollectedDarkBorder.copy(alpha = 0.25f),
        iconBg = KpiCollectedLightIconBg,
        iconTint = SuccessEmerald,
        valueColor = SuccessEmerald,
      )
    TutorKpiPalette(
      isDark = false,
      students =
        KpiCardColors(
          topColor = KpiStudentsLightTop,
          bottomColor = KpiStudentsLightBottom,
          borderColor = KpiStudentsDarkBorder.copy(alpha = 0.24f),
          iconBg = KpiStudentsLightIconBg,
          iconTint = IndigoTertiary,
          valueColor = InkOnBackground,
        ),
      collected = cleared,
      dueActive =
        KpiCardColors(
          topColor = KpiDueLightTop,
          bottomColor = KpiDueLightBottom,
          borderColor = WarningAmber.copy(alpha = 0.26f),
          iconBg = KpiDueLightIconBg,
          iconTint = ScholarAmberSecondary,
          valueColor = ScholarAmberSecondary,
        ),
      dueCleared = cleared,
      attendance =
        KpiCardColors(
          topColor = KpiAttendanceLightTop,
          bottomColor = KpiAttendanceLightBottom,
          borderColor = KpiAttendanceDarkBorder.copy(alpha = 0.24f),
          iconBg = KpiAttendanceLightIconBg,
          iconTint = KpiAttendanceLightIconTint,
          valueColor = InkOnBackground,
        ),
    )
  }

private val LightTutorKpiPalette = buildTutorKpiPalette(isDark = false)
private val DarkTutorKpiPalette = buildTutorKpiPalette(isDark = true)
private val LocalTutorKpiPalette = staticCompositionLocalOf { LightTutorKpiPalette }

@Composable
fun tutorKpiPalette(): TutorKpiPalette = LocalTutorKpiPalette.current

data class StudentSheetPalette(
  val isDark: Boolean,
  val panelBg: Color,
  val titleText: Color,
  val subtitleText: Color,
  val ruleColor: Color,
  val labelText: Color,
  val inputBg: Color,
  val inputBorder: Color,
  val inputFocusBorder: Color,
  val inputText: Color,
  val placeholderText: Color,
  val genderActiveBg: Color,
  val genderActiveBorder: Color,
  val genderActiveText: Color,
  val genderActiveIcon: Color,
  val genderInactiveBg: Color,
  val genderInactiveBorder: Color,
  val genderInactiveText: Color,
  val genderInactiveIcon: Color,
  val moreBg: Color,
  val moreBorder: Color,
  val moreText: Color,
  val moreMuted: Color,
  val actionsDivider: Color,
  val cancelBorder: Color,
  val cancelText: Color,
  val saveBg: Color,
  val saveContent: Color,
  val iconMint: Color,
  val iconTeal: Color,
  val iconLime: Color,
  val iconBlue: Color,
  val iconGreen: Color,
  val iconGold: Color,
  val iconOrange: Color,
  val iconPurple: Color,
  val iconPink: Color,
)

private fun buildStudentSheetPalette(isDark: Boolean): StudentSheetPalette =
  if (isDark) {
    StudentSheetPalette(
      isDark = true,
      panelBg = SheetPanelDark,
      titleText = LightInkDark,
      subtitleText = SheetSubtitleDark,
      ruleColor = SheetRuleDark,
      labelText = LightInkDark,
      inputBg = SheetFieldDark,
      inputBorder = SheetBorderDark,
      inputFocusBorder = SheetFocusBorderDark,
      inputText = LightInkDark,
      placeholderText = SheetPlaceholderDark,
      genderActiveBg = SheetGenderActiveBgDark,
      genderActiveBorder = SheetGenderActiveBorderDark,
      genderActiveText = SheetGenderActiveTextDark,
      genderActiveIcon = SheetGenderActiveIconDark,
      genderInactiveBg = SheetFieldDark,
      genderInactiveBorder = SheetRuleDark,
      genderInactiveText = SheetCancelTextDark,
      genderInactiveIcon = SheetMutedDark,
      moreBg = SheetMoreBgDark,
      moreBorder = SheetMoreBorderDark.copy(alpha = 0.45f),
      moreText = SheetGenderActiveTextDark.copy(alpha = 0.9f),
      moreMuted = SheetMutedDark,
      actionsDivider = SheetActionsDividerDark,
      cancelBorder = SheetCancelBorderDark,
      cancelText = SheetCancelTextDark,
      saveBg = SheetSaveBgDark,
      saveContent = SheetSaveContentDark,
      iconMint = SheetIconMintDark,
      iconTeal = SheetIconTealDark,
      iconLime = SheetIconLimeDark,
      iconBlue = SheetIconBlueDark,
      iconGreen = SheetIconGreenDark,
      iconGold = SheetIconGoldDark,
      iconOrange = SheetIconOrangeDark,
      iconPurple = SheetIconPurpleDark,
      iconPink = SheetIconPinkDark,
    )
  } else {
    StudentSheetPalette(
      isDark = false,
      panelBg = CrispPaperSurface,
      titleText = InkOnBackground,
      subtitleText = MutedInkOnSurfaceVariant,
      ruleColor = SubtleOutlineVariant,
      labelText = InkOnBackground,
      inputBg = SheetFieldLight,
      inputBorder = SheetBorderLight,
      inputFocusBorder = EmeraldPrimary,
      inputText = InkOnBackground,
      placeholderText = MutedInkOnSurfaceVariant.copy(alpha = 0.72f),
      genderActiveBg = SheetGenderActiveBgLight,
      genderActiveBorder = EmeraldPrimary,
      genderActiveText = SheetGenderActiveTextLight,
      genderActiveIcon = EmeraldPrimary,
      genderInactiveBg = SheetFieldLight,
      genderInactiveBorder = SheetBorderLight,
      genderInactiveText = InkOnBackground,
      genderInactiveIcon = MutedInkOnSurfaceVariant,
      moreBg = SheetMoreBgLight,
      moreBorder = SheetMoreBorderLight,
      moreText = InkOnBackground,
      moreMuted = MutedInkOnSurfaceVariant,
      actionsDivider = SubtleOutlineVariant,
      cancelBorder = HairlineOutline,
      cancelText = InkOnBackground,
      saveBg = EmeraldPrimary,
      saveContent = EmeraldOnPrimary,
      iconMint = SheetIconMintLight,
      iconTeal = SheetIconTealLight,
      iconLime = SheetIconLimeLight,
      iconBlue = SheetIconBlueLight,
      iconGreen = SheetIconGreenLight,
      iconGold = SheetIconGoldLight,
      iconOrange = SheetIconOrangeLight,
      iconPurple = SheetIconPurpleLight,
      iconPink = SheetIconPinkLight,
    )
  }

private val LightStudentSheetPalette = buildStudentSheetPalette(isDark = false)
private val DarkStudentSheetPalette = buildStudentSheetPalette(isDark = true)
private val LocalStudentSheetPalette = staticCompositionLocalOf { LightStudentSheetPalette }

@Composable
fun tutorStudentSheetPalette(): StudentSheetPalette = LocalStudentSheetPalette.current

private val DarkColorScheme =
  darkColorScheme(
    primary = MintPrimaryDark,
    onPrimary = OnMintPrimaryDark,
    primaryContainer = MintPrimaryContainerDark,
    onPrimaryContainer = OnMintPrimaryContainerDark,
    secondary = GoldSecondaryDark,
    onSecondary = OnGoldSecondaryDark,
    secondaryContainer = GoldSecondaryContainerDark,
    onSecondaryContainer = OnGoldSecondaryContainerDark,
    tertiary = SkyIndigoDark,
    onTertiary = OnSkyIndigoDark,
    tertiaryContainer = SkyIndigoContainerDark,
    onTertiaryContainer = OnSkyIndigoContainerDark,
    background = ObsidianBackground,
    onBackground = LightInkDark,
    surface = ObsidianSurface,
    onSurface = LightInkDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = MutedInkDark,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = ScholarAmberSecondary,
    onSecondary = ScholarOnSecondary,
    secondaryContainer = ScholarAmberContainer,
    onSecondaryContainer = ScholarOnSecondaryContainer,
    tertiary = IndigoTertiary,
    onTertiary = IndigoOnTertiary,
    tertiaryContainer = IndigoTertiaryContainer,
    onTertiaryContainer = IndigoOnTertiaryContainer,
    background = WarmParchmentBackground,
    onBackground = InkOnBackground,
    surface = CrispPaperSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = MutedInkOnSurfaceVariant,
    outline = HairlineOutline,
    outlineVariant = SubtleOutlineVariant,
    error = CrimsonError,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
  )

val TutorShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun TutorKhataTheme(
  themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val isDark =
    when (themeMode) {
      AppThemeMode.SYSTEM -> isSystemInDarkTheme()
      AppThemeMode.LIGHT -> false
      AppThemeMode.DARK -> true
    }

  val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
  val statusPalette = if (isDark) DarkTutorStatusPalette else LightTutorStatusPalette
  val kpiPalette = if (isDark) DarkTutorKpiPalette else LightTutorKpiPalette
  val sheetPalette = if (isDark) DarkStudentSheetPalette else LightStudentSheetPalette

  CompositionLocalProvider(
    LocalTutorStatusPalette provides statusPalette,
    LocalTutorKpiPalette provides kpiPalette,
    LocalStudentSheetPalette provides sheetPalette,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = TutorShapes,
      content = content,
    )
  }
}
