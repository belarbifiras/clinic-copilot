package com.clinic.copilot.core.network

import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrat Retrofit unifié vers l'API Gateway (`http://10.0.2.2:8080/`).
 */
interface ClinicApiService {

    @FormUrlEncoded
    @POST("realms/clinic/protocol/openid-connect/token")
    suspend fun loginKeycloak(
        @Field("grant_type") grantType: String = "password",
        @Field("client_id") clientId: String = "clinic-web",
        @Field("username") username: String,
        @Field("password") password: String,
    ): KeycloakTokenResponse

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterUserRequest): RegisterUserResponse

    @GET("api/directory/doctors")
    suspend fun getDoctors(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 30,
    ): PageDto<DoctorSummaryDto>

    @GET("api/patient-profiles/me")
    suspend fun getMyPatientProfile(): PatientProfileDto

    @retrofit2.http.PUT("api/patient-profiles/me")
    suspend fun updateMyPatientProfile(@Body request: UpdatePatientProfileRequest): PatientProfileDto

    @GET("api/appointments/patient/{patientId}")
    suspend fun getPatientAppointments(@Path("patientId") patientId: String): List<AppointmentDto>

    @GET("api/availability/doctors/{doctorId}/slots")
    suspend fun getDoctorSlots(
        @Path("doctorId") doctorId: String,
        @Query("date") date: String,
        @Query("status") status: String = "FREE",
    ): List<TimeSlotDto>

    @POST("api/appointments")
    suspend fun bookAppointment(@Body request: BookAppointmentRequest): AppointmentDto

    @POST("api/appointments/{id}/cancel")
    suspend fun cancelAppointment(
        @Path("id") id: Long,
        @Query("reason") reason: String = "Annulé depuis l'application mobile",
    ): AppointmentDto

    @GET("api/notifications")
    suspend fun getNotifications(): List<NotificationDto>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String)

    @PATCH("api/notifications/read-all")
    suspend fun markAllNotificationsRead()

    @POST("api/reviews")
    suspend fun createReview(@Body request: CreateReviewRequest)

    @POST("api/triage/sessions")
    suspend fun startTriage(@Body request: TriageStartRequest): TriageSessionDto

    @POST("api/triage/sessions/{id}/answers")
    suspend fun answerTriage(
        @Path("id") id: String,
        @Body request: TriageAnswerRequest,
    ): TriageSessionDto
}
