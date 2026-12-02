package com.clinic.copilot.feature.admin.domain

import java.io.File

data class AdminDoctorSummary(
    val id: String,
    val firstName: String,
    val lastName: String,
    val licenseNumber: String,
    val city: String?,
    val verificationStatus: String,
)

data class AdminDiploma(
    val id: String,
    val title: String,
    val originalFilename: String,
    val status: String,
    val rejectionReason: String?,
)

data class AdminDoctorDetail(
    val id: String,
    val firstName: String,
    val lastName: String,
    val licenseNumber: String,
    val city: String?,
    val verificationStatus: String,
    val diplomas: List<AdminDiploma>,
)

data class DownloadedAdminDiploma(
    val file: File,
    val mimeType: String,
)
