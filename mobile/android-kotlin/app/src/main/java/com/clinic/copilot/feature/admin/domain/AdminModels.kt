package com.clinic.copilot.feature.admin.domain

import com.clinic.copilot.core.data.AuditKind
import com.clinic.copilot.feature.doctors.domain.Review
import com.clinic.copilot.feature.doctors.domain.StatutVerification

/** Onglets principaux de la navigation basse de l'espace administrateur. */
enum class AdminTab(val label: String) {
    DASHBOARD("Tableau"),
    DOCTORS("Médecins"),
    USERS("Utilisateurs"),
    REVIEWS("Avis"),
    AUDIT("Audit"),
}

/** Filtres de vérification des médecins. */
enum class AdminDoctorFilter(val label: String, val statut: StatutVerification?) {
    EN_ATTENTE("En attente", StatutVerification.EN_ATTENTE),
    VERIFIE("Vérifiés", StatutVerification.VERIFIE),
    REFUSE("Refusés", StatutVerification.REFUSE),
    TOUS("Tous", null),
}

/** Filtres de rôle pour la gestion des utilisateurs. */
enum class AdminUserRoleFilter(val label: String, val roleCode: String?) {
    TOUS("Tous", null),
    PATIENTS("Patients", "PATIENT"),
    MEDECINS("Médecins", "DOCTOR"),
    ADMINS("Admins", "ADMIN"),
}

/** Filtres pour la modération des avis. */
enum class AdminReviewFilter(val label: String) {
    SIGNALES("Signalés"),
    TOUS("Tous"),
    PUBLIES("Publiés"),
    MASQUES("Masqués"),
}

/** Filtres par type d'événement pour le journal d'audit. */
enum class AdminAuditFilter(val label: String, val kind: AuditKind?) {
    TOUT("Tout", null),
    MEDECIN("Médecin", AuditKind.MEDECIN),
    AVIS("Avis", AuditKind.AVIS),
    COMPTE("Compte", AuditKind.UTILISATEUR),
    CONNEXION("Connexion", AuditKind.AUTH),
    RDV("RDV", AuditKind.RDV),
}

/** Avis patient enrichi avec l'identité du médecin ciblé pour la modération admin. */
data class AdminReviewItem(
    val doctorId: String,
    val doctorName: String,
    val doctorSpecialite: String,
    val review: Review,
)
