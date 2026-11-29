package com.clinic.copilot.core.model

enum class StatutRdv(val libelle: String) {
    A_VENIR("À venir"),
    PASSE("Passé"),
    ANNULE("Annulé"),
}

data class LocalRendezVous(
    val id: String,
    val doctorId: String,
    val nomMedecin: String,
    val specialite: String,
    val dateTexte: String,
    val heure: String,
    val lieu: String,
    val motif: String,
    val teleconsultation: Boolean,
    val statut: StatutRdv,
    val aUnAvis: Boolean = false,
    val notePatient: Int? = null,
    val noteAttribuee: Int? = null,
    val avisLaisse: String? = null,
)

enum class NotificationType { RAPPEL_RDV, PILULIER, TRIAGE, MESSAGE }

data class LocalNotification(
    val id: String,
    val titre: String,
    val message: String,
    val dateTexte: String,
    val type: NotificationType = NotificationType.RAPPEL_RDV,
    val estLue: Boolean = false,
)
