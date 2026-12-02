package com.clinic.copilot.feature.admin.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.clinic.copilot.feature.admin.domain.AdminDiploma
import com.clinic.copilot.feature.admin.domain.AdminDoctorDetail
import com.clinic.copilot.feature.admin.domain.AdminDoctorRepository
import com.clinic.copilot.feature.admin.domain.AdminDoctorSummary
import com.clinic.copilot.feature.admin.domain.DownloadedAdminDiploma
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminDoctorRepositoryImpl @Inject constructor(
    private val api: AdminDoctorApiService,
    @ApplicationContext private val context: Context,
) : AdminDoctorRepository {

    override suspend fun getPendingDoctors(): Result<List<AdminDoctorSummary>> = runCatching {
        api.getDoctors().content.map { doctor ->
            AdminDoctorSummary(
                id = doctor.id,
                firstName = doctor.firstName,
                lastName = doctor.lastName,
                licenseNumber = doctor.licenseNumber,
                city = doctor.city,
                verificationStatus = doctor.verificationStatus,
            )
        }
    }

    override suspend fun getDoctorDetail(id: String): Result<AdminDoctorDetail> = runCatching {
        api.getDoctorDetail(id).toDomain()
    }

    override suspend fun reviewDiploma(
        id: String,
        decision: String,
        reason: String?,
    ): Result<AdminDoctorDetail> = runCatching {
        api.reviewDiploma(id, ReviewAdminDiplomaRequest(decision, reason)).toDomain()
    }

    override suspend fun downloadDiploma(id: String, filename: String): Result<DownloadedAdminDiploma> = runCatching {
        val response = api.downloadDiploma(id)
        val safeName = filename.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "justificatif_$id" }
        val directory = File(context.cacheDir, "admin-diplomas").apply { mkdirs() }
        val file = File(directory, "${id}_$safeName")
        response.byteStream().use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        val mimeType = response.contentType()?.toString()
            ?: when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                "jpg", "jpeg" -> "image/jpeg"
                "png" -> "image/png"
                else -> "application/octet-stream"
            }
        DownloadedAdminDiploma(file, mimeType)
    }

    private fun AdminDoctorDetailDto.toDomain() = AdminDoctorDetail(
        id = profile.id,
        firstName = profile.firstName,
        lastName = profile.lastName,
        licenseNumber = profile.licenseNumber,
        city = profile.city,
        verificationStatus = profile.verificationStatus,
        diplomas = diplomas.map { diploma ->
            AdminDiploma(
                id = diploma.id,
                title = diploma.title,
                originalFilename = diploma.originalFilename,
                status = diploma.status,
                rejectionReason = diploma.rejectionReason,
            )
        },
    )
}
