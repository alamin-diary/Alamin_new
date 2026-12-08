package com.example.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceRecord
import com.example.data.model.AttendanceStatus
import com.example.data.model.Student
import com.example.data.model.UiState
import com.example.data.repository.AttendanceRepository
import com.example.data.repository.StudentRepository
import com.example.data.repository.WriteOutcome
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.buildMonthKey
import com.example.ui.i18n.currentMonthKey
import com.example.ui.i18n.currentYearNumber
import com.example.ui.i18n.monthBounds
import com.example.ui.i18n.shiftIsoDate
import com.example.ui.i18n.shiftMonthKey
import com.example.ui.i18n.toEnglishDigits
import com.example.ui.i18n.todayIsoDate
import com.example.ui.i18n.weekDaysAround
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
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AttendanceFilterStatus {
  ALL,
  PRESENT,
  ABSENT,
  UNMARKED,
}

@Immutable
data class StudentDailyAttendanceItem(
  val student: Student,
  val record: AttendanceRecord?,
  val status: AttendanceStatus?,
)

@Immutable
data class DailyAttendanceOverview(
  val dateKey: String,
  val totalStudents: Int,
  val presentCount: Int,
  val absentCount: Int,
  val unmarkedCount: Int,
  val attendanceRatePercent: Int,
  val items: List<StudentDailyAttendanceItem>,
  val lastMarkedAtMillis: Long? = null,
)

@Immutable
data class StudentMonthlyAttendanceSummary(
  val student: Student,
  val presentCount: Int,
  val absentCount: Int,
  val attendanceRatePercent: Int,
  val records: List<AttendanceRecord>,
)

@Immutable
data class MonthlyAttendanceOverview(
  val monthKey: String,
  val totalClassDays: Int,
  val totalPresent: Int,
  val totalAbsent: Int,
  val averageRatePercent: Int,
  val studentSummaries: List<StudentMonthlyAttendanceSummary>,
)

@Immutable
data class YearlyAttendanceOverview(
  val year: Int,
  val totalClassDays: Int,
  val totalPresent: Int,
  val totalAbsent: Int,
  val averageRatePercent: Int,
  val studentSummaries: List<StudentMonthlyAttendanceSummary>,
)

private data class PendingAttendanceOp(
  val seq: Long,
  val status: AttendanceStatus?,
  val notes: String? = null,
  val confirmed: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceViewModel(
  private val attendanceRepository: AttendanceRepository,
  studentRepository: StudentRepository,
  private val currentUserId: String,
  sharedStudentsState: StateFlow<UiState<List<Student>>>? = null,
) : ViewModel() {

  private val _selectedDateKey = MutableStateFlow(todayIsoDate())
  val selectedDateKey: StateFlow<String> = _selectedDateKey.asStateFlow()

  private val _selectedMonthKey = MutableStateFlow(currentMonthKey())
  val selectedMonthKey: StateFlow<String> = _selectedMonthKey.asStateFlow()

  private val _selectedYear = MutableStateFlow(currentYearNumber())
  val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

  private val _classFilter = MutableStateFlow<String?>(null)
  val classFilter: StateFlow<String?> = _classFilter.asStateFlow()

  private val _statusFilter = MutableStateFlow(AttendanceFilterStatus.ALL)
  val statusFilter: StateFlow<AttendanceFilterStatus> = _statusFilter.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val pendingOps =
    MutableStateFlow<Map<Pair<String, String>, PendingAttendanceOp>>(emptyMap())
  private var nextOpSeq = 0L

  private val naturalRollComparator =
    compareBy<Student>(
      { it.roll.trim().toEnglishDigits().toLongOrNull() ?: Long.MAX_VALUE },
      { it.roll.trim().toEnglishDigits().lowercase() },
      { it.name.lowercase() },
    )

  val recordedDatesInWeek: StateFlow<Set<String>> =
    _selectedDateKey
      .map { dateKey ->
        val days = weekDaysAround(dateKey, AppLanguage.ENGLISH)
        days.first().dateKey to days.last().dateKey
      }
      .distinctUntilChanged()
      .flatMapLatest { (startKey, endKey) ->
        attendanceRepository
          .observeAttendanceForDateRange(currentUserId, startKey, endKey)
          .map { records -> records.mapNotNull { it.dateKey.takeIf(String::isNotBlank) }.toSet() }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing week attendance indicators", firestoreError ?: error)
            emit(emptySet())
          }
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptySet(),
      )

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
          Log.w(TAG, "Error observing students for attendance", rootError)
          emit(UiState.Error(rootError.message ?: "Failed to load students"))
        }
        .stateIn(
          scope = viewModelScope,
          started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
          initialValue = UiState.Loading,
        )

  // Always keep today's attendance records shared between Home Dashboard and Today's Attendance tab
  private val todayKey = todayIsoDate()
  private val todayRecordsFlow: StateFlow<UiState<List<AttendanceRecord>>> =
    attendanceRepository
      .observeAttendanceForDate(currentUserId, todayKey)
      .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing today's attendance", rootError)
        emit(UiState.Error(rootError.message ?: "Failed to load today's attendance"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val selectedDateRecordsFlow: StateFlow<UiState<List<AttendanceRecord>>> =
    _selectedDateKey
      .flatMapLatest { dateKey ->
        if (dateKey == todayKey) {
          todayRecordsFlow
        } else {
          attendanceRepository
            .observeAttendanceForDate(currentUserId, dateKey)
            .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
            .catch { error ->
              val firestoreError =
                generateSequence(error) { it.cause }
                  .filterIsInstance<FirebaseFirestoreException>()
                  .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              val rootError = firestoreError ?: error
              Log.w(TAG, "Error observing attendance for $dateKey", rootError)
              emit(UiState.Error(rootError.message ?: "Failed to load attendance"))
            }
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val todayDashboardOverview: StateFlow<UiState<DailyAttendanceOverview>> =
    combine(studentsFlow, todayRecordsFlow, pendingOps) { stuState, recState, ops ->
        buildOverview(todayKey, stuState, recState, ops)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedDateOverview: StateFlow<UiState<DailyAttendanceOverview>> =
    combine(_selectedDateKey, studentsFlow, selectedDateRecordsFlow, pendingOps) {
        dateKey,
        stuState,
        recState,
        ops ->
        buildOverview(dateKey, stuState, recState, ops)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val selectedMonthRecordsFlow: StateFlow<UiState<List<AttendanceRecord>>> =
    _selectedMonthKey
      .flatMapLatest { monthKey ->
        val (startKey, endKey) = monthBounds(monthKey)
        attendanceRepository
          .observeAttendanceForDateRange(currentUserId, startKey, endKey)
          .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing monthly attendance for $monthKey", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load monthly attendance"))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedMonthOverview: StateFlow<UiState<MonthlyAttendanceOverview>> =
    combine(_selectedMonthKey, studentsFlow, selectedMonthRecordsFlow) { monthKey, stuState, recState ->
        buildMonthlyOverview(monthKey, stuState, recState)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val selectedYearRecordsFlow: StateFlow<UiState<List<AttendanceRecord>>> =
    _selectedYear
      .flatMapLatest { year ->
        attendanceRepository
          .observeAttendanceForDateRange(currentUserId, "$year-01-01", "$year-12-31")
          .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { UiState.Success(it) }
          .catch { error ->
            val firestoreError =
              generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing yearly attendance for $year", rootError)
            emit(UiState.Error(rootError.message ?: "Failed to load yearly attendance"))
          }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val selectedYearOverview: StateFlow<UiState<YearlyAttendanceOverview>> =
    combine(_selectedYear, studentsFlow, selectedYearRecordsFlow) { year, stuState, recState ->
        buildYearlyOverview(year, stuState, recState)
      }
      .flowOn(Dispatchers.Default)
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private fun buildOverview(
    dateKey: String,
    stuState: UiState<List<Student>>,
    recState: UiState<List<AttendanceRecord>>,
    ops: Map<Pair<String, String>, PendingAttendanceOp>,
  ): UiState<DailyAttendanceOverview> {
    if (stuState is UiState.Error) return UiState.Error(stuState.message)
    if (recState is UiState.Error) return UiState.Error(recState.message)
    if (stuState !is UiState.Success || recState !is UiState.Success) return UiState.Loading

    val recordByStudentId = recState.data.associateBy { it.studentId }

    val eligibleStudents =
      stuState.data
        .filter { student ->
          val startedBeforeOrOnDate = student.startDate.isBlank() || student.startDate <= dateKey
          val hasRecordOnDate = recordByStudentId.containsKey(student.id)
          val hasPending = ops.containsKey(dateKey to student.id)
          student.active && (startedBeforeOrOnDate || hasRecordOnDate || hasPending)
        }
        .sortedWith(naturalRollComparator)

    val items =
      eligibleStudents.map { student ->
        val record = recordByStudentId[student.id]
        val pending = ops[dateKey to student.id]
        val status =
          if (pending != null) {
            pending.status
          } else {
            record?.let { rec -> AttendanceStatus.entries.firstOrNull { it.name == rec.status } }
          }
        val effectiveRecord =
          when {
            pending != null && pending.status == null -> null
            pending != null && pending.notes != null ->
              record?.copy(status = pending.status?.name ?: record.status, notes = pending.notes)
                ?: AttendanceRecord(
                  id = "${dateKey}_${student.id}",
                  userId = currentUserId,
                  studentId = student.id,
                  studentName = student.name,
                  className = student.className,
                  dateKey = dateKey,
                  status = (pending.status ?: AttendanceStatus.ABSENT).name,
                  notes = pending.notes,
                )
            else -> record
          }
        StudentDailyAttendanceItem(
          student = student,
          record = effectiveRecord,
          status = status,
        )
      }

    val presentCount = items.count { it.status == AttendanceStatus.PRESENT }
    val absentCount = items.count { it.status == AttendanceStatus.ABSENT }
    val unmarkedCount = items.count { it.status == null }
    val markedTotal = presentCount + absentCount
    val ratePercent =
      if (markedTotal > 0) {
        ((presentCount.toDouble() / markedTotal.toDouble()) * 100.0).toInt().coerceIn(0, 100)
      } else {
        0
      }

    val lastMarkedAtMillis =
      recState.data.mapNotNull { it.updatedAt?.toDate()?.time }.maxOrNull()

    return UiState.Success(
      DailyAttendanceOverview(
        dateKey = dateKey,
        totalStudents = items.size,
        presentCount = presentCount,
        absentCount = absentCount,
        unmarkedCount = unmarkedCount,
        attendanceRatePercent = ratePercent,
        items = items,
        lastMarkedAtMillis = lastMarkedAtMillis,
      )
    )
  }

  private fun buildMonthlyOverview(
    monthKey: String,
    stuState: UiState<List<Student>>,
    recState: UiState<List<AttendanceRecord>>,
  ): UiState<MonthlyAttendanceOverview> {
    if (stuState is UiState.Error) return UiState.Error(stuState.message)
    if (recState is UiState.Error) return UiState.Error(recState.message)
    if (stuState !is UiState.Success || recState !is UiState.Success) return UiState.Loading

    val (_, monthEndKey) = monthBounds(monthKey)
    val recordsByStudentId = recState.data.groupBy { it.studentId }

    val eligibleStudents =
      stuState.data
        .filter { student ->
          val startedInOrBeforeMonth = student.startDate.isBlank() || student.startDate <= monthEndKey
          val hasRecordInMonth = recordsByStudentId.containsKey(student.id)
          student.active && (startedInOrBeforeMonth || hasRecordInMonth)
        }
        .sortedWith(naturalRollComparator)

    val summaries =
      eligibleStudents.map { student ->
        val studentRecords =
          (recordsByStudentId[student.id] ?: emptyList()).sortedBy { it.dateKey }
        val presentCount = studentRecords.count { it.status == AttendanceStatus.PRESENT.name }
        val absentCount = studentRecords.count { it.status == AttendanceStatus.ABSENT.name }
        val marked = presentCount + absentCount
        val ratePercent =
          if (marked > 0) {
            ((presentCount.toDouble() / marked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
          } else {
            0
          }
        StudentMonthlyAttendanceSummary(
          student = student,
          presentCount = presentCount,
          absentCount = absentCount,
          attendanceRatePercent = ratePercent,
          records = studentRecords,
        )
      }

    val totalClassDays = recState.data.mapNotNull { it.dateKey.takeIf(String::isNotBlank) }.distinct().size
    val totalPresent = summaries.sumOf { it.presentCount }
    val totalAbsent = summaries.sumOf { it.absentCount }
    val totalMarked = totalPresent + totalAbsent
    val avgRate =
      if (totalMarked > 0) {
        ((totalPresent.toDouble() / totalMarked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
      } else {
        0
      }

    return UiState.Success(
      MonthlyAttendanceOverview(
        monthKey = monthKey,
        totalClassDays = totalClassDays,
        totalPresent = totalPresent,
        totalAbsent = totalAbsent,
        averageRatePercent = avgRate,
        studentSummaries = summaries,
      )
    )
  }

  private fun buildYearlyOverview(
    year: Int,
    stuState: UiState<List<Student>>,
    recState: UiState<List<AttendanceRecord>>,
  ): UiState<YearlyAttendanceOverview> {
    if (stuState is UiState.Error) return UiState.Error(stuState.message)
    if (recState is UiState.Error) return UiState.Error(recState.message)
    if (stuState !is UiState.Success || recState !is UiState.Success) return UiState.Loading

    val yearEndKey = "$year-12-31"
    val recordsByStudentId = recState.data.groupBy { it.studentId }

    val eligibleStudents =
      stuState.data
        .filter { student ->
          val startedInOrBeforeYear = student.startDate.isBlank() || student.startDate <= yearEndKey
          val hasRecordInYear = recordsByStudentId.containsKey(student.id)
          student.active && (startedInOrBeforeYear || hasRecordInYear)
        }
        .sortedWith(naturalRollComparator)

    val summaries =
      eligibleStudents.map { student ->
        val studentRecords =
          (recordsByStudentId[student.id] ?: emptyList()).sortedBy { it.dateKey }
        val presentCount = studentRecords.count { it.status == AttendanceStatus.PRESENT.name }
        val absentCount = studentRecords.count { it.status == AttendanceStatus.ABSENT.name }
        val marked = presentCount + absentCount
        val ratePercent =
          if (marked > 0) {
            ((presentCount.toDouble() / marked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
          } else {
            0
          }
        StudentMonthlyAttendanceSummary(
          student = student,
          presentCount = presentCount,
          absentCount = absentCount,
          attendanceRatePercent = ratePercent,
          records = studentRecords,
        )
      }

    val totalClassDays = recState.data.mapNotNull { it.dateKey.takeIf(String::isNotBlank) }.distinct().size
    val totalPresent = summaries.sumOf { it.presentCount }
    val totalAbsent = summaries.sumOf { it.absentCount }
    val totalMarked = totalPresent + totalAbsent
    val avgRate =
      if (totalMarked > 0) {
        ((totalPresent.toDouble() / totalMarked.toDouble()) * 100.0).toInt().coerceIn(0, 100)
      } else {
        0
      }

    return UiState.Success(
      YearlyAttendanceOverview(
        year = year,
        totalClassDays = totalClassDays,
        totalPresent = totalPresent,
        totalAbsent = totalAbsent,
        averageRatePercent = avgRate,
        studentSummaries = summaries,
      )
    )
  }

  fun goToPreviousDay() {
    _selectedDateKey.value = shiftIsoDate(_selectedDateKey.value, -1)
  }

  fun goToNextDay() {
    _selectedDateKey.value = shiftIsoDate(_selectedDateKey.value, 1)
  }

  fun setDateKey(dateKey: String) {
    if (dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
      _selectedDateKey.value = dateKey
    }
  }

  fun goToToday() {
    _selectedDateKey.value = todayIsoDate()
  }

  fun goToPreviousMonth() {
    _selectedMonthKey.value = shiftMonthKey(_selectedMonthKey.value, -1)
  }

  fun goToNextMonth() {
    _selectedMonthKey.value = shiftMonthKey(_selectedMonthKey.value, 1)
  }

  fun setReportMonth(year: Int, month1to12: Int) {
    _selectedMonthKey.value = buildMonthKey(year, month1to12)
  }

  fun setReportMonthKey(monthKey: String) {
    if (monthKey.matches(Regex("^\\d{4}-\\d{2}$"))) {
      _selectedMonthKey.value = monthKey
    }
  }

  fun setReportYear(year: Int) {
    if (year in 2000..2100) {
      _selectedYear.value = year
    }
  }

  fun setClassFilter(className: String?) {
    _classFilter.value = className
  }

  fun setStatusFilter(filter: AttendanceFilterStatus) {
    _statusFilter.value = filter
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  init {
    viewModelScope.launch {
      combine(_selectedDateKey, selectedDateRecordsFlow) { dateKey, recState -> dateKey to recState }
        .collect { (dateKey, recState) ->
          if (recState is UiState.Success) {
            val serverByStudent = recState.data.associateBy { it.studentId }
            pendingOps.update { current ->
              if (current.isEmpty()) current
              else {
                current.filterNot { (key, op) ->
                  val (opDateKey, studentId) = key
                  op.confirmed &&
                    opDateKey == dateKey &&
                    isPendingMatchedByServer(op, serverByStudent[studentId])
                }
              }
            }
          }
        }
    }
  }

  private fun isPendingMatchedByServer(
    pending: PendingAttendanceOp,
    serverRecord: AttendanceRecord?,
  ): Boolean {
    if (pending.status == null) {
      return serverRecord == null
    }
    if (serverRecord == null) return false
    if (serverRecord.status != pending.status.name) return false
    return pending.notes == null || serverRecord.notes == pending.notes
  }

  private fun settlePendingOps(
    settledSeqs: Map<Pair<String, String>, Long>,
    succeeded: Boolean,
  ) {
    val currentDate = _selectedDateKey.value
    val serverByStudent =
      (selectedDateRecordsFlow.value as? UiState.Success)?.data?.associateBy { it.studentId }
    pendingOps.update { current ->
      val updated = current.toMutableMap()
      settledSeqs.forEach { (key, seq) ->
        val op = updated[key]
        if (op?.seq == seq) {
          if (!succeeded) {
            updated.remove(key)
          } else {
            val confirmedOp = op.copy(confirmed = true)
            val (opDateKey, studentId) = key
            val alreadyMatched =
              opDateKey == currentDate &&
                serverByStudent != null &&
                isPendingMatchedByServer(confirmedOp, serverByStudent[studentId])
            if (alreadyMatched) {
              updated.remove(key)
            } else {
              updated[key] = confirmedOp
            }
          }
        }
      }
      updated
    }
  }

  fun toggleStudentAttendance(
    item: StudentDailyAttendanceItem,
    targetStatus: AttendanceStatus,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    val dateKey = _selectedDateKey.value
    val key = dateKey to item.student.id
    val nextStatus = if (item.status == targetStatus) null else targetStatus
    val seq = ++nextOpSeq
    pendingOps.update { current ->
      current + (key to PendingAttendanceOp(seq = seq, status = nextStatus, notes = item.record?.notes))
    }

    viewModelScope.launch {
      val res =
        if (nextStatus == null) {
          attendanceRepository.clearStudentAttendance(
            userId = currentUserId,
            studentId = item.student.id,
            dateKey = dateKey,
          )
        } else {
          attendanceRepository.setStudentAttendance(
            userId = currentUserId,
            studentId = item.student.id,
            studentName = item.student.name,
            className = item.student.className,
            dateKey = dateKey,
            status = nextStatus,
            notes = item.record?.notes.orEmpty(),
            knownExists = item.record != null,
          )
        }
      settlePendingOps(mapOf(key to seq), res.isSuccess)
      onResult(res)
    }
  }

  fun saveAttendanceWithNote(
    item: StudentDailyAttendanceItem,
    status: AttendanceStatus,
    notes: String,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    val dateKey = _selectedDateKey.value
    val key = dateKey to item.student.id
    val cleanNotes = notes.trim().take(200)
    val seq = ++nextOpSeq
    pendingOps.update { current ->
      current + (key to PendingAttendanceOp(seq = seq, status = status, notes = cleanNotes))
    }

    viewModelScope.launch {
      val res =
        attendanceRepository.setStudentAttendance(
          userId = currentUserId,
          studentId = item.student.id,
          studentName = item.student.name,
          className = item.student.className,
          dateKey = dateKey,
          status = status,
          notes = cleanNotes,
          knownExists = item.record != null,
        )
      settlePendingOps(mapOf(key to seq), res.isSuccess)
      onResult(res)
    }
  }

  fun markAllVisible(
    students: List<Student>,
    status: AttendanceStatus,
    onResult: (Result<WriteOutcome>) -> Unit,
  ) {
    if (students.isEmpty()) {
      onResult(Result.success(WriteOutcome.SYNCED))
      return
    }
    val dateKey = _selectedDateKey.value
    val knownRecordedStudentIds =
      (selectedDateOverview.value as? UiState.Success)
        ?.data
        ?.items
        ?.filter { it.record != null }
        ?.map { it.student.id }
        ?.toSet()
    val batchSeqs = HashMap<Pair<String, String>, Long>(students.size)
    pendingOps.update { current ->
      val updated = current.toMutableMap()
      students.forEach { student ->
        val key = dateKey to student.id
        val seq = ++nextOpSeq
        batchSeqs[key] = seq
        updated[key] = PendingAttendanceOp(seq = seq, status = status, notes = "")
      }
      updated
    }

    viewModelScope.launch {
      _isSaving.value = true
      val res =
        attendanceRepository.markBatchAttendance(
          userId = currentUserId,
          students = students,
          dateKey = dateKey,
          status = status,
          knownRecordedStudentIds = knownRecordedStudentIds,
        )
      settlePendingOps(batchSeqs, res.isSuccess)
      _isSaving.value = false
      onResult(res)
    }
  }

  private companion object {
    const val TAG = "AttendanceVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
