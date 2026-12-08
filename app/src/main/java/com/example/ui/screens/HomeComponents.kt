package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.StudentFeeStatus
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppThemeMode
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatNumber
import com.example.ui.i18n.formatTodayDayMonth
import com.example.ui.theme.HomeHeroBottomRim
import com.example.ui.theme.HomeHeroGradientEnd
import com.example.ui.theme.HomeHeroGradientMid
import com.example.ui.theme.HomeHeroGradientStart
import com.example.ui.theme.tutorStatusPalette
import com.example.ui.viewmodel.StudentMonthlyFeeSummary

@Composable
internal fun HomeCurvedHeroHeader(
  teacherDisplayName: String,
  profilePhotoPath: String?,
  themeMode: AppThemeMode,
  language: AppLanguage,
  onThemeModeChange: (AppThemeMode) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onOpenProfile: () -> Unit,
  onOpenSettings: () -> Unit,
  onSearchStudents: () -> Unit,
  onSignOut: () -> Unit,
) {
  val strings = LocalStrings.current
  var showOverflowMenu by remember { mutableStateOf(false) }

  val headerShape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(headerShape)
        .background(
          Brush.linearGradient(
            colors = listOf(HomeHeroGradientStart, HomeHeroGradientMid, HomeHeroGradientEnd),
          ),
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Atmospheric emerald curves and soft radial highlight
    Canvas(modifier = Modifier.matchParentSize()) {
      val w = size.width
      val h = size.height

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF34D399).copy(alpha = 0.14f), Color.Transparent),
            center = Offset(w * 0.86f, h * 0.25f),
            radius = w * 0.42f,
          ),
        radius = w * 0.42f,
        center = Offset(w * 0.86f, h * 0.25f),
      )

      val wave1 =
        Path().apply {
          moveTo(0f, h * 0.72f)
          cubicTo(w * 0.28f, h * 0.45f, w * 0.62f, h * 0.96f, w, h * 0.54f)
          lineTo(w, h)
          lineTo(0f, h)
          close()
        }
      drawPath(path = wave1, color = Color.White.copy(alpha = 0.055f))

      val wave2 =
        Path().apply {
          moveTo(w * 0.22f, h)
          cubicTo(w * 0.48f, h * 0.56f, w * 0.78f, h * 0.86f, w, h * 0.36f)
          lineTo(w, h)
          close()
        }
      drawPath(path = wave2, color = Color.White.copy(alpha = 0.04f))

      val cornerRadiusPx = 30.dp.toPx().coerceAtMost(minOf(w, h) * 0.4f)
      val strokeInset = 0.75.dp.toPx()
      val bottomRimPath =
        Path().apply {
          arcTo(
            rect =
              Rect(
                left = strokeInset,
                top = h - 2f * cornerRadiusPx + strokeInset,
                right = 2f * cornerRadiusPx - strokeInset,
                bottom = h - strokeInset,
              ),
            startAngleDegrees = 180f,
            sweepAngleDegrees = -90f,
            forceMoveTo = true,
          )
          lineTo(w - cornerRadiusPx, h - strokeInset)
          arcTo(
            rect =
              Rect(
                left = w - 2f * cornerRadiusPx + strokeInset,
                top = h - 2f * cornerRadiusPx + strokeInset,
                right = w - strokeInset,
                bottom = h - strokeInset,
              ),
            startAngleDegrees = 90f,
            sweepAngleDegrees = -90f,
            forceMoveTo = false,
          )
        }
      drawPath(
        path = bottomRimPath,
        color = HomeHeroBottomRim.copy(alpha = 0.34f),
        style = Stroke(width = 1.4.dp.toPx()),
      )
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 720.dp)
          .statusBarsPadding()
          .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Teacher Profile Avatar with crisp double halo
      Box(
        modifier =
          Modifier.size(58.dp)
            .border(width = 1.5.dp, color = Color.White.copy(alpha = 0.28f), shape = CircleShape)
            .padding(2.dp)
            .border(width = 2.dp, color = Color.White.copy(alpha = 0.92f), shape = CircleShape)
            .padding(2.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onOpenProfile)
            .semantics { contentDescription = strings.profileTitle }
            .testTag("top_avatar_settings_button"),
        contentAlignment = Alignment.Center,
      ) {
        AvatarInitialsBadge(
          name = teacherDisplayName,
          size = 50.dp,
          cornerRadius = 25.dp,
          photoPath = profilePhotoPath,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      // Middle: App Caption + Teacher Name + Translucent Date Pill
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.appName,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Medium,
          color = Color(0xFFC5EFE6),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = teacherDisplayName,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier =
            Modifier.clip(RoundedCornerShape(6.dp))
              .clickable(role = Role.Button, onClick = onOpenProfile),
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
          color = Color.White.copy(alpha = 0.13f),
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
          modifier = Modifier.testTag("home_header_date"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CalendarToday,
              contentDescription = null,
              tint = Color(0xFFD5F5EE),
              modifier = Modifier.size(13.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = formatTodayDayMonth(strings.language),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Medium,
              color = Color.White.copy(alpha = 0.95f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Spacer(modifier = Modifier.width(8.dp))

      // Right Circular Action Buttons (Search + 3-Dot Overflow Menu)
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(42.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.15f))
              .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
              .clickable(role = Role.Button, onClick = onSearchStudents)
              .semantics { contentDescription = strings.homeSearchStudentsDesc }
              .testTag("home_header_search_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = strings.homeSearchStudentsDesc,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }

        Box {
          Box(
            modifier =
              Modifier.size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f))
                .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                .clickable(role = Role.Button) { showOverflowMenu = true }
                .semantics { contentDescription = strings.menuSettings }
                .testTag("home_overflow_menu"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.MoreVert,
              contentDescription = strings.menuSettings,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
          }

          DropdownMenu(
            expanded = showOverflowMenu,
            onDismissRequest = { showOverflowMenu = false },
          ) {
            DropdownMenuItem(
              leadingIcon = {
                Icon(imageVector = Icons.Rounded.Person, contentDescription = null)
              },
              text = { Text(strings.profileTitle) },
              onClick = {
                showOverflowMenu = false
                onOpenProfile()
              },
            )
            DropdownMenuItem(
              leadingIcon = {
                Icon(imageVector = Icons.Rounded.Settings, contentDescription = null)
              },
              text = { Text(strings.menuSettings) },
              onClick = {
                showOverflowMenu = false
                onOpenSettings()
              },
            )
            val nextTheme =
              when (themeMode) {
                AppThemeMode.SYSTEM -> AppThemeMode.DARK
                AppThemeMode.DARK -> AppThemeMode.LIGHT
                AppThemeMode.LIGHT -> AppThemeMode.SYSTEM
              }
            val currentThemeLabel =
              when (themeMode) {
                AppThemeMode.SYSTEM -> strings.themeSystem
                AppThemeMode.LIGHT -> strings.themeLight
                AppThemeMode.DARK -> strings.themeDark
              }
            DropdownMenuItem(
              leadingIcon = {
                Icon(imageVector = Icons.Rounded.Palette, contentDescription = null)
              },
              text = { Text("${strings.themeLabel}: $currentThemeLabel") },
              onClick = {
                showOverflowMenu = false
                onThemeModeChange(nextTheme)
              },
            )
            val nextLang =
              if (language == AppLanguage.BENGALI) AppLanguage.ENGLISH else AppLanguage.BENGALI
            val nextLangLabel =
              if (language == AppLanguage.BENGALI) strings.languageEnglish
              else strings.languageBengali
            DropdownMenuItem(
              leadingIcon = {
                Icon(imageVector = Icons.Rounded.Language, contentDescription = null)
              },
              text = { Text("${strings.languageLabel}: $nextLangLabel") },
              onClick = {
                showOverflowMenu = false
                onLanguageChange(nextLang)
              },
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            DropdownMenuItem(
              leadingIcon = {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Logout,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
              },
              text = {
                Text(text = strings.signOutButton, color = MaterialTheme.colorScheme.error)
              },
              onClick = {
                showOverflowMenu = false
                onSignOut()
              },
            )
          }
        }
      }
    }
  }
}

private val HomeSectionShape = RoundedCornerShape(22.dp)

@Composable
internal fun HomeSectionCard(
  modifier: Modifier = Modifier,
  borderColor: Color? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val status = tutorStatusPalette()
  val border =
    when {
      borderColor != null -> BorderStroke(1.dp, borderColor)
      status.isDark -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
      else -> null
    }
  val colors = CardDefaults.cardColors(containerColor = containerColor)
  val elevation = CardDefaults.cardElevation(defaultElevation = if (status.isDark) 0.dp else 1.5.dp)

  if (onClick != null) {
    Card(
      onClick = onClick,
      shape = HomeSectionShape,
      colors = colors,
      elevation = elevation,
      border = border,
      modifier = modifier.fillMaxWidth(),
      content = content,
    )
  } else {
    Card(
      shape = HomeSectionShape,
      colors = colors,
      elevation = elevation,
      border = border,
      modifier = modifier.fillMaxWidth(),
      content = content,
    )
  }
}

@Composable
internal fun HomeCardHeader(
  icon: ImageVector,
  iconTint: Color,
  iconContainerColor: Color = iconTint.copy(alpha = 0.14f),
  title: String,
  badgeText: String? = null,
  badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
  badgeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      Box(
        modifier =
          Modifier.size(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(iconContainerColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(17.dp),
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f, fill = false),
      )
      if (!badgeText.isNullOrBlank()) {
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
          color = badgeContainerColor,
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = badgeText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = badgeContentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1,
          )
        }
      }
    }

    if (actionLabel != null && onActionClick != null) {
      Spacer(modifier = Modifier.width(6.dp))
      Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
        shape = RoundedCornerShape(50),
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onActionClick),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        ) {
          Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
internal fun PendingDuesCard(
  pendingDues: List<StudentMonthlyFeeSummary>,
  totalStudentsCount: Int,
  onCollectDue: (StudentMonthlyFeeSummary) -> Unit,
) {
  val strings = LocalStrings.current
  val status = tutorStatusPalette()

  if (pendingDues.isEmpty()) {
    if (totalStudentsCount > 0) {
      HomeSectionCard(
        borderColor = status.success.copy(alpha = 0.26f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(status.successContainer)
                .border(1.dp, status.success.copy(alpha = 0.25f), RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = status.success,
              modifier = Modifier.size(22.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.homeAllFeesSettledTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.homeAllFeesSettledDesc,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
    return
  }

  var isExpanded by rememberSaveable { mutableStateOf(false) }
  val totalPendingAmount = remember(pendingDues) { pendingDues.sumOf { it.dueAmount } }
  val chevronRotation by
    animateFloatAsState(
      targetValue = if (isExpanded) 180f else 0f,
      animationSpec = tween(durationMillis = 220),
      label = "pendingDuesChevronRotation",
    )

  HomeSectionCard(
    modifier = Modifier.testTag("home_pending_dues_card"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(role = Role.Button) { isExpanded = !isExpanded }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("home_pending_dues_toggle"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(status.dangerContainer.copy(alpha = if (status.isDark) 0.9f else 0.7f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Payments,
              contentDescription = null,
              tint = status.danger,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = strings.homePendingDuesTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              Spacer(modifier = Modifier.width(7.dp))
              Surface(
                color = status.dangerContainer,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = formatNumber(pendingDues.size.toLong(), strings.language),
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = status.danger,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  maxLines = 1,
                )
              }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "${strings.homePendingDuesTotalPrefix}: ${formatCurrency(totalPendingAmount, strings)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Medium,
              color = status.danger.copy(alpha = 0.92f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
          color =
            MaterialTheme.colorScheme.primary.copy(alpha = if (isExpanded) 0.16f else 0.10f),
          shape = RoundedCornerShape(50),
          border =
            BorderStroke(
              1.dp,
              MaterialTheme.colorScheme.primary.copy(alpha = if (isExpanded) 0.30f else 0.14f),
            ),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
          ) {
            Text(
              text =
                if (isExpanded) strings.homeCollapseListLabel
                else strings.homeExpandListLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp).rotate(chevronRotation),
            )
          }
        }
      }

      AnimatedVisibility(
        visible = isExpanded,
        enter =
          expandVertically(
            animationSpec = tween(durationMillis = 180),
            expandFrom = Alignment.Top,
          ) + fadeIn(animationSpec = tween(durationMillis = 150)),
        exit =
          shrinkVertically(
            animationSpec = tween(durationMillis = 150),
            shrinkTowards = Alignment.Top,
          ) + fadeOut(animationSpec = tween(durationMillis = 120)),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, bottom = 15.dp)
              .testTag("home_pending_dues_drawer_content"),
        ) {
          HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
          )
          Spacer(modifier = Modifier.height(12.dp))

          pendingDues.forEachIndexed { index, summary ->
            if (index > 0) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                modifier = Modifier.padding(vertical = 9.dp),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AvatarInitialsBadge(
                name = summary.student.name,
                size = 40.dp,
                cornerRadius = 20.dp,
                photoBase64 = summary.student.photoBase64,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = summary.student.name,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                val statusLabel =
                  if (summary.status == StudentFeeStatus.PARTIAL) strings.feeStatusPartial
                  else strings.feeStatusDue
                Text(
                  text =
                    "${summary.student.className} • $statusLabel: ${formatCurrency(summary.dueAmount, strings)}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Medium,
                  color = status.danger,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = { onCollectDue(summary) },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                  ),
                modifier = Modifier.height(34.dp).testTag("home_collect_due_${summary.student.id}"),
              ) {
                Text(
                  text = strings.collectFeeButton,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }
    }
  }
}
