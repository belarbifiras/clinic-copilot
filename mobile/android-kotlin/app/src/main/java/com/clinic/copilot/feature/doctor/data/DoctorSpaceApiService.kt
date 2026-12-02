package com.clinic.copilot.feature.doctor.data

import com.clinic.copilot.core.network.AppointmentDto
import com.clinic.copilot.core.network.PageDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface DoctorSpaceApiService {

    @GET("api/doctors/me")
    suspend fun getMyProfile(): DoctorMeDto

    @PUT("api/doctors/me")
    suspend fun updateMyProfile(@Body request: UpdateDoctorProfileRequest): DoctorMeDto

    @PATCH("api/doctors/me/status")
    suspend fun updateMyStatus(@Body request: UpdateDoctorStatusRequest): DoctorMeDto

    @GET("api/doctors/me/diplomas")
    suspend fun getMyDiplomas(): List<DoctorDiplomaDto>

    @DELETE("api/doctors/me/diplomas/{id}")
    suspend fun deleteDiploma(@Path("id") id: String)

    @GET("api/appointments/doctor/{doctorId}")
    suspend fun getDoctorAppointments(
        @Path("doctorId") doctorId: String,
        @Query("from") fromIso: String,
        @Query("to") toIso: String,
    ): List<AppointmentDto>

    @PATCH("api/appointments/{id}/status")
    suspend fun updateAppointmentStatus(
        @Path("id") id: Long,
        @Query("status") status: String,
    ): AppointmentDto

    @POST("api/appointments/{id}/cancel")
    suspend fun cancelAppointment(
        @Path("id") id: Long,
        @Query("reason") reason: String,
    ): AppointmentDto

    @GET("api/doctors/{id}/reviews")
    suspend fun getDoctorReviews(
        @Path("id") doctorId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 50,
    ): PageDto<DoctorReviewDto>
}
