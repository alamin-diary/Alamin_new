package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Student
import com.example.data.model.StudentGender
import com.example.data.model.TutorClass
import com.example.data.preferences.AvatarImageUtils
import com.example.ui.components.AvatarInitialsBadge
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.formatIsoDate
import com.example.ui.i18n.isoDateFromMillis
import com.example.ui.i18n.millisFromIsoDate
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.i18n.todayIsoDate
import com.example.ui.theme.StudentSheetPalette
import com.example.ui.theme.tutorStudentSheetPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentEditorDialog(
  initialStudent: Student?,
  availableClasses: List<TutorClass>,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    roll: String,
    classId: String,
    className: String,
    name: String,
    gender: StudentGender,
    subject: String,
    fatherName: String,
    motherName: String,
    phone: String,
    monthlyFee: Long,
    startDate: String,
    notes: String,
    photoBase64: String,
  ) -> Unit,
) {
  val strings = LocalStrings.current
  val palette = tutorStudentSheetPalette()
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()

  val initialGender =
    remember(initialStudent) {
      StudentGender.entries.firstOrNull { it.name == initialStudent?.gender } ?: StudentGender.MALE
    }
  val initialFather =
    remember(initialStudent) {
      initialStudent?.fatherName?.takeIf { it.isNotBlank() }
        ?: initialStudent?.parentName.orEmpty()
    }
  val initialMother = remember(initialStudent) { initialStudent?.motherName.orEmpty() }
  val initialNotes = remember(initialStudent) { initialStudent?.notes.orEmpty() }

  var name by remember { mutableStateOf(initialStudent?.name.orEmpty()) }
  var gender by remember { mutableStateOf(initialGender) }
  var roll by remember { mutableStateOf(initialStudent?.roll.orEmpty()) }
  var selectedClassId by remember {
    mutableStateOf(initialStudent?.classId ?: availableClasses.firstOrNull()?.id.orEmpty())
  }
  var className by remember {
    mutableStateOf(initialStudent?.className ?: availableClasses.firstOrNull()?.name.orEmpty())
  }
  var subject by remember { mutableStateOf(initialStudent?.subject.orEmpty()) }
  var phone by remember { mutableStateOf(initialStudent?.phone.orEmpty()) }
  var monthlyFeeText by remember {
    mutableStateOf(
      when {
        initialStudent != null && initialStudent.monthlyFee > 0L ->
          initialStudent.monthlyFee.toString()
        initialStudent != null -> "0"
        availableClasses.firstOrNull() != null &&
          availableClasses.first().defaultMonthlyFee > 0L ->
          availableClasses.first().defaultMonthlyFee.toString()
        else -> ""
      }
    )
  }
  var startDate by remember {
    mutableStateOf(initialStudent?.startDate?.takeIf { it.isNotBlank() } ?: todayIsoDate())
  }
  var fatherName by remember { mutableStateOf(initialFather) }
  var motherName by remember { mutableStateOf(initialMother) }
  var notes by remember { mutableStateOf(initialNotes) }
  var photoBase64 by remember { mutableStateOf(initialStudent?.photoBase64.orEmpty()) }
  var isEncodingPhoto by remember { mutableStateOf(false) }
  var photoError by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        photoError = null
        isEncodingPhoto = true
        coroutineScope.launch {
          val encodedRes = AvatarImageUtils.encodeStudentPhotoBase64(context, uri)
          encodedRes
            .onSuccess { base64 -> photoBase64 = base64 }
            .onFailure { photoError = strings.photoPickErrorMessage }
          isEncodingPhoto = false
        }
      }
    }

  var moreExpanded by remember {
    mutableStateOf(
      initialStudent != null &&
        (initialFather.isNotBlank() || initialMother.isNotBlank() || initialNotes.isNotBlank())
    )
  }
  var userToggledMore by remember { mutableStateOf(false) }

  var nameError by remember { mutableStateOf<String?>(null) }
  var classError by remember { mutableStateOf<String?>(null) }
  var feeError by remember { mutableStateOf<String?>(null) }

  var classMenuExpanded by remember { mutableStateOf(false) }
  var showDatePicker by remember { mutableStateOf(false) }

  val scrollState = rememberScrollState()

  LaunchedEffect(moreExpanded, userToggledMore) {
    if (moreExpanded && userToggledMore) {
      delay(130)
      scrollState.animateScrollTo(
        value = scrollState.maxValue,
        animationSpec = tween(durationMillis = 260),
      )
      delay(120)
      if (scrollState.value < scrollState.maxValue) {
        scrollState.animateScrollTo(
          value = scrollState.maxValue,
          animationSpec = tween(durationMillis = 160),
        )
      }
    }
  }

  val moreChevronRotation by
    animateFloatAsState(
      targetValue = if (moreExpanded) 180f else 0f,
      animationSpec = tween(durationMillis = 200),
      label = "moreInfoChevron",
    )

  BackHandler { onDismiss() }

  Surface(
    color = palette.panelBg,
    modifier =
      Modifier.fillMaxSize()
        .pointerInput(Unit) { detectTapGestures { } }
        .testTag("student_editor_fullscreen"),
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 640.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
      ) {
        // Header matching HTML reference (Title + Subtitle + Close X)
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 18.dp, end = 8.dp, top = 10.dp, bottom = 12.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text =
                if (initialStudent == null) strings.newStudentTitle else strings.editStudentTitle,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = palette.titleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text =
                if (initialStudent == null) strings.studentSheetAddSubtitle
                else strings.studentSheetEditSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = palette.subtitleText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("close_student_sheet"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.cancelButton,
              tint = palette.subtitleText,
            )
          }
        }

        HorizontalDivider(color = palette.ruleColor, modifier = Modifier.padding(horizontal = 18.dp))

        // Scrollable Form Body
        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .verticalScroll(scrollState)
              .padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
        // 0. Optional Student Photo Picker
        Surface(
          color = palette.inputBg,
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, palette.inputBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(56.dp)
                  .clip(CircleShape)
                  .border(1.5.dp, palette.iconMint.copy(alpha = 0.45f), CircleShape)
                  .clickable(enabled = !isSaving && !isEncodingPhoto, role = Role.Button) {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  }
                  .testTag("student_photo_picker"),
              contentAlignment = Alignment.Center,
            ) {
              if (isEncodingPhoto) {
                CircularProgressIndicator(
                  modifier = Modifier.size(22.dp),
                  strokeWidth = 2.dp,
                  color = palette.iconMint,
                )
              } else {
                AvatarInitialsBadge(
                  name = name.ifBlank { strings.studentGenderMale },
                  size = 52.dp,
                  cornerRadius = 26.dp,
                  photoBase64 = photoBase64.takeIf { it.isNotBlank() },
                )
              }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.studentPhotoOptionalHint,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.labelText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (photoError != null) {
                Text(
                  text = photoError.orEmpty(),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.error,
                )
              } else {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Surface(
                    color = palette.genderActiveBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, palette.genderActiveBorder.copy(alpha = 0.5f)),
                    modifier =
                      Modifier.clip(RoundedCornerShape(50))
                        .clickable(enabled = !isSaving && !isEncodingPhoto, role = Role.Button) {
                          photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                          )
                        },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = palette.genderActiveIcon,
                        modifier = Modifier.size(14.dp),
                      )
                      Spacer(modifier = Modifier.width(5.dp))
                      Text(
                        text =
                          if (photoBase64.isBlank()) strings.studentPhotoAddLabel
                          else strings.studentPhotoChangeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.genderActiveText,
                      )
                    }
                  }

                  if (photoBase64.isNotBlank()) {
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                      shape = RoundedCornerShape(50),
                      modifier =
                        Modifier.clip(RoundedCornerShape(50))
                          .clickable(enabled = !isSaving && !isEncodingPhoto, role = Role.Button) {
                            photoBase64 = ""
                            photoError = null
                          }
                          .testTag("student_photo_remove"),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Delete,
                          contentDescription = strings.studentPhotoRemoveLabel,
                          tint = MaterialTheme.colorScheme.error,
                          modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = strings.studentPhotoRemoveLabel,
                          style = MaterialTheme.typography.labelMedium,
                          fontWeight = FontWeight.SemiBold,
                          color = MaterialTheme.colorScheme.error,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // 1. শিক্ষার্থীর নাম *
        SheetFieldGroup(
          label = strings.studentNameLabel,
          labelColor = palette.labelText,
          errorText = nameError,
        ) {
          SheetInputCard(
            palette = palette,
            icon = Icons.Rounded.Person,
            iconTint = palette.iconMint,
            value = name,
            onValueChange = {
              name = it.take(80)
              nameError = null
            },
            placeholder = strings.studentNamePlaceholder,
            isError = nameError != null,
            testTag = "student_name_input",
          )
        }

        // 2. শিক্ষার্থীর ধরন * (ছাত্র / ছাত্রী)
        SheetFieldGroup(
          label = strings.studentGenderLabel,
          labelColor = palette.labelText,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            GenderToggleOption(
              label = strings.studentGenderMale,
              icon = Icons.Rounded.Person,
              selected = gender == StudentGender.MALE,
              palette = palette,
              onClick = { gender = StudentGender.MALE },
              modifier = Modifier.weight(1f).testTag("student_gender_male"),
            )
            GenderToggleOption(
              label = strings.studentGenderFemale,
              icon = Icons.Rounded.Face,
              selected = gender == StudentGender.FEMALE,
              palette = palette,
              onClick = { gender = StudentGender.FEMALE },
              modifier = Modifier.weight(1f).testTag("student_gender_female"),
            )
          }
        }

        // 3. Two-Column Row: রোল নম্বর + শ্রেণি *
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SheetFieldGroup(
            label = strings.studentRollOptionalLabel,
            labelColor = palette.labelText,
            modifier = Modifier.weight(1f),
          ) {
            SheetInputCard(
              palette = palette,
              icon = Icons.Rounded.Tag,
              iconTint = palette.iconTeal,
              value = roll,
              onValueChange = { roll = it.take(20) },
              placeholder = strings.studentRollOptionalLabel,
              testTag = "student_roll_input",
            )
          }

          SheetFieldGroup(
            label = strings.studentClassLabel,
            labelColor = palette.labelText,
            errorText = classError,
            modifier = Modifier.weight(1f),
          ) {
            Box {
              SheetInputCard(
                palette = palette,
                icon = Icons.Rounded.School,
                iconTint = palette.iconLime,
                value = className,
                onValueChange = { typed ->
                  className = typed.take(50)
                  val matched =
                    availableClasses.firstOrNull {
                      it.name.equals(typed.trim(), ignoreCase = true)
                    }
                  selectedClassId = matched?.id.orEmpty()
                  classError = null
                },
                placeholder = strings.studentClassHint,
                isError = classError != null,
                trailingContent =
                  if (availableClasses.isNotEmpty()) {
                    {
                      Box(
                        modifier =
                          Modifier.size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) { classMenuExpanded = true }
                            .testTag("student_class_dropdown_trigger"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.KeyboardArrowDown,
                          contentDescription = strings.studentClassHint,
                          tint = palette.placeholderText,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                  } else null,
                testTag = "student_class_input",
              )

              if (availableClasses.isNotEmpty()) {
                DropdownMenu(
                  expanded = classMenuExpanded,
                  onDismissRequest = { classMenuExpanded = false },
                ) {
                  availableClasses.forEach { tutorClass ->
                    DropdownMenuItem(
                      text = { Text(tutorClass.name) },
                      onClick = {
                        selectedClassId = tutorClass.id
                        className = tutorClass.name
                        classError = null
                        if (initialStudent == null || monthlyFeeText.isBlank()) {
                          monthlyFeeText = tutorClass.defaultMonthlyFee.toString()
                        }
                        classMenuExpanded = false
                      },
                    )
                  }
                }
              }
            }
          }
        }

        // 4. বিষয়
        SheetFieldGroup(
          label = strings.studentSubjectLabel,
          labelColor = palette.labelText,
        ) {
          SheetInputCard(
            palette = palette,
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            iconTint = palette.iconBlue,
            value = subject,
            onValueChange = { subject = it.take(100) },
            placeholder = strings.studentSubjectHtmlPlaceholder,
            testTag = "student_subject_input",
          )
        }

        // 5. Two-Column Row: ফোন নম্বর + টাকার পরিমাণ
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SheetFieldGroup(
            label = strings.studentPhoneLabel,
            labelColor = palette.labelText,
            modifier = Modifier.weight(1f),
          ) {
            SheetInputCard(
              palette = palette,
              icon = Icons.Rounded.Call,
              iconTint = palette.iconGreen,
              value = phone,
              onValueChange = { phone = it.take(25) },
              placeholder = strings.studentPhonePlaceholder,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              testTag = "student_phone_input",
            )
          }

          SheetFieldGroup(
            label = strings.studentFeeAmountLabel,
            labelColor = palette.labelText,
            errorText = feeError,
            modifier = Modifier.weight(1f),
          ) {
            SheetInputCard(
              palette = palette,
              icon = Icons.Rounded.Payments,
              iconTint = palette.iconGold,
              value = monthlyFeeText,
              onValueChange = { input ->
                monthlyFeeText = input.toEnglishDigits().filter { it.isDigit() }.take(7)
                feeError = null
              },
              placeholder = strings.studentFeePlaceholder,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              isError = feeError != null,
              testTag = "student_fee_input",
            )
          }
        }

        // 6. শুরুর তারিখ
        SheetFieldGroup(
          label = strings.studentStartDateSimpleLabel,
          labelColor = palette.labelText,
        ) {
          Surface(
            color = palette.inputBg,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.inputBorder),
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button) { showDatePicker = true }
                .testTag("student_start_date_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = palette.iconOrange,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(11.dp))
              Text(
                text = formatIsoDate(startDate, strings.language),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                color = palette.inputText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        // 7. Collapsible আরও তথ্য (পিতা, মাতা, মন্তব্য)
        val moreShape = RoundedCornerShape(14.dp)
        val dashColor = palette.moreBorder
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(moreShape)
              .background(palette.moreBg)
              .drawBehind {
                val strokePx = 1.2.dp.toPx()
                val cornerPx = 14.dp.toPx()
                drawRoundRect(
                  color = dashColor,
                  style =
                    Stroke(
                      width = strokePx,
                      pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                    ),
                  cornerRadius = CornerRadius(cornerPx, cornerPx),
                )
              },
        ) {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clickable(role = Role.Button) {
                    userToggledMore = true
                    moreExpanded = !moreExpanded
                  }
                  .padding(horizontal = 14.dp, vertical = 13.dp)
                  .testTag("student_more_info_toggle"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = palette.iconPurple,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = strings.studentMoreInfoTitle,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                fontWeight = FontWeight.SemiBold,
                color = palette.moreText,
              )
              Spacer(modifier = Modifier.weight(1f))
              Text(
                text = strings.studentMoreInfoHint,
                style = MaterialTheme.typography.labelSmall,
                color = palette.moreMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = palette.moreText,
                modifier = Modifier.size(18.dp).rotate(moreChevronRotation),
              )
            }

            AnimatedVisibility(
              visible = moreExpanded,
              enter =
                expandVertically(animationSpec = tween(220)) + fadeIn(tween(180)),
              exit =
                shrinkVertically(animationSpec = tween(180)) + fadeOut(tween(140)),
            ) {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 2.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                SheetFieldGroup(
                  label = strings.studentFatherNameLabel,
                  labelColor = palette.labelText,
                ) {
                  SheetInputCard(
                    palette = palette,
                    icon = Icons.Rounded.Person,
                    iconTint = palette.iconPurple,
                    value = fatherName,
                    onValueChange = { fatherName = it.take(80) },
                    placeholder = strings.studentFatherNamePlaceholder,
                    testTag = "student_father_input",
                  )
                }

                SheetFieldGroup(
                  label = strings.studentMotherNameLabel,
                  labelColor = palette.labelText,
                ) {
                  SheetInputCard(
                    palette = palette,
                    icon = Icons.Rounded.Face,
                    iconTint = palette.iconPink,
                    value = motherName,
                    onValueChange = { motherName = it.take(80) },
                    placeholder = strings.studentMotherNamePlaceholder,
                    testTag = "student_mother_input",
                  )
                }

                SheetFieldGroup(
                  label = strings.studentNotesLabel,
                  labelColor = palette.labelText,
                ) {
                  SheetInputCard(
                    palette = palette,
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    iconTint = palette.iconMint,
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    placeholder = strings.studentNotesPlaceholder,
                    singleLine = false,
                    minLines = 1,
                    maxLines = 3,
                    testTag = "student_notes_input",
                  )
                }
              }
            }
          }
        }
      }

      // Sticky Bottom Action Bar: বাতিল (flex 1) + সংরক্ষণ করুন (flex 2)
      HorizontalDivider(color = palette.actionsDivider)

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(palette.panelBg)
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(13.dp),
          border = BorderStroke(1.dp, palette.cancelBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.cancelText),
          contentPadding = PaddingValues(horizontal = 12.dp),
          modifier = Modifier.weight(1f).height(50.dp),
        ) {
          Text(
            text = strings.cancelButton,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Button(
          onClick = {
            val cleanName = name.trim()
            val cleanClass = className.trim()
            val cleanRoll = roll.trim()
            var hasError = false
            if (cleanName.isEmpty()) {
              nameError = strings.studentNameRequiredError
              hasError = true
            }
            if (cleanClass.isEmpty()) {
              classError = strings.studentClassRequiredError
              hasError = true
            }
            val parsedFee =
              if (monthlyFeeText.isBlank()) 0L
              else monthlyFeeText.toEnglishDigits().toLongOrNull() ?: -1L
            if (parsedFee < 0L || parsedFee > 1_000_000L) {
              feeError = strings.invalidFeeError
              hasError = true
            }
            if (!hasError) {
              val resolvedClassId =
                selectedClassId.ifBlank {
                  availableClasses.firstOrNull {
                    it.name.equals(cleanClass, ignoreCase = true)
                  }?.id.orEmpty()
                }
              onSave(
                cleanRoll,
                resolvedClassId,
                cleanClass,
                cleanName,
                gender,
                subject.trim(),
                fatherName.trim(),
                motherName.trim(),
                phone.trim(),
                parsedFee,
                startDate,
                notes.trim(),
                photoBase64,
              )
            }
          },
          enabled = !isSaving && !isEncodingPhoto,
          shape = RoundedCornerShape(13.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = palette.saveBg,
              contentColor = palette.saveContent,
            ),
          contentPadding = PaddingValues(horizontal = 16.dp),
          modifier = Modifier.weight(2f).height(50.dp).testTag("save_student_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = palette.saveContent,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.savingText,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              modifier = Modifier.size(19.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.saveButton,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

  if (showDatePicker) {
    val datePickerState =
      rememberDatePickerState(initialSelectedDateMillis = millisFromIsoDate(startDate))
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { millis ->
              startDate = isoDateFromMillis(millis)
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

@Composable
private fun SheetFieldGroup(
  label: String,
  labelColor: Color,
  errorText: String? = null,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
      fontWeight = FontWeight.SemiBold,
      color = labelColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Spacer(modifier = Modifier.height(6.dp))
    content()
    if (!errorText.isNullOrBlank()) {
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = errorText,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = 4.dp),
      )
    }
  }
}

@Composable
private fun SheetInputCard(
  palette: StudentSheetPalette,
  icon: ImageVector,
  iconTint: Color,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = 1,
  isError: Boolean = false,
  trailingContent: (@Composable () -> Unit)? = null,
  testTag: String,
) {
  var isFocused by remember { mutableStateOf(false) }
  val borderColor =
    when {
      isError -> MaterialTheme.colorScheme.error
      isFocused -> palette.inputFocusBorder
      else -> palette.inputBorder
    }

  Surface(
    color = palette.inputBg,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
            color = palette.placeholderText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = singleLine,
          minLines = minLines,
          maxLines = maxLines,
          keyboardOptions = keyboardOptions,
          cursorBrush = SolidColor(palette.inputFocusBorder),
          textStyle =
            MaterialTheme.typography.bodyLarge.copy(
              color = palette.inputText,
              fontSize = 15.sp,
              fontWeight = FontWeight.Medium,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .onFocusChanged { isFocused = it.isFocused }
              .testTag(testTag),
        )
      }
      if (trailingContent != null) {
        Spacer(modifier = Modifier.width(4.dp))
        trailingContent()
      }
    }
  }
}

@Composable
private fun GenderToggleOption(
  label: String,
  icon: ImageVector,
  selected: Boolean,
  palette: StudentSheetPalette,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = if (selected) palette.genderActiveBg else palette.genderInactiveBg,
    shape = RoundedCornerShape(12.dp),
    border =
      BorderStroke(
        width = if (selected) 1.3.dp else 1.dp,
        color = if (selected) palette.genderActiveBorder else palette.genderInactiveBorder,
      ),
    modifier = modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) palette.genderActiveIcon else palette.genderInactiveIcon,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.5.sp),
        fontWeight = FontWeight.SemiBold,
        color = if (selected) palette.genderActiveText else palette.genderInactiveText,
        maxLines = 1,
      )
    }
  }
}
