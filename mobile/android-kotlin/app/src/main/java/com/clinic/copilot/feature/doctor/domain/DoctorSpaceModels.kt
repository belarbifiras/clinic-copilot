package com.clinic.copilot.feature.doctor.domain

data class DoctorProfile(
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
    val specialties: List<String> = emptyList(),
) {
    val fullName: String
        get() = listOfNotNull(title, firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Docteur" }
}

data class DoctorAppt(
    val id: Long,
    val patientId: String,
    val patientName: String,
    val startTime: String,
    val endTime: String,
    val status: String,
    val reason: String,
)

data class DoctorPatientSummary(
    val id: String,
    val name: String,
    val lastVisit: String,
    val appointmentCount: Int,
    val nextVisit: String? = null,
)

data class DoctorReviewItem(
    val id: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: String,
)

data class DoctorDiploma(
    val id: String,
    val type: String,
    val title: String,
    val institution: String?,
    val yearObtained: Int?,
    val originalFilename: String,
    val status: String,
    val rejectionReason: String?,
)
