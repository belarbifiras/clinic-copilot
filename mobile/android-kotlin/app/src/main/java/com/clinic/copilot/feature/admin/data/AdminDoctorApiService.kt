package com.clinic.copilot.feature.admin.data

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface AdminDoctorApiService {
    @GET("api/admin/doctors")
    suspend fun getDoctors(
        @Query("verificationStatus") verificationStatus: String = "PENDING",
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 100,
    ): AdminDoctorPageDto

    @GET("api/admin/doctors/{id}")
    suspend fun getDoctorDetail(@Path("id") id: String): AdminDoctorDetailDto

    @PATCH("api/admin/diplomas/{id}/verification")
    suspend fun reviewDiploma(
        @Path("id") id: String,
        @Body request: ReviewAdminDiplomaRequest,
    ): AdminDoctorDetailDto

    @Streaming
    @GET("api/admin/diplomas/{id}/file")
    suspend fun downloadDiploma(@Path("id") id: String): ResponseBody
}

data class AdminDoctorPageDto(
    val content: List<AdminDoctorSummaryDto> = emptyList(),
)

data class AdminDoctorSummaryDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val licenseNumber: String = "",
    val city: String? = null,
    val verificationStatus: String = "PENDING",
)

data class AdminDoctorDetailDto(
    val userId: String = "",
    val profile: AdminDoctorProfileDto = AdminDoctorProfileDto(),
    val diplomas: List<AdminDiplomaDto> = emptyList(),
)

data class AdminDoctorProfileDto(
    val id: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val licenseNumber: String = "",
    val city: String? = null,
    val verificationStatus: String = "PENDING",
)

data class AdminDiplomaDto(
    val id: String = "",
    val title: String = "",
    val originalFilename: String = "",
    val status: String = "PENDING",
    val rejectionReason: String? = null,
)

data class ReviewAdminDiplomaRequest(
    val decision: String,
    val reason: String? = null,
)
