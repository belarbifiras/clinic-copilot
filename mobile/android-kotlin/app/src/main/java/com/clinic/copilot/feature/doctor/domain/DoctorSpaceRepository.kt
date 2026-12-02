package com.clinic.copilot.feature.doctor.domain

interface DoctorSpaceRepository {
    suspend fun getSpecialties(): Result<List<Pair<String, String>>>
    suspend fun createMyProfile(
        firstName: String,
        lastName: String,
        licenseNumber: String,
        phone: String?,
        addressLine: String?,
        city: String?,
        latitude: Double?,
        longitude: Double?,
    ): Result<DoctorProfile>
    suspend fun setSpecialties(specialtyCode: String): Result<DoctorProfile>
    suspend fun uploadDiploma(
        fileBytes: ByteArray,
        filename: String,
        mimeType: String,
        title: String,
    ): Result<DoctorDiploma>
    suspend fun getMyProfile(): Result<DoctorProfile>
    suspend fun updateMyProfile(
        firstName: String,
        lastName: String,
        title: String?,
        bio: String?,
        licenseNumber: String,
        phone: String?,
        addressLine: String?,
        city: String?,
    ): Result<DoctorProfile>
    suspend fun updateProfessionalStatus(status: String): Result<DoctorProfile>
    suspend fun getDoctorAppointments(doctorId: String, fromIso: String, toIso: String): Result<List<DoctorAppt>>
    suspend fun updateAppointmentStatus(appointmentId: Long, status: String): Result<Unit>
    suspend fun cancelAppointment(appointmentId: Long, reason: String): Result<Unit>
    suspend fun getMyReviews(doctorId: String): Result<List<DoctorReviewItem>>
    suspend fun getMyDiplomas(): Result<List<DoctorDiploma>>
    suspend fun deleteDiploma(id: String): Result<Unit>
}
