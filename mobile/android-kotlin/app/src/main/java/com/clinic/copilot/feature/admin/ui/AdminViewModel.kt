package com.clinic.copilot.feature.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicLocalDatabase
import com.clinic.copilot.core.data.LocalAuditEntry
import com.clinic.copilot.core.data.LocalRendezVous
import com.clinic.copilot.core.data.StatutRdv
import com.clinic.copilot.core.data.UserAccount
import com.clinic.copilot.feature.admin.domain.AdminAuditFilter
import com.clinic.copilot.feature.admin.domain.AdminDoctorFilter
import com.clinic.copilot.feature.admin.domain.AdminReviewFilter
import com.clinic.copilot.feature.admin.domain.AdminReviewItem
import com.clinic.copilot.feature.admin.domain.AdminTab
import com.clinic.copilot.feature.admin.domain.AdminUserRoleFilter
import com.clinic.copilot.feature.doctors.domain.Doctor
import com.clinic.copilot.feature.doctors.domain.StatutVerification
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val adminAccount: UserAccount? = null,
    val selectedTab: AdminTab = AdminTab.DASHBOARD,
    // Médecins
    val allDoctors: List<Doctor> = emptyList(),
    val doctorFilter: AdminDoctorFilter = AdminDoctorFilter.EN_ATTENTE,
    val doctorQuery: String = "",
    val selectedDoctorForReview: Doctor? = null,
    val showDiplomaPreviewFor: Doctor? = null,
    // Utilisateurs
    val allUsers: List<UserAccount> = emptyList(),
    val userRoleFilter: AdminUserRoleFilter = AdminUserRoleFilter.TOUS,
    val userQuery: String = "",
    val userPendingToggle: UserAccount? = null,
    val showCreateUserDialog: Boolean = false,
    val createUserError: String? = null,
    // Avis
    val allReviews: List<AdminReviewItem> = emptyList(),
    val reviewFilter: AdminReviewFilter = AdminReviewFilter.SIGNALES,
    val reviewQuery: String = "",
    val reviewTargetToHide: AdminReviewItem? = null,
    // Audit
    val allAuditLogs: List<LocalAuditEntry> = emptyList(),
    val auditFilter: AdminAuditFilter = AdminAuditFilter.TOUT,
    val auditQuery: String = "",
    val showCsvExportDialog: Boolean = false,
    // RDV supervision
    val allAppointments: List<LocalRendezVous> = emptyList(),
    val showAppointmentsDialog: Boolean = false,
    // Profil admin & feedback
    val showAdminProfileDialog: Boolean = false,
    val feedbackMessage: String? = null,
    val estDeconnecte: Boolean = false,
) {
    val pendingDoctorsCount: Int
        get() = allDoctors.count { it.statutVerification == StatutVerification.EN_ATTENTE }
    val verifiedDoctorsCount: Int
        get() = allDoctors.count { it.statutVerification == StatutVerification.VERIFIE }
    val rejectedDoctorsCount: Int
        get() = allDoctors.count { it.statutVerification == StatutVerification.REFUSE }

    val flaggedReviewsCount: Int
        get() = allReviews.count { it.review.estSignale && !it.review.estMasque }
    val hiddenReviewsCount: Int
        get() = allReviews.count { it.review.estMasque }
    val publishedReviewsCount: Int
        get() = allReviews.count { !it.review.estMasque }

    val activeUsersCount: Int
        get() = allUsers.count { it.estActif }
    val inactiveUsersCount: Int
        get() = allUsers.count { !it.estActif }

    val filteredDoctors: List<Doctor>
        get() {
            val q = doctorQuery.trim().lowercase()
            return allDoctors.filter { d ->
                val matchStatut = doctorFilter.statut == null || d.statutVerification == doctorFilter.statut
                val matchQuery = q.isEmpty() ||
                    d.nomComplet.lowercase().contains(q) ||
                    d.specialite.lowercase().contains(q) ||
                    d.numeroOrdre.lowercase().contains(q) ||
                    d.adresse.lowercase().contains(q)
                matchStatut && matchQuery
            }
        }

    val filteredUsers: List<UserAccount>
        get() {
            val q = userQuery.trim().lowercase()
            return allUsers.filter { u ->
                val matchRole = userRoleFilter.roleCode == null || u.role == userRoleFilter.roleCode
                val matchQuery = q.isEmpty() ||
                    "${u.prenom} ${u.nom}".lowercase().contains(q) ||
                    u.email.lowercase().contains(q)
                matchRole && matchQuery
            }
        }

    val filteredReviews: List<AdminReviewItem>
        get() {
            val q = reviewQuery.trim().lowercase()
            return allReviews.filter { item ->
                val r = item.review
                val matchFilter = when (reviewFilter) {
                    AdminReviewFilter.SIGNALES -> r.estSignale && !r.estMasque
                    AdminReviewFilter.PUBLIES -> !r.estMasque
                    AdminReviewFilter.MASQUES -> r.estMasque
                    AdminReviewFilter.TOUS -> true
                }
                val matchQuery = q.isEmpty() ||
                    r.auteur.lowercase().contains(q) ||
                    r.commentaire.lowercase().contains(q) ||
                    item.doctorName.lowercase().contains(q)
                matchFilter && matchQuery
            }
        }

    val filteredAuditLogs: List<LocalAuditEntry>
        get() {
            val q = auditQuery.trim().lowercase()
            return allAuditLogs.filter { e ->
                val matchKind = auditFilter.kind == null || e.kind == auditFilter.kind
                val matchQuery = q.isEmpty() ||
                    e.action.lowercase().contains(q) ||
                    e.cible.lowercase().contains(q) ||
                    e.acteur.lowercase().contains(q)
                matchKind && matchQuery
            }
        }

    val activeAppointmentsCount: Int
        get() = allAppointments.count { it.statut == StatutRdv.A_VENIR }
}

/**
 * ViewModel complet de l'Espace Administrateur Mobile.
 * Connecté de manière réactive à [ClinicLocalDatabase].
 */
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val database: ClinicLocalDatabase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                database.currentUser,
                database.doctors,
                database.users,
                database.auditLogs,
                database.rendezVous,
            ) { current, docs, users, logs, rdvs ->
                val reviewItems = docs.flatMap { doc ->
                    doc.avis.map { rev ->
                        AdminReviewItem(
                            doctorId = doc.id,
                            doctorName = doc.nomComplet,
                            doctorSpecialite = doc.specialite,
                            review = rev,
                        )
                    }
                }
                CombinedAdminData(current, docs, users, reviewItems, logs, rdvs)
            }.collect { data ->
                _uiState.update { state ->
                    val refreshedSelectedDoc = state.selectedDoctorForReview?.let { sel ->
                        data.docs.firstOrNull { it.id == sel.id }
                    }
                    state.copy(
                        adminAccount = data.currentUser,
                        allDoctors = data.docs,
                        allUsers = data.users,
                        allReviews = data.reviews,
                        allAuditLogs = data.logs,
                        allAppointments = data.rdvs,
                        selectedDoctorForReview = refreshedSelectedDoc,
                    )
                }
            }
        }
    }

    // ── Navigation interne ──────────────────────────────────────────────────
    fun selectTab(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectDoctorsTabWithFilter(filter: AdminDoctorFilter) {
        _uiState.update { it.copy(selectedTab = AdminTab.DOCTORS, doctorFilter = filter) }
    }

    fun selectReviewsTabWithFilter(filter: AdminReviewFilter) {
        _uiState.update { it.copy(selectedTab = AdminTab.REVIEWS, reviewFilter = filter) }
    }

    // ── Vérification des médecins ───────────────────────────────────────────
    fun setDoctorFilter(filter: AdminDoctorFilter) {
        _uiState.update { it.copy(doctorFilter = filter) }
    }

    fun setDoctorQuery(query: String) {
        _uiState.update { it.copy(doctorQuery = query) }
    }

    fun openDoctorVerification(doctor: Doctor) {
        _uiState.update { it.copy(selectedDoctorForReview = doctor) }
    }

    fun closeDoctorVerification() {
        _uiState.update { it.copy(selectedDoctorForReview = null, showDiplomaPreviewFor = null) }
    }

    fun openDiplomaPreview(doctor: Doctor) {
        _uiState.update { it.copy(showDiplomaPreviewFor = doctor) }
    }

    fun closeDiplomaPreview() {
        _uiState.update { it.copy(showDiplomaPreviewFor = null) }
    }

    fun validerDiplome(doctor: Doctor) {
        database.validerDiplomeMedecin(doctor.id)
        _uiState.update {
            it.copy(
                feedbackMessage = "Diplôme de ${doctor.nomComplet} validé. Profil publié dans l'annuaire.",
            )
        }
    }

    fun refuserDiplome(doctor: Doctor, motif: String) {
        if (motif.isBlank()) {
            _uiState.update { it.copy(feedbackMessage = "Veuillez indiquer un motif de refus.") }
            return
        }
        database.refuserDiplomeMedecin(doctor.id, motif)
        _uiState.update {
            it.copy(
                feedbackMessage = "Diplôme de ${doctor.nomComplet} refusé.",
            )
        }
    }

    fun basculerStatutMedecin(doctor: Doctor) {
        database.basculerStatutMedecin(doctor.id)
        val msg = if (doctor.estActif) {
            "Compte de ${doctor.nomComplet} suspendu (masqué de l'annuaire)."
        } else {
            "Compte de ${doctor.nomComplet} réactivé."
        }
        _uiState.update { it.copy(feedbackMessage = msg) }
    }

    // ── Gestion des utilisateurs ────────────────────────────────────────────
    fun setUserRoleFilter(filter: AdminUserRoleFilter) {
        _uiState.update { it.copy(userRoleFilter = filter) }
    }

    fun setUserQuery(query: String) {
        _uiState.update { it.copy(userQuery = query) }
    }

    fun requestToggleUser(user: UserAccount) {
        _uiState.update { it.copy(userPendingToggle = user) }
    }

    fun cancelToggleUser() {
        _uiState.update { it.copy(userPendingToggle = null) }
    }

    fun confirmToggleUser() {
        val u = _uiState.value.userPendingToggle ?: return
        database.basculerStatutUtilisateur(u.id)
        val actionText = if (u.estActif) "désactivé" else "réactivé"
        _uiState.update {
            it.copy(
                userPendingToggle = null,
                feedbackMessage = "Compte de ${u.prenom} ${u.nom} $actionText.",
            )
        }
    }

    fun openCreateUserDialog() {
        _uiState.update { it.copy(showCreateUserDialog = true, createUserError = null) }
    }

    fun closeCreateUserDialog() {
        _uiState.update { it.copy(showCreateUserDialog = false, createUserError = null) }
    }

    fun creerUtilisateur(prenom: String, nom: String, email: String, role: String, motDePasse: String) {
        val erreur = database.creerUtilisateurAdmin(prenom, nom, email, role, motDePasse)
        if (erreur != null) {
            _uiState.update { it.copy(createUserError = erreur) }
        } else {
            _uiState.update {
                it.copy(
                    showCreateUserDialog = false,
                    createUserError = null,
                    feedbackMessage = "Compte $role créé pour $prenom $nom.",
                )
            }
        }
    }

    // ── Modération des avis ─────────────────────────────────────────────────
    fun setReviewFilter(filter: AdminReviewFilter) {
        _uiState.update { it.copy(reviewFilter = filter) }
    }

    fun setReviewQuery(query: String) {
        _uiState.update { it.copy(reviewQuery = query) }
    }

    fun openHideReviewDialog(item: AdminReviewItem) {
        _uiState.update { it.copy(reviewTargetToHide = item) }
    }

    fun closeHideReviewDialog() {
        _uiState.update { it.copy(reviewTargetToHide = null) }
    }

    fun confirmHideReview(motif: String) {
        val item = _uiState.value.reviewTargetToHide ?: return
        database.masquerAvis(item.doctorId, item.review.id, motif)
        _uiState.update {
            it.copy(
                reviewTargetToHide = null,
                feedbackMessage = "Avis de ${item.review.auteur} masqué de l'annuaire.",
            )
        }
    }

    fun retablirAvis(item: AdminReviewItem) {
        database.retablirAvis(item.doctorId, item.review.id)
        _uiState.update { it.copy(feedbackMessage = "Avis de ${item.review.auteur} rétabli.") }
    }

    fun ignorerSignalement(item: AdminReviewItem) {
        database.ignorerSignalementAvis(item.doctorId, item.review.id)
        _uiState.update { it.copy(feedbackMessage = "Signalement classé sans suite.") }
    }

    // ── Journal d'audit ─────────────────────────────────────────────────────
    fun setAuditFilter(filter: AdminAuditFilter) {
        _uiState.update { it.copy(auditFilter = filter) }
    }

    fun setAuditQuery(query: String) {
        _uiState.update { it.copy(auditQuery = query) }
    }

    fun toggleCsvExportDialog(show: Boolean) {
        _uiState.update { it.copy(showCsvExportDialog = show) }
    }

    fun buildAuditCsv(): String {
        val header = "Date;Heure;Acteur;Catégorie;Action;Cible"
        val rows = _uiState.value.filteredAuditLogs.joinToString("\n") { e ->
            "\"${e.dateGroupe}\";\"${e.heure}\";\"${e.acteur}\";\"${e.kind.libelle}\";\"${e.action}\";\"${e.cible.replace("\"", "\"\"")}\""
        }
        return "$header\n$rows"
    }

    // ── Supervision des Rendez-vous ─────────────────────────────────────────
    fun toggleAppointmentsDialog(show: Boolean) {
        _uiState.update { it.copy(showAppointmentsDialog = show) }
    }

    fun annulerRdvAdmin(rdvId: String) {
        database.annulerRdv(rdvId)
        _uiState.update { it.copy(feedbackMessage = "Rendez-vous annulé par l'administration.") }
    }

    fun cloreRdvAdmin(rdvId: String) {
        database.marquerRdvTermine(rdvId)
        _uiState.update { it.copy(feedbackMessage = "Rendez-vous marqué comme terminé.") }
    }

    // ── Profil Admin & Déconnexion ──────────────────────────────────────────
    fun toggleAdminProfileDialog(show: Boolean) {
        _uiState.update { it.copy(showAdminProfileDialog = show) }
    }

    fun seDeconnecter() {
        database.seDeconnecter()
        _uiState.update { it.copy(showAdminProfileDialog = false, estDeconnecte = true) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    private data class CombinedAdminData(
        val currentUser: UserAccount?,
        val docs: List<Doctor>,
        val users: List<UserAccount>,
        val reviews: List<AdminReviewItem>,
        val logs: List<LocalAuditEntry>,
        val rdvs: List<LocalRendezVous>,
    )
}
