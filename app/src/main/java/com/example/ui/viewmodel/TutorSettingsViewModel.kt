package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.TeacherProfile
import com.example.data.model.TutorClass
import com.example.data.model.UiState
import com.example.data.repository.TutorSettingsRepository
import com.example.data.repository.WriteOutcome
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TutorSettingsViewModel(
  private val repository: TutorSettingsRepository,
  private val currentUserId: String,
) : ViewModel() {

  val profileState: StateFlow<UiState<TeacherProfile?>> =
    repository
      .observeTeacherProfile(currentUserId)
      .map<TeacherProfile?, UiState<TeacherProfile?>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing teacher profile", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load profile"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val classesState: StateFlow<UiState<List<TutorClass>>> =
    repository
      .observeClasses(currentUserId)
      .map<List<TutorClass>, UiState<List<TutorClass>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing classes", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load classes"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  fun saveTeacherProfile(
    teacherName: String,
    qualification: String = "",
    instituteName: String,
    phone: String,
    subjectSpecialty: String,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val knownExists =
        when (val state = profileState.value) {
          is UiState.Success -> state.data != null
          else -> null
        }
      val res =
        repository.saveTeacherProfile(
          userId = currentUserId,
          teacherName = teacherName,
          qualification = qualification,
          instituteName = instituteName,
          phone = phone,
          subjectSpecialty = subjectSpecialty,
          knownExists = knownExists,
        )
      _isSaving.value = false
      onResult(res)
    }
  }

  fun addClass(
    name: String,
    defaultMonthlyFee: Long,
    sortOrder: Int,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = repository.addClass(currentUserId, name, defaultMonthlyFee, sortOrder)
      _isSaving.value = false
      onResult(res)
    }
  }

  fun updateClass(
    classId: String,
    name: String,
    defaultMonthlyFee: Long,
    sortOrder: Int,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = repository.updateClass(currentUserId, classId, name, defaultMonthlyFee, sortOrder)
      _isSaving.value = false
      onResult(res)
    }
  }

  fun deleteClass(classId: String, onResult: (Result<WriteOutcome>) -> Unit) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = repository.deleteClass(currentUserId, classId)
      _isSaving.value = false
      onResult(res)
    }
  }

  fun addPresetClasses(existingCount: Int, onResult: (Result<WriteOutcome>) -> Unit) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = repository.addPresetClasses(currentUserId, existingCount)
      _isSaving.value = false
      onResult(res)
    }
  }

  private companion object {
    const val TAG = "TutorSettingsVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
