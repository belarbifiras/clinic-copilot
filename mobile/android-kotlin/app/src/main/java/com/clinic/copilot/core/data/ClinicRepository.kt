package com.clinic.copilot.core.data

import com.clinic.copilot.core.model.LocalNotification
import com.clinic.copilot.core.model.LocalRendezVous
import com.clinic.copilot.core.model.NotificationType
import com.clinic.copilot.core.model.StatutRdv
import com.clinic.copilot.core.network.BookAppointmentRequest
import com.clinic.copilot.core.network.ClinicApiService
import com.clinic.copilot.core.network.CreateReviewRequest
import com.clinic.copilot.core.network.DoctorSummaryDto
import com.clinic.copilot.core.network.PatientProfileDto
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.feature.appointments.domain.DocumentMedical
import com.clinic.copilot.feature.appointments.domain.StatutPrise
import com.clinic.copilot.feature.appointments.domain.TraitementPilulier
import com.clinic.copilot.feature.doctors.domain.Doctor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Dépôt central connecté à l'API Gateway (`ClinicApiService`).
 */
@Singleton
class ClinicRepository @Inject constructor(
    private val api: ClinicApiService,
    private val tokenProvider: SessionTokenProvider,
) {
    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors.asStateFlow()

    private val _rendezVous = MutableStateFlow<List<LocalRendezVous>>(emptyList())
    val rendezVous: StateFlow<List<LocalRendezVous>> = _rendezVous.asStateFlow()

    private val _traitements = MutableStateFlow<List<TraitementPilulier>>(emptyList())
    val traitements: StateFlow<List<TraitementPilulier>> = _traitements.asStateFlow()

    private val _documents = MutableStateFlow<List<DocumentMedical>>(emptyList())
    val documents: StateFlow<List<DocumentMedical>> = _documents.asStateFlow()

    private val _notifications = MutableStateFlow<List<LocalNotification>>(emptyList())
    val notifications: StateFlow<List<LocalNotification>> = _notifications.asStateFlow()

    private val _patientProfile = MutableStateFlow<PatientProfileDto?>(null)
    val patientProfile: StateFlow<PatientProfileDto?> = _patientProfile.asStateFlow()

    fun prenomUtilisateur(): String =
        _patientProfile.value?.firstName?.takeIf { it.isNotBlank() }
            ?: tokenProvider.prenom.takeIf { it.isNotBlank() }
            ?: "Patient"

    fun nomCompletUtilisateur(): String {
        val p = _patientProfile.value
        val full = listOfNotNull(p?.firstName, p?.lastName).joinToString(" ").trim()
        if (full.isNotBlank()) return full
        return listOf(tokenProvider.prenom, tokenProvider.nom).filter { it.isNotBlank() }.joinToString(" ")
            .ifBlank { tokenProvider.email.ifBlank { "Patient" } }
    }

    fun emailUtilisateur(): String = tokenProvider.email

    suspend fun chargerAnnuaireMedecins() {
        try {
            val page = api.getDoctors(page = 0, size = 30)
            _doctors.value = page.content.map { it.toDoctor() }
        } catch (_: Exception) {
            // Conserve la liste actuelle en cas d'indisponibilité réseau
        }
    }

    suspend fun chargerDonneesPatient() {
        try {
            _patientProfile.value = api.getMyPatientProfile()
        } catch (_: Exception) { }

        val numericPatientId = tokenProvider.obtenirUtilisateurId().hashCode().toLong().let {
            if (it == 0L) 1L else kotlin.math.abs(it)
        }
        try {
            val appts = api.getPatientAppointments(numericPatientId)
            _rendezVous.value = appts.map { dto ->
                val statut = when (dto.status.uppercase()) {
                    "CANCELLED" -> StatutRdv.ANNULE
                    "COMPLETED" -> StatutRdv.PASSE
                    else -> StatutRdv.A_VENIR
                }
                val datePart = dto.startTime.take(10).ifBlank { "—" }
                val timePart = if (dto.startTime.length >= 16) dto.startTime.substring(11, 16) else "—"
                LocalRendezVous(
                    id = dto.id.toString(),
                    doctorId = dto.doctorId.toString(),
                    nomMedecin = "Médecin #${dto.doctorId}",
                    specialite = "",
                    dateTexte = datePart,
                    heure = timePart,
                    lieu = "Cabinet",
                    motif = dto.reason ?: "Consultation",
                    teleconsultation = false,
                    statut = statut,
                )
            }
        } catch (_: Exception) { }

        chargerNotifications()
    }

    suspend fun chargerNotifications() {
        try {
            val list = api.getNotifications()
            _notifications.value = list.map { dto ->
                val nType = when {
                    dto.type.contains("REMINDER", ignoreCase = true) -> NotificationType.PILULIER
                    dto.type.contains("TRIAGE", ignoreCase = true) -> NotificationType.TRIAGE
                    dto.type.contains("CHAT", ignoreCase = true) || dto.type.contains("MESSAGE", ignoreCase = true) -> NotificationType.MESSAGE
                    else -> NotificationType.RAPPEL_RDV
                }
                LocalNotification(
                    id = dto.id,
                    titre = dto.title,
                    message = dto.message,
                    dateTexte = dto.createdAt.take(10).ifBlank { "Aujourd'hui" },
                    type = nType,
                    estLue = dto.seen,
                )
            }
        } catch (_: Exception) { }
    }

    suspend fun reserverRdv(
        doctor: Doctor,
        dateTexte: String,
        heure: String,
        motif: String,
        teleconsultation: Boolean,
    ) {
        val numericDoctorId = doctor.id.toLongOrNull() ?: kotlin.math.abs(doctor.id.hashCode().toLong())
        val numericPatientId = tokenProvider.obtenirUtilisateurId().toLongOrNull()
            ?: kotlin.math.abs(tokenProvider.obtenirUtilisateurId().hashCode().toLong()).coerceAtLeast(1L)
        try {
            api.bookAppointment(
                BookAppointmentRequest(
                    patientId = numericPatientId,
                    doctorId = numericDoctorId,
                    timeSlotId = 1L,
                    reason = motif,
                ),
            )
            chargerDonneesPatient()
        } catch (_: Exception) {
            val local = LocalRendezVous(
                id = System.currentTimeMillis().toString(),
                doctorId = doctor.id,
                nomMedecin = doctor.nomComplet,
                specialite = doctor.specialite,
                dateTexte = dateTexte,
                heure = heure,
                lieu = if (teleconsultation) "Téléconsultation" else doctor.adresse,
                motif = motif,
                teleconsultation = teleconsultation,
                statut = StatutRdv.A_VENIR,
            )
            _rendezVous.value = listOf(local) + _rendezVous.value
        }
    }

    suspend fun annulerRdv(rdvId: String) {
        rdvId.toLongOrNull()?.let { numericId ->
            try {
                api.cancelAppointment(numericId)
            } catch (_: Exception) { }
        }
        _rendezVous.value = _rendezVous.value.map {
            if (it.id == rdvId) it.copy(statut = StatutRdv.ANNULE) else it
        }
    }

    suspend fun noterRdv(rdv: LocalRendezVous, note: Int, commentaire: String) {
        try {
            api.createReview(
                CreateReviewRequest(
                    doctorId = rdv.doctorId,
                    rating = note,
                    comment = commentaire,
                    authorName = nomCompletUtilisateur(),
                ),
            )
        } catch (_: Exception) { }
        _rendezVous.value = _rendezVous.value.map {
            if (it.id == rdv.id) it.copy(aUnAvis = true, notePatient = note, noteAttribuee = note, avisLaisse = commentaire) else it
        }
    }

    suspend fun marquerNotificationLue(id: String) {
        try {
            api.markNotificationRead(id)
        } catch (_: Exception) { }
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(estLue = true) else it
        }
    }

    suspend fun toutMarquerNotificationsLues() {
        try {
            api.markAllNotificationsRead()
        } catch (_: Exception) { }
        _notifications.value = _notifications.value.map { it.copy(estLue = true) }
    }

    fun validerPriseMedicament(id: String) {
        _traitements.value = _traitements.value.map {
            if (it.id == id) it.copy(statutPrise = StatutPrise.PRIS) else it
        }
    }

    fun seDeconnecter() {
        tokenProvider.effacerSession()
        _rendezVous.value = emptyList()
        _notifications.value = emptyList()
        _patientProfile.value = null
    }

    private fun DoctorSummaryDto.toDoctor(): Doctor {
        val fullName = listOfNotNull(title, firstName, lastName).joinToString(" ").trim()
        val primarySpec = specialties.firstOrNull { it.primary }?.name
            ?: specialties.firstOrNull()?.name
            ?: "Médecine générale"
        val fullAddress = listOfNotNull(addressLine, city, governorate).filter { it.isNotBlank() }.joinToString(", ")
        return Doctor(
            id = id,
            nomComplet = fullName.ifBlank { "Médecin" },
            specialite = primarySpec,
            adresse = fullAddress.ifBlank { "Tunisie" },
            bio = bio ?: "Praticien vérifié sur Clinic Copilot.",
            mapX = ((longitude ?: 10.18) - 9.5).toFloat().coerceIn(0.1f, 0.9f),
            mapY = (1.0 - ((latitude ?: 36.8) - 34.0) / 3.5).toFloat().coerceIn(0.1f, 0.9f),
        )
    }
}
