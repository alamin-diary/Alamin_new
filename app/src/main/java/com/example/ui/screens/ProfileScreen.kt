package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TeacherProfile
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.ui.components.OfflineSyncBanner
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.theme.tutorStatusPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  profileState: UiState<TeacherProfile?>,
  classesState: UiState<List<TutorClass>>,
  totalStudentsCount: Int,
  currentMonthCollected: Long,
  isSaving: Boolean,
  userEmail: String?,
  fallbackDisplayName: String?,
  profilePhotoPath: String?,
  onSelectProfilePhoto: (Uri) -> Unit,
  onRemoveProfilePhoto: () -> Unit,
  onSaveProfile: (
    name: String,
    qualification: String,
    institute: String,
    phone: String,
    subjects: String,
    onDone: () -> Unit,
  ) -> Unit,
  onAddClass: (name: String, defaultFee: Long) -> Unit,
  onUpdateClass: (classId: String, name: String, defaultFee: Long, sortOrder: Int) -> Unit,
  onDeleteClass: (classId: String) -> Unit,
  onAddPresetClasses: () -> Unit,
  onSignOut: () -> Unit,
  onBack: () -> Unit = {},
  isOnline: Boolean = true,
  hasPendingWrites: Boolean = false,
  snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
  modifier: Modifier = Modifier,
) {
  val strings = LocalStrings.current
  val statusPalette = tutorStatusPalette()
  val cardElevation = if (statusPalette.isDark) 0.dp else 1.5.dp
  val profile = (profileState as? UiState.Success)?.data
  val classes = (classesState as? UiState.Success)?.data ?: emptyList()

  val displayName =
    profile?.teacherName?.takeIf { it.isNotBlank() }
      ?: fallbackDisplayName?.takeIf { it.isNotBlank() }
      ?: strings.defaultTutorTitle
  val qualification = profile?.qualification?.takeIf { it.isNotBlank() }
  val instituteName = profile?.instituteName?.takeIf { it.isNotBlank() }
  val phone = profile?.phone?.takeIf { it.isNotBlank() }
  val subjectSpecialty = profile?.subjectSpecialty?.takeIf { it.isNotBlank() }

  var isEditMode by remember { mutableStateOf(false) }
  var showPhotoMenu by remember { mutableStateOf(false) }
  var showClassDialog by remember { mutableStateOf(false) }
  var editingClass by remember { mutableStateOf<TutorClass?>(null) }
  var deletingClass by remember { mutableStateOf<TutorClass?>(null) }

  val initialDraftName =
    profile?.teacherName?.ifBlank { fallbackDisplayName.orEmpty() } ?: fallbackDisplayName.orEmpty()
  var draftName by remember(isEditMode, initialDraftName) { mutableStateOf(initialDraftName) }
  var draftQualification by remember(isEditMode, profile?.qualification) {
    mutableStateOf(profile?.qualification.orEmpty())
  }
  var draftInstitute by remember(isEditMode, profile?.instituteName) {
    mutableStateOf(profile?.instituteName.orEmpty())
  }
  var draftPhone by remember(isEditMode, profile?.phone) {
    mutableStateOf(profile?.phone.orEmpty())
  }
  var draftSubjects by remember(isEditMode, profile?.subjectSpecialty) {
    mutableStateOf(profile?.subjectSpecialty.orEmpty())
  }
  var nameError by remember(isEditMode) { mutableStateOf<String?>(null) }

  val submitProfileEdits = {
    if (draftName.isBlank()) {
      nameError = strings.teacherNameRequiredError
    } else {
      onSaveProfile(
        draftName,
        draftQualification,
        draftInstitute,
        draftPhone,
        draftSubjects,
      ) {
        isEditMode = false
      }
    }
  }

  BackHandler(enabled = isEditMode) {
    isEditMode = false
  }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onSelectProfilePhoto(uri)
      }
    }

  val launchPhotoPicker = {
    photoPickerLauncher.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.navigationBars,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
        navigationIcon = {
          IconButton(
            onClick = {
              if (isEditMode) isEditMode = false else onBack()
            },
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag(if (isEditMode) "cancel_edit_button" else "settings_back_button"),
          ) {
            Icon(
              imageVector =
                if (isEditMode) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = if (isEditMode) strings.cancelButton else strings.backContentDesc,
            )
          }
        },
        title = {
          Text(
            text = if (isEditMode) strings.profileEditTitle else strings.profileTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        actions = {
          if (!isEditMode) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.padding(end = 12.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable(role = Role.Button) { isEditMode = true }
                  .testTag("edit_profile_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = strings.editShortLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          } else {
            Surface(
              color = MaterialTheme.colorScheme.primary,
              shape = RoundedCornerShape(50),
              modifier =
                Modifier.padding(end = 12.dp)
                  .clip(RoundedCornerShape(50))
                  .clickable(enabled = !isSaving, role = Role.Button, onClick = submitProfileEdits)
                  .testTag("top_save_profile_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (isSaving) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(15.dp),
                  )
                }
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = strings.saveShortLabel,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              }
            }
          }
        },
      )
    },
    bottomBar = {
      if (isEditMode) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .widthIn(max = 720.dp)
                  .align(Alignment.CenterHorizontally)
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { isEditMode = false },
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f).height(48.dp).testTag("bottom_cancel_profile_button"),
              ) {
                Text(strings.cancelButton)
              }

              Button(
                onClick = submitProfileEdits,
                enabled = !isSaving,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1.6f).height(48.dp).testTag("save_profile_button"),
              ) {
                if (isSaving) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(strings.savingText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(strings.saveButton, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
              }
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      OfflineSyncBanner(
        isOnline = isOnline,
        hasPendingWrites = hasPendingWrites,
        modifier = Modifier.widthIn(max = 720.dp),
      )

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 720.dp),
        contentPadding =
          PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 10.dp,
            bottom = if (isEditMode) 24.dp else 36.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (!isEditMode) {
          // VIEW MODE
          item {
            TeacherProfileHeroCard(
              displayName = displayName,
              qualification = qualification,
              userEmail = userEmail,
              profilePhotoPath = profilePhotoPath,
              totalStudentsCount = totalStudentsCount,
              classesCount = classes.size,
              currentMonthCollected = currentMonthCollected,
              showPhotoMenu = showPhotoMenu,
              onDismissPhotoMenu = { showPhotoMenu = false },
              onPhotoTap = {
                if (profilePhotoPath != null) {
                  showPhotoMenu = true
                } else {
                  launchPhotoPicker()
                }
              },
              onPickPhoto = launchPhotoPicker,
              onRemovePhoto = onRemoveProfilePhoto,
              cardElevation = cardElevation,
            )
          }

          item {
            TeacherProfileDetailsSection(
              qualification = qualification,
              instituteName = instituteName,
              phone = phone,
              subjectSpecialty = subjectSpecialty,
              onEditClick = { isEditMode = true },
              cardElevation = cardElevation,
            )
          }

          item {
            TeacherClassesSection(
              classesState = classesState,
              classes = classes,
              isSaving = isSaving,
              onAddClassClick = {
                editingClass = null
                showClassDialog = true
              },
              onAddPresetClasses = onAddPresetClasses,
              onEditClass = { tutorClass ->
                editingClass = tutorClass
                showClassDialog = true
              },
              onDeleteClass = { tutorClass -> deletingClass = tutorClass },
              cardElevation = cardElevation,
            )
          }

          item {
            ConnectedAccountCard(
              accountLabel = userEmail?.takeIf { it.isNotBlank() } ?: displayName,
              onSignOut = onSignOut,
              cardElevation = cardElevation,
            )
          }
        } else {
          // EDIT MODE
          item {
            TeacherProfilePhotoBanner(
              displayName = displayName,
              profilePhotoPath = profilePhotoPath,
              onPickPhoto = launchPhotoPicker,
              onRemovePhoto = onRemoveProfilePhoto,
              cardElevation = cardElevation,
            )
          }

          item {
            TeacherProfileEditFormSection(
              draftName = draftName,
              onNameChange = {
                draftName = it
                nameError = null
              },
              nameError = nameError,
              draftQualification = draftQualification,
              onQualificationChange = { draftQualification = it },
              draftInstitute = draftInstitute,
              onInstituteChange = { draftInstitute = it },
              draftPhone = draftPhone,
              onPhoneChange = { draftPhone = it },
              draftSubjects = draftSubjects,
              onSubjectsChange = { draftSubjects = it },
              cardElevation = cardElevation,
            )
          }
        }
      }
    }
  }

  if (showClassDialog) {
    ProfileClassEditorDialog(
      initialClass = editingClass,
      onDismiss = { showClassDialog = false },
      onSave = { name, fee ->
        val current = editingClass
        if (current == null) {
          onAddClass(name, fee)
        } else {
          onUpdateClass(current.id, name, fee, current.sortOrder)
        }
        showClassDialog = false
      },
    )
  }

  deletingClass?.let { target ->
    AlertDialog(
      onDismissRequest = { deletingClass = null },
      title = { Text(strings.deleteClassTitle) },
      text = { Text("${target.name}\n${strings.deleteClassConfirmMessage}") },
      confirmButton = {
        Button(
          onClick = {
            onDeleteClass(target.id)
            deletingClass = null
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
          Text(strings.deleteButton)
        }
      },
      dismissButton = {
        TextButton(onClick = { deletingClass = null }) { Text(strings.cancelButton) }
      },
    )
  }
}

@Composable
private fun ProfileClassEditorDialog(
  initialClass: TutorClass?,
  onDismiss: () -> Unit,
  onSave: (name: String, defaultFee: Long) -> Unit,
) {
  val strings = LocalStrings.current
  var name by remember { mutableStateOf(initialClass?.name.orEmpty()) }
  var feeText by remember {
    mutableStateOf(
      if (initialClass != null && initialClass.defaultMonthlyFee > 0L) {
        initialClass.defaultMonthlyFee.toString()
      } else {
        ""
      }
    )
  }
  var nameError by remember { mutableStateOf<String?>(null) }
  var feeError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (initialClass == null) strings.newClassTitle else strings.editClassTitle,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column {
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it.take(50)
            nameError = null
          },
          label = { Text(strings.classNameLabel) },
          placeholder = { Text(strings.classNamePlaceholder) },
          singleLine = true,
          isError = nameError != null,
          supportingText = nameError?.let { err -> { Text(err) } },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("dialog_class_name_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
          value = feeText,
          onValueChange = { input ->
            feeText = input.toEnglishDigits().filter { it.isDigit() }.take(7)
            feeError = null
          },
          label = { Text(strings.defaultFeeLabel) },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          isError = feeError != null,
          supportingText = feeError?.let { err -> { Text(err) } },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().testTag("dialog_class_fee_input"),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val cleanName = name.trim()
          if (cleanName.isEmpty()) {
            nameError = strings.classNameRequiredError
            return@Button
          }
          val parsedFee =
            if (feeText.isBlank()) 0L
            else feeText.toEnglishDigits().toLongOrNull() ?: run {
              feeError = strings.invalidFeeError
              return@Button
            }
          if (parsedFee < 0L || parsedFee > 1_000_000L) {
            feeError = strings.invalidFeeError
            return@Button
          }
          onSave(cleanName, parsedFee)
        },
        modifier = Modifier.testTag("dialog_save_class_button"),
      ) {
        Text(strings.saveButton)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(strings.cancelButton) }
    },
  )
}
