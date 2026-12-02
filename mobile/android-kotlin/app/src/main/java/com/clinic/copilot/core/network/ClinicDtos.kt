package com.clinic.copilot.core.network

import com.squareup.moshi.Json

data class KeycloakTokenResponse(
    @Json(name = "access_token") val accessToken: String,
)

data class RegisterUserRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val dateOfBirth: String = "1995-01-01",
    val role: String = "PATIENT",
)

data class RegisterUserResponse(
    val id: String? = null,
    val email: String? = null,
)

data class PageDto<T>(
    val content: List<T> = emptyList(),
)

data class SpecialtySummaryDto(
    val code: String = "",
    val name: String = "",
    val primary: Boolean = false,
)

data class DoctorSummaryDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val title: String? = null,
    val bio: String? = null,
    val city: String? = null,
    val governorate: String? = null,
    val addressLine: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val yearsExperience: Int? = null,
    val specialties: List<SpecialtySummaryDto> = emptyList(),
)

data class PatientProfileDto(
    val id: String? = null,
    val userId: String? = null,
    val phoneNumber: String? = null,
    val address: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val bloodType: String? = null,
    val allergies: String? = null,
    val medicalHistory: String? = null,
)

data class UpdatePatientProfileRequest(
    val phoneNumber: String,
    val address: String,
)

data class AppointmentDto(
    val id: Long = 0,
    val patientId: String = "",
    val doctorId: String = "",
    val timeSlotId: Long? = null,
    val startTime: String = "",
    val endTime: String = "",
    val status: String = "PENDING",
    val reason: String? = null,
)

data class BookAppointmentRequest(
    val patientId: String,
    val doctorId: String,
    val timeSlotId: Long,
    val reason: String? = null,
)

data class TimeSlotDto(
    val id: Long = 0,
    val doctorId: String = "",
    val startTime: String = "",
    val endTime: String = "",
    val status: String = "FREE",
)

data class NotificationDto(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val message: String = "",
    val seen: Boolean = false,
    val createdAt: String = "",
)

data class CreateReviewRequest(
    val doctorId: String,
    val rating: Int,
    val comment: String,
    val authorName: String,
)

data class TriageStartRequest(
    val symptomsText: String,
)

data class TriageAnswerRequest(
    val questionId: String,
    val answer: String,
)

data class TriageQuestionDto(
    val id: String = "",
    val text: String = "",
    val options: List<String> = emptyList(),
)

data class TriageSessionDto(
    val id: String = "",
    val status: String = "",
    val urgencyLevel: String? = null,
    val recommendedSpecialty: String? = null,
    val advice: String? = null,
    val summary: String? = null,
    val nextQuestion: TriageQuestionDto? = null,
)
