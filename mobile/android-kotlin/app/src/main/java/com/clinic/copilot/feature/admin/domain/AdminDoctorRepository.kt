package com.clinic.copilot.feature.admin.domain

interface AdminDoctorRepository {
    suspend fun getPendingDoctors(): Result<List<AdminDoctorSummary>>

    suspend fun getDoctorDetail(id: String): Result<AdminDoctorDetail>

    suspend fun reviewDiploma(id: String, decision: String, reason: String? = null): Result<AdminDoctorDetail>

    suspend fun downloadDiploma(id: String, filename: String): Result<DownloadedAdminDiploma>
}
