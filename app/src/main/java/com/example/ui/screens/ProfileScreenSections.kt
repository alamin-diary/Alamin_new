package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.components.RoundedIconBadge
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatCurrency
import com.example.ui.i18n.formatNumber
import com.example.ui.theme.tutorKpiPalette
import com.example.ui.theme.tutorStatusPalette

@Composable
internal fun TeacherProfileHeroCard(
  displayName: String,
  qualification: String?,
  userEmail: String?,
  profilePhotoPath: String?,
  totalStudentsCount: Int,
  classesCount: Int,
  currentMonthCollected: Long,
  showPhotoMenu: Boolean,
  onDismissPhotoMenu: () -> Unit,
  onPhotoTap: () -> Unit,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val heroPalette = tutorKpiPalette().collected

  ElevatedCard(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier =
      Modifier.fillMaxWidth()
        .border(1.dp, heroPalette.borderColor, RoundedCornerShape(24.dp))
        .testTag("teacher_profile_hero_card"),
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  heroPalette.topColor.copy(alpha = if (statusPalette.isDark) 0.95f else 0.85f),
                  MaterialTheme.colorScheme.surface,
                  MaterialTheme.colorScheme.surface,
                )
            )
          )
          .padding(horizontal = 18.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Avatar with crisp ring & always-accessible camera badge
      Box(contentAlignment = Alignment.Center) {
        Box(
          modifier =
            Modifier.size(96.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surface)
              .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), CircleShape)
              .padding(4.dp)
              .clip(CircleShape)
              .clickable(role = Role.Button, onClick = onPhotoTap)
              .testTag("teacher_photo_button"),
          contentAlignment = Alignment.Center,
        ) {
          AvatarInitialsBadge(
            name = displayName,
            size = 86.dp,
            cornerRadius = 43.dp,
            photoPath = profilePhotoPath,
          )
        }

        Box(
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .offset(x = (-2).dp, y = (-2).dp)
              .size(30.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
              .clickable(role = Role.Button, onClick = onPhotoTap),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoCamera,
            contentDescription = strings.changePhotoOption,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(15.dp),
          )
        }

        DropdownMenu(expanded = showPhotoMenu, onDismissRequest = onDismissPhotoMenu) {
          DropdownMenuItem(
            leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null) },
            text = { Text(strings.changePhotoOption) },
            onClick = {
              onDismissPhotoMenu()
              onPickPhoto()
            },
          )
          DropdownMenuItem(
            leadingIcon = {
              Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            text = { Text(strings.removePhotoOption, color = MaterialTheme.colorScheme.error) },
            onClick = {
              onDismissPhotoMenu()
              onRemovePhoto()
            },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = displayName,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )

      if (!qualification.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
          color = statusPalette.tealContainer,
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.School,
              contentDescription = null,
              tint = statusPalette.teal,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = qualification,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = statusPalette.teal,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      if (!userEmail.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = userEmail,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 3 Sleek Mini Stat Tiles
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        HeroMiniStatTile(
          icon = Icons.Rounded.Groups,
          iconTint = statusPalette.blue,
          iconBg = statusPalette.blueContainer,
          value = formatNumber(totalStudentsCount.toLong(), strings.language),
          label = strings.profileStatsStudents,
          modifier = Modifier.weight(1f),
        )
        HeroMiniStatTile(
          icon = Icons.Rounded.Class,
          iconTint = statusPalette.orange,
          iconBg = statusPalette.orangeContainer,
          value = formatNumber(classesCount.toLong(), strings.language),
          label = strings.profileStatsClasses,
          modifier = Modifier.weight(1f),
        )
        HeroMiniStatTile(
          icon = Icons.Rounded.AccountBalanceWallet,
          iconTint = statusPalette.success,
          iconBg = statusPalette.successContainer,
          value = formatCurrency(currentMonthCollected, strings),
          label = strings.profileStatsCollected,
          valueColor = statusPalette.success,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun HeroMiniStatTile(
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  value: String,
  label: String,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
  modifier: Modifier = Modifier,
) {
  val isDark = tutorStatusPalette().isDark
  Surface(
    color =
      if (isDark) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier = Modifier.size(26.dp).clip(CircleShape).background(iconBg),
        contentAlignment = Alignment.Center,
      ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(14.dp))
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun TeacherProfilePhotoBanner(
  displayName: String,
  profilePhotoPath: String?,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(contentAlignment = Alignment.Center) {
        Box(
          modifier =
            Modifier.size(68.dp)
              .clip(CircleShape)
              .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
              .padding(3.dp)
              .clip(CircleShape)
              .clickable(role = Role.Button, onClick = onPickPhoto)
              .testTag("teacher_photo_button"),
          contentAlignment = Alignment.Center,
        ) {
          AvatarInitialsBadge(
            name = displayName,
            size = 62.dp,
            cornerRadius = 31.dp,
            photoPath = profilePhotoPath,
          )
        }
        Box(
          modifier =
            Modifier.align(Alignment.BottomEnd)
              .size(24.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoCamera,
            contentDescription = strings.changePhotoOption,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = strings.tapPhotoToChangeHint,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
            shape = RoundedCornerShape(50),
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .clickable(role = Role.Button, onClick = onPickPhoto)
                .testTag("change_photo_pill_button"),
          ) {
            Text(
              text = strings.changePhotoOption,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }

          if (profilePhotoPath != null) {
            Surface(
              color = statusPalette.dangerContainer.copy(alpha = 0.78f),
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.clip(RoundedCornerShape(50))
                  .clickable(role = Role.Button, onClick = onRemovePhoto)
                  .testTag("remove_photo_pill_button"),
            ) {
              Text(
                text = strings.removePhotoOption,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = statusPalette.danger,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun TeacherProfileDetailsSection(
  qualification: String?,
  instituteName: String?,
  phone: String?,
  subjectSpecialty: String?,
  onEditClick: () -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RoundedIconBadge(
          icon = Icons.Rounded.Person,
          tint = statusPalette.blue,
          containerColor = statusPalette.blueContainer,
          size = 34.dp,
          iconSize = 18.dp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = strings.profileDetailsTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      ProfileInteractiveDetailRow(
        icon = Icons.Rounded.School,
        iconTint = statusPalette.teal,
        iconBg = statusPalette.tealContainer,
        label = strings.teacherQualificationLabel,
        value = qualification ?: strings.addQualificationPrompt,
        isPrompt = qualification == null,
        onClick = if (qualification == null) onEditClick else null,
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        modifier = Modifier.padding(vertical = 2.dp),
      )
      ProfileInteractiveDetailRow(
        icon = Icons.Rounded.Apartment,
        iconTint = statusPalette.purple,
        iconBg = statusPalette.purpleContainer,
        label = strings.instituteNameLabel,
        value = instituteName ?: strings.addInstitutePrompt,
        isPrompt = instituteName == null,
        onClick = if (instituteName == null) onEditClick else null,
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        modifier = Modifier.padding(vertical = 2.dp),
      )
      ProfileInteractiveDetailRow(
        icon = Icons.Rounded.Phone,
        iconTint = statusPalette.success,
        iconBg = statusPalette.successContainer,
        label = strings.phoneLabel,
        value = phone ?: strings.addPhonePrompt,
        isPrompt = phone == null,
        onClick = if (phone == null) onEditClick else null,
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
        modifier = Modifier.padding(vertical = 2.dp),
      )
      ProfileInteractiveDetailRow(
        icon = Icons.AutoMirrored.Rounded.MenuBook,
        iconTint = statusPalette.orange,
        iconBg = statusPalette.orangeContainer,
        label = strings.subjectSpecialtyLabel,
        value = subjectSpecialty ?: strings.addSubjectsPrompt,
        isPrompt = subjectSpecialty == null,
        onClick = if (subjectSpecialty == null) onEditClick else null,
      )
    }
  }
}

@Composable
private fun ProfileInteractiveDetailRow(
  icon: ImageVector,
  iconTint: Color,
  iconBg: Color,
  label: String,
  value: String,
  isPrompt: Boolean,
  onClick: (() -> Unit)?,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
        .padding(vertical = 8.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RoundedIconBadge(
      icon = icon,
      tint = iconTint,
      containerColor = iconBg,
      size = 34.dp,
      iconSize = 18.dp,
    )
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.SemiBold,
        color = if (isPrompt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    if (isPrompt) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
internal fun TeacherProfileEditFormSection(
  draftName: String,
  onNameChange: (String) -> Unit,
  nameError: String?,
  draftQualification: String,
  onQualificationChange: (String) -> Unit,
  draftInstitute: String,
  onInstituteChange: (String) -> Unit,
  draftPhone: String,
  onPhoneChange: (String) -> Unit,
  draftSubjects: String,
  onSubjectsChange: (String) -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        RoundedIconBadge(
          icon = Icons.Rounded.Person,
          tint = statusPalette.blue,
          containerColor = statusPalette.blueContainer,
          size = 34.dp,
          iconSize = 18.dp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = strings.profileDetailsTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = draftName,
        onValueChange = { onNameChange(it.take(80)) },
        label = { Text(strings.teacherNameLabel) },
        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
        singleLine = true,
        isError = nameError != null,
        supportingText = nameError?.let { err -> { Text(err) } },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("teacher_name_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = draftQualification,
        onValueChange = { onQualificationChange(it.take(100)) },
        label = { Text(strings.teacherQualificationLabel) },
        placeholder = { Text(strings.teacherQualificationPlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("teacher_qualification_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = draftInstitute,
        onValueChange = { onInstituteChange(it.take(100)) },
        label = { Text(strings.instituteNameLabel) },
        placeholder = { Text(strings.teacherInstitutePlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.Apartment, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("institute_name_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = draftPhone,
        onValueChange = { onPhoneChange(it.take(25)) },
        label = { Text(strings.phoneLabel) },
        placeholder = { Text(strings.studentPhonePlaceholder) },
        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("teacher_phone_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = draftSubjects,
        onValueChange = { onSubjectsChange(it.take(100)) },
        label = { Text(strings.subjectSpecialtyLabel) },
        placeholder = { Text(strings.teacherSubjectsPlaceholder) },
        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("teacher_subjects_input"),
      )
    }
  }
}

@Composable
internal fun TeacherClassesSection(
  classesState: UiState<List<TutorClass>>,
  classes: List<TutorClass>,
  isSaving: Boolean,
  onAddClassClick: () -> Unit,
  onAddPresetClasses: () -> Unit,
  onEditClass: (TutorClass) -> Unit,
  onDeleteClass: (TutorClass) -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          RoundedIconBadge(
            icon = Icons.Rounded.Class,
            tint = statusPalette.teal,
            containerColor = statusPalette.tealContainer,
            size = 34.dp,
            iconSize = 18.dp,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = strings.classSetupSection,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (classes.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
              shape = RoundedCornerShape(50),
            ) {
              Text(
                text = formatNumber(classes.size.toLong(), strings.language),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
          shape = RoundedCornerShape(50),
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .clickable(role = Role.Button, onClick = onAddClassClick)
              .testTag("add_class_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = strings.addClassShortButton,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      when (classesState) {
        is UiState.Loading -> {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text(strings.loadingMessage, style = MaterialTheme.typography.bodySmall)
          }
        }
        is UiState.Error -> {
          Text(
            text = classesState.message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
          )
        }
        is UiState.Success -> {
          if (classes.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = strings.noClassesAddedYet,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(50),
                modifier =
                  Modifier.clip(RoundedCornerShape(50))
                    .clickable(enabled = !isSaving, role = Role.Button, onClick = onAddPresetClasses)
                    .testTag("add_preset_classes_button"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = strings.addPresetClassesButton,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          } else {
            Column {
              classes.forEachIndexed { index, tutorClass ->
                if (index > 0) {
                  HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(vertical = 4.dp),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier =
                      Modifier.size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = formatNumber((index + 1).toLong(), strings.language),
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = tutorClass.name,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "${formatCurrency(tutorClass.defaultMonthlyFee, strings)}${strings.perMonthSuffix}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  IconButton(
                    onClick = { onEditClass(tutorClass) },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("edit_class_${tutorClass.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Edit,
                      contentDescription = strings.editContentDesc,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(19.dp),
                    )
                  }
                  IconButton(
                    onClick = { onDeleteClass(tutorClass) },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("delete_class_${tutorClass.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Delete,
                      contentDescription = strings.deleteContentDesc,
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(19.dp),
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

@Composable
internal fun ConnectedAccountCard(
  accountLabel: String,
  onSignOut: () -> Unit,
  cardElevation: Dp,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()

  ElevatedCard(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = cardElevation),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        RoundedIconBadge(
          icon = Icons.Rounded.Person,
          tint = statusPalette.blue,
          containerColor = statusPalette.blueContainer,
          size = 40.dp,
          iconSize = 20.dp,
          cornerRadius = 12.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.signedInAs,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = accountLabel,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedButton(
        onClick = onSignOut,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, statusPalette.danger.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth().height(46.dp).testTag("settings_sign_out_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.Logout,
          contentDescription = null,
          tint = statusPalette.danger,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = strings.signOutButton,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = statusPalette.danger,
        )
      }
    }
  }
}
