package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.FeePayment
import com.example.data.model.PaymentMethod
import com.example.data.model.Student
import com.example.data.model.StudentFeeStatus
import com.example.data.model.UiState
import com.example.data.repository.FeeRepository
import com.example.data.repository.StudentRepository
import com.example.data.repository.WriteOutcome
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.shiftMonthKey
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class StudentMonthlyFeeSummary(
  val student: Student,
  val expectedFee: Long,
  val paidAmount: Long,
  val dueAmount: Long,
  val status: StudentFeeStatus,
  val payments: List<FeePayment>,
)

@Immutable
data class MonthlyFeeOverview(
  val monthKey: String,
  val totalExpected: Long,
  val totalCollected: Long,
  val totalDue: Long,
  val collectionRatePercent: Int,
  val paidCount: Int,
  val partialCount: Int,
  val dueCount: Int,
  val studentSummaries: List<StudentMonthlyFeeSummary>,
  val payments: List<FeePayment>,
)

enum class FeeFilterStatus {
  ALL,
  DUE,
  PARTIAL,
  PAID,
}

@OptIn(ExperimentalCoroutinesApi::class)
class FeeViewModel(
  private val feeRepository: FeeRepository,
  studentRepository: StudentRepository,
  private val currentUserId: String,
  sharedStudentsState: StateFlow<UiState<List<Student>>>? = null,
) : ViewModel() {

  private val _selectedMonthKey = MutableStateFlow(currentMonthKey())
  val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

  private val _statusFilter = MutableStateFlow(FeeFilterStatus.ALL)
  val statusFilter: StateFlow<FeeFilterStatus> = _statusFilter.asStateFlow()

  private val _classFilter = MutableStateFlow<String?>(null)
  val classFilter: StateFlow<String?> = _classFilter.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val studentsFlow: StateFlow<UiState<List<Student>>> =
    sharedStudentsState
      ?: studentRepository
        .observeStudents(currentUserId)
        .map<List<Student>, UiState<List<Student>>> { UiState.Success(it) }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val rootError = firestoreError ?: error
          Log.w(TAG, "Error observing students for fees", rootError)
          emit(UiState.Error(rootError.message ?: "Failed to load students"))
        }
        .stateIn(
          scope = viewModelScope,
          started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
          initialValue = UiState.Loading,
        )

  // Always keep current month payments shared between Home Dashboard and Fees tab
  private val thisMonthKey = currentMonthKey()
  private val currentMonthPaymentsFlow: StateFlow<UiState<List<FeePayment>>> =
    feeRepository
      .observePaymentsForMonth(currentUserId, thisMonthKey)
      .map<List<FeePayment>, UiState<List<FeePayment>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing current month fees", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load current month fees"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val selectedMonthPaymentsFlow: StateFlow<UiState<List<FeePayment>>> =
    _selectedMonthKey
      .flatMapLatest { monthKey ->
        if (monthKey == thisMonthKey) {
          currentMonthPaymentsFlow
        } else {
          feeRepository
            .observePaymentsForMonth(currentUserId, monthKey)
            .map<List<FeePayment>, UiState<List<FeePayment>>> { UiState.Success(it) }
            .catch { error ->
              val firestoreError =
                generateSequence(error) { it.cause }
                  .filterIsInstance<FirebaseFirestoreException>()
                  .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val rootError = firestoreError ?: error
              Log.w(TAG, "Error observing payments for $monthKey", rootError)
              emit(UiState.Error(rootError.message ?: "Failed to load payments"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val currentMonthDashboardOverview: StateFlow<UiState<MonthlyFeeOverview>> =
    combine(studentsFlow, currentMonthPaymentsFlow) { stuState, payState ->
        buildOverview(thisMonthKey, stuState, payState)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedMonthOverview: StateFlow<UiState<MonthlyFeeOverview>> =
    combine(_selectedMonthKey, studentsFlow, selectedMonthPaymentsFlow) { monthKey, stuState, payState ->
        buildOverview(monthKey, stuState, payState)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private fun buildOverview(
    monthKey: String,
    stuState: UiState<List<Student>>,
    payState: UiState<List<FeePayment>>,
  ): UiState<MonthlyFeeOverview> {
    if (stuState is UiState.Error) return UiState.Error(stuState.message)
    if (payState is UiState.Error) return UiState.Error(payState.message)
    if (stuState !is UiState.Success || payState !is UiState.Success) return UiState.Loading

    val payments = payState.data
    val paymentsByStudent = payments.groupBy { it.studentId }

    val eligibleStudents =
      stuState.data.filter { student ->
        val startMonth = student.startDate.take(7)
        val startedBeforeOrInMonth = startMonth.length != 7 || startMonth <= monthKey
        val hasPaymentThisMonth = paymentsByStudent.containsKey(student.id)
        student.active && (startedBeforeOrInMonth || hasPaymentThisMonth)
      }

    val summaries =
      eligibleStudents.map { student ->
        val studentPayments = paymentsByStudent[student.id].orEmpty()
        val paid = studentPayments.sumOf { it.amountPaid }
        val expected = student.monthlyFee.coerceAtLeast(0L)
        val due = (expected - paid).coerceAtLeast(0L)
        val status =
          when {
            expected == 0L || paid >= expected -> StudentFeeStatus.PAID
            paid > 0L -> StudentFeeStatus.PARTIAL
            else -> StudentFeeStatus.DUE
          }
        StudentMonthlyFeeSummary(
          student = student,
          expectedFee = expected,
          paidAmount = paid,
          dueAmount = due,
          status = status,
          payments = studentPayments,
        )
      }

    val totalExpected = summaries.sumOf { it.expectedFee }
    val totalCollected = summaries.sumOf { it.paidAmount }
    val totalDue = summaries.sumOf { it.dueAmount }
    val rate =
      if (totalExpected > 0L) {
        ((totalCollected.toDouble() / totalExpected.toDouble()) * 100.0)
          .toInt()
          .coerceIn(0, 100)
      } else {
        0
      }

    return UiState.Success(
      MonthlyFeeOverview(
        monthKey = monthKey,
        totalExpected = totalExpected,
        totalCollected = totalCollected,
        totalDue = totalDue,
        collectionRatePercent = rate,
        paidCount = summaries.count { it.status == StudentFeeStatus.PAID },
        partialCount = summaries.count { it.status == StudentFeeStatus.PARTIAL },
        dueCount = summaries.count { it.status == StudentFeeStatus.DUE },
        studentSummaries = summaries,
        payments = payments,
      )
    )
  }

  fun goToPreviousMonth() {
    _selectedMonthKey.value = shiftMonthKey(_selectedMonthKey.value, -1)
  }

  fun goToNextMonth() {
    _selectedMonthKey.value = shiftMonthKey(_selectedMonthKey.value, 1)
  }

  fun setStatusFilter(filter: FeeFilterStatus) {
    _statusFilter.value = filter
  }

  fun setClassFilter(className: String?) {
    _classFilter.value = className
  }

  fun recordPayment(
    student: Student,
    monthKey: String,
    amountPaid: Long,
    paymentDate: String,
    paymentMethod: PaymentMethod,
    notes: String,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val res =
        feeRepository.recordPayment(
          userId = currentUserId,
          studentId = student.id,
          studentName = student.name,
          className = student.className,
          monthKey = monthKey,
          amountPaid = amountPaid,
          paymentDate = paymentDate,
          paymentMethod = paymentMethod,
          notes = notes,
        )
      _isSaving.value = false
      onResult(res)
    }
  }

  fun deletePayment(paymentId: String, onResult: (Result<WriteOutcome>) -> Unit) {
    viewModelScope.launch {
      _isSaving.value = true
      val res = feeRepository.deletePayment(currentUserId, paymentId)
      _isSaving.value = false
      onResult(res)
    }
  }

  private companion object {
    const val TAG = "FeeVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
