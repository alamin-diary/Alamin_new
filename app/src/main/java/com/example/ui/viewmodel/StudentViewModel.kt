package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.FeePayment
import com.example.data.model.Student
import com.example.data.model.StudentGender
import com.example.data.model.UiState
import com.example.data.repository.AttendanceRepository
import com.example.data.repository.FeeRepository
import com.example.data.repository.StudentRepository
import com.example.data.repository.WriteOutcome
import com.example.ui.i18n.toEnglishDigits
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class StudentSortMode {
  ROLL,
  NAME,
}

@Immutable
data class StudentProfileHistory(
  val payments: List<FeePayment> = emptyList(),
  val attendanceRecords: List<AttendanceRecord> = emptyList(),
  val presentCount: Int = 0,
  val absentCount: Int = 0,
  val attendanceRatePercent: Int = 0,
  val totalPaidAmount: Long = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class StudentViewModel(
  private val repository: StudentRepository,
  private val feeRepository: FeeRepository,
  private val attendanceRepository: AttendanceRepository,
  private val currentUserId: String,
) : ViewModel() {

  val studentsState: StateFlow<UiState<List<Student>>> =
    repository
      .observeStudents(currentUserId)
      .map<List<Student>, UiState<List<Student>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing students", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load students"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedClassFilter = MutableStateFlow<String?>(null)
  val selectedClassFilter: StateFlow<String?> = _selectedClassFilter.asStateFlow()

  private val _sortMode = MutableStateFlow(StudentSortMode.ROLL)
  val sortMode: StateFlow<StudentSortMode> = _sortMode.asStateFlow()

  private val _selectedStudentId = MutableStateFlow<String?>(null)

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  val filteredStudentsState: StateFlow<UiState<List<Student>>> =
    combine(studentsState, _searchQuery, _selectedClassFilter, _sortMode) {
        state,
        query,
        classFilter,
        sortMode ->
        when (state) {
          is UiState.Loading -> UiState.Loading
          is UiState.Error -> state
          is UiState.Success -> {
            val normalizedQuery = query.trim().toEnglishDigits().lowercase()
            val filtered =
              state.data.filter { student ->
                val matchesClass =
                  classFilter == null || student.className.equals(classFilter, ignoreCase = true)
                val matchesQuery =
                  normalizedQuery.isEmpty() ||
                    student.name.toEnglishDigits().lowercase().contains(normalizedQuery) ||
                    student.phone.toEnglishDigits().lowercase().contains(normalizedQuery) ||
                    student.roll.toEnglishDigits().lowercase().contains(normalizedQuery) ||
                    student.parentName.toEnglishDigits().lowercase().contains(normalizedQuery) ||
                    student.fatherName.toEnglishDigits().lowercase().contains(normalizedQuery) ||
                    student.motherName.toEnglishDigits().lowercase().contains(normalizedQuery)
                matchesClass && matchesQuery
              }
            val sorted =
              when (sortMode) {
                StudentSortMode.ROLL ->
                  filtered.sortedWith(
                    compareBy<Student>(
                      { it.roll.trim().toEnglishDigits().toLongOrNull() ?: Long.MAX_VALUE },
                      { it.roll.trim().toEnglishDigits().lowercase() },
                      { it.name.lowercase() },
                    )
                  )
                StudentSortMode.NAME ->
                  filtered.sortedWith(compareBy<Student>({ it.name.lowercase() }, { it.roll }))
              }
            UiState.Success(sorted)
          }
        }
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedStudentHistory: StateFlow<UiState<StudentProfileHistory>> =
    _selectedStudentId
      .flatMapLatest { studentId ->
        if (studentId.isNullOrBlank()) {
          flowOf(UiState.Success(StudentProfileHistory()))
        } else {
          val paymentsFlow =
            feeRepository
              .observePaymentsForStudent(currentUserId, studentId)
              .map<List<FeePayment>, UiState<List<FeePayment>>> { UiState.Success(it) }
              .catch { error ->
                val firestoreError =
                  generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing student fee history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load fee history"))
              }

          val attendanceFlow =
            attendanceRepository
              .observeAttendanceForStudent(currentUserId, studentId)
              .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
              .catch { error ->
                val firestoreError =
                  generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing student attendance history", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load attendance history"))
              }

          combine(paymentsFlow, attendanceFlow) { payState, attState ->
            if (payState is UiState.Error) {
              UiState.Error(payState.message)
            } else if (attState is UiState.Error) {
              UiState.Error(attState.message)
            } else if (payState is UiState.Success && attState is UiState.Success) {
              val payments = payState.data
              val records = attState.data
              val presentCount = records.count { it.status == AttendanceStatus.PRESENT.name }
              val absentCount = records.count { it.status == AttendanceStatus.ABSENT.name }
              val marked = presentCount + absentCount
              val rate =
                if (marked > 0) {
                  ((presentCount.toDouble() / marked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
                } else {
                  0
                }
              UiState.Success(
                StudentProfileHistory(
                  payments = payments,
                  attendanceRecords = records,
                  presentCount = presentCount,
                  absentCount = absentCount,
                  attendanceRatePercent = rate,
                  totalPaidAmount = payments.sumOf { it.amountPaid },
                )
              )
            } else {
              UiState.Loading
            }
          }
        }
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setClassFilter(className: String?) {
    _selectedClassFilter.value = className
  }

  fun setSortMode(mode: StudentSortMode) {
    _sortMode.value = mode
  }

  fun selectStudentForProfile(studentId: String?) {
    _selectedStudentId.value = studentId
  }

  fun clearFilters() {
    _searchQuery.value = ""
    _selectedClassFilter.value = null
  }

  fun addStudent(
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
    photoBase64: String = "",
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val res =
        repository.addStudent(
          userId = currentUserId,
          roll = roll,
          classId = classId,
          className = className,
          name = name,
          gender = gender,
          subject = subject,
          fatherName = fatherName,
          motherName = motherName,
          phone = phone,
          monthlyFee = monthlyFee,
          startDate = startDate,
          notes = notes,
          photoBase64 = photoBase64,
        )
      _isSaving.value = false
      onResult(res)
    }
  }

  fun updateStudent(
    studentId: String,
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
    photoBase64: String = "",
    active: Boolean,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val res =
        repository.updateStudent(
          userId = currentUserId,
          studentId = studentId,
          roll = roll,
          classId = classId,
          className = className,
          name = name,
          gender = gender,
          subject = subject,
          fatherName = fatherName,
          motherName = motherName,
          phone = phone,
          monthlyFee = monthlyFee,
          startDate = startDate,
          notes = notes,
          photoBase64 = photoBase64,
          active = active,
        )
      _isSaving.value = false
      onResult(res)
    }
  }

  fun deleteStudent(studentId: String, onResult: (Result<WriteOutcome>) -> Unit) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = repository.deleteStudent(currentUserId, studentId)
      _isSaving.value = false
      onResult(res)
    }
  }

  private companion object {
    const val TAG = "StudentVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
