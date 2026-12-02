package com.clinic.copilot.feature.doctor.data

import com.clinic.copilot.feature.doctor.domain.DoctorAppt
import com.clinic.copilot.feature.doctor.domain.DoctorDiploma
import com.clinic.copilot.feature.doctor.domain.DoctorProfile
import com.clinic.copilot.feature.doctor.domain.DoctorReviewItem
import com.clinic.copilot.feature.doctor.domain.DoctorSpaceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DoctorSpaceRepositoryImpl @Inject constructor(
    private val api: DoctorSpaceApiService,
) : DoctorSpaceRepository {

    override suspend fun getMyProfile(): Result<DoctorProfile> = runCatching {
        api.getMyProfile().toDomain()
    }

    override suspend fun updateMyProfile(
        firstName: String,
        lastName: String,
        title: String?,
        bio: String?,
        licenseNumber: String,
        phone: String?,
        addressLine: String?,
        city: String?,
    ): Result<DoctorProfile> = runCatching {
        api.updateMyProfile(
            UpdateDoctorProfileRequest(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                title = title?.trim()?.ifBlank { null },
                bio = bio?.trim()?.ifBlank { null },
                licenseNumber = licenseNumber.trim(),
                phone = phone?.trim()?.ifBlank { null },
                addressLine = addressLine?.trim()?.ifBlank { null },
                city = city?.trim()?.ifBlank { null },
            ),
        ).toDomain()
    }

    override suspend fun updateProfessionalStatus(status: String): Result<DoctorProfile> = runCatching {
        api.updateMyStatus(UpdateDoctorStatusRequest(status)).toDomain()
    }

    override suspend fun getDoctorAppointments(
        doctorId: String,
        fromIso: String,
        toIso: String,
    ): Result<List<DoctorAppt>> = runCatching {
        api.getDoctorAppointments(doctorId, fromIso, toIso).map { dto ->
            DoctorAppt(
                id = dto.id,
                patientId = dto.patientId,
                patientName = "Patient #${dto.patientId.take(6)}",
                startTime = dto.startTime,
                endTime = dto.endTime,
                status = dto.status,
                reason = dto.reason?.ifBlank { "Consultation" } ?: "Consultation",
            )
        }
    }

    override suspend fun updateAppointmentStatus(appointmentId: Long, status: String): Result<Unit> = runCatching {
        api.updateAppointmentStatus(appointmentId, status)
        Unit
    }

    override suspend fun cancelAppointment(appointmentId: Long, reason: String): Result<Unit> = runCatching {
        api.cancelAppointment(appointmentId, reason)
        Unit
    }

    override suspend fun getMyReviews(doctorId: String): Result<List<DoctorReviewItem>> = runCatching {
        api.getDoctorReviews(doctorId).content.map { r ->
            DoctorReviewItem(
                id = r.id,
                authorName = r.authorName,
                rating = r.rating,
                comment = r.comment.orEmpty(),
                createdAt = r.createdAt,
            )
        }
    }

    override suspend fun getMyDiplomas(): Result<List<DoctorDiploma>> = runCatching {
        api.getMyDiplomas().map { d ->
            DoctorDiploma(
                id = d.id,
                type = d.type,
                title = d.title,
                institution = d.institution,
                yearObtained = d.yearObtained,
                originalFilename = d.originalFilename,
                status = d.status,
                rejectionReason = d.rejectionReason,
            )
        }
    }

    override suspend fun deleteDiploma(id: String): Result<Unit> = runCatching {
        api.deleteDiploma(id)
    }

    private fun DoctorMeDto.toDomain() = DoctorProfile(
        id = id,
        firstName = firstName,
        lastName = lastName,
        title = title,
        bio = bio,
        licenseNumber = licenseNumber,
        yearsExperience = yearsExperience,
        phone = phone,
        addressLine = addressLine,
        city = city,
        governorate = governorate,
        postalCode = postalCode,
        verificationStatus = verificationStatus,
        professionalStatus = professionalStatus,
        specialties = specialties.map { it.name },
    )
}
