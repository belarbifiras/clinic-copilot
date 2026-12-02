package com.clinic.copilot.feature.doctor.data

import com.clinic.copilot.core.network.SpecialtySummaryDto

data class DoctorMeDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val title: String? = null,
    val bio: String? = null,
    val licenseNumber: String = "",
    val yearsExperience: Int? = null,
    val phone: String? = null,
    val addressLine: String? = null,
    val city: String? = null,
    val governorate: String? = null,
    val postalCode: String? = null,
    val verificationStatus: String = "PENDING",
    val professionalStatus: String = "ACTIVE",
    val specialties: List<SpecialtySummaryDto> = emptyList(),
)

data class UpdateDoctorProfileRequest(
    val firstName: String,
    val lastName: String,
    val title: String? = null,
    val bio: String? = null,
    val licenseNumber: String,
    val yearsExperience: Int? = null,
    val phone: String? = null,
    val addressLine: String? = null,
    val city: String? = null,
)

data class UpdateDoctorStatusRequest(
    val status: String,
)

data class DoctorReviewDto(
    val id: String = "",
    val rating: Int = 5,
    val comment: String? = null,
    val authorName: String = "Patient",
    val createdAt: String = "",
)

data class DoctorDiplomaDto(
    val id: String = "",
    val type: String = "DIPLOMA",
    val title: String = "",
    val institution: String? = null,
    val yearObtained: Int? = null,
    val originalFilename: String = "",
    val status: String = "PENDING",
    val rejectionReason: String? = null,
)
