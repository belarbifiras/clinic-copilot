package com.clinic.copilot.data.remote.dto

import com.squareup.moshi.Json

data class CreerConversationRequest(
    @param:Json(name = "patientId") val patientId: String,
    @param:Json(name = "doctorId") val doctorId: String,
)
