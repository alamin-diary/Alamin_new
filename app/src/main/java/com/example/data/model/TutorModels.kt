package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Immutable
sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  @Immutable
  data class Success<T>(val data: T) : UiState<T>

  @Immutable
  data class Error(val message: String) : UiState<Nothing>
}

@Immutable
@Keep
@IgnoreExtraProperties
data class TeacherProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val teacherName: String = "",
  val qualification: String = "",
  val instituteName: String = "",
  val phone: String = "",
  val subjectSpecialty: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Immutable
@Keep
@IgnoreExtraProperties
data class TutorClass(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val defaultMonthlyFee: Long = 0L,
  val sortOrder: Int = 0,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class StudentGender {
  MALE,
  FEMALE,
}

@Immutable
@Keep
@IgnoreExtraProperties
data class Student(
  @DocumentId val id: String = "",
  val userId: String = "",
  val roll: String = "",
  val classId: String = "",
  val className: String = "",
  val name: String = "",
  val gender: String = StudentGender.MALE.name,
  val subject: String = "",
  val parentName: String = "",
  val fatherName: String = "",
  val motherName: String = "",
  val phone: String = "",
  val monthlyFee: Long = 0L,
  val startDate: String = "",
  val notes: String = "",
  val photoBase64: String = "",
  val active: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class PaymentMethod {
  CASH,
  BKASH,
  NAGAD,
  BANK,
  OTHER,
}

enum class StudentFeeStatus {
  PAID,
  PARTIAL,
  DUE,
}

@Immutable
@Keep
@IgnoreExtraProperties
data class FeePayment(
  @DocumentId val id: String = "",
  val userId: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val className: String = "",
  val monthKey: String = "",
  val amountPaid: Long = 0L,
  val paymentDate: String = "",
  val paymentMethod: String = PaymentMethod.CASH.name,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

enum class AttendanceStatus {
  PRESENT,
  ABSENT,
}

@Immutable
@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
  @DocumentId val id: String = "",
  val userId: String = "",
  val studentId: String = "",
  val studentName: String = "",
  val className: String = "",
  val dateKey: String = "",
  val status: String = AttendanceStatus.PRESENT.name,
  val notes: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

