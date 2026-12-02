package com.clinic.copilot.feature.doctor.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.data.ChatRepository
import com.clinic.copilot.feature.doctor.domain.DoctorAppt
import com.clinic.copilot.feature.doctor.domain.DoctorDiploma
import com.clinic.copilot.feature.doctor.domain.DoctorPatientSummary
import com.clinic.copilot.feature.doctor.domain.DoctorProfile
import com.clinic.copilot.feature.doctor.domain.DoctorReviewItem
import com.clinic.copilot.feature.doctor.domain.DoctorSpaceRepository
import com.clinic.copilot.feature.profile.data.ProfilePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class DoctorSpaceUiState(
    val isLoading: Boolean = true,
    val profile: DoctorProfile? = null,
    val appointments: List<DoctorAppt> = emptyList(),
    val patients: List<DoctorPatientSummary> = emptyList(),
    val reviews: List<DoctorReviewItem> = emptyList(),
    val diplomas: List<DoctorDiploma> = emptyList(),
    val feedback: String? = null,
    val error: String? = null,
    val estDeconnecte: Boolean = false,
)

@HiltViewModel
class DoctorSpaceViewModel @Inject constructor(
    private val doctorRepo: DoctorSpaceRepository,
    private val clinicRepo: ClinicRepository,
    private val chatRepository: ChatRepository,
    private val preferences: ProfilePreferences,
    private val tokenProvider: SessionTokenProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorSpaceUiState())
    val uiState: StateFlow<DoctorSpaceUiState> = _uiState.asStateFlow()

    init {
        chargerTout()
    }

    fun currentUserId(): String = tokenProvider.obtenirUtilisateurId().ifBlank { "doctor" }

    fun chargerTout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val profileRes = doctorRepo.getMyProfile()
            val profile = profileRes.getOrNull()
            if (profile == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Aucun profil médecin trouvé pour ce compte (${profileRes.exceptionOrNull()?.message ?: "erreur"}).",
                    )
                }
                return@launch
            }

            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val calFrom = Calendar.getInstance().apply { add(Calendar.MONTH, -2) }
            val calTo = Calendar.getInstance().apply { add(Calendar.MONTH, 3) }
            val appts = doctorRepo.getDoctorAppointments(
                doctorId = profile.id,
                fromIso = fmt.format(calFrom.time),
                toIso = fmt.format(calTo.time),
            ).getOrDefault(emptyList())

            val patients = appts.groupBy { it.patientId }.map { (pid, list) ->
                val sorted = list.sortedByDescending { it.startTime }
                DoctorPatientSummary(
                    id = pid,
                    name = sorted.first().patientName,
                    lastVisit = sorted.first().startTime.take(10),
                    appointmentCount = list.size,
                    nextVisit = list.firstOrNull { it.status == "BOOKED" || it.status == "RESCHEDULED" }?.startTime?.take(16),
                )
            }

            val reviews = doctorRepo.getMyReviews(profile.id).getOrDefault(emptyList())
            val diplomas = doctorRepo.getMyDiplomas().getOrDefault(emptyList())

            _uiState.update {
                it.copy(
                    isLoading = false,
                    profile = profile,
                    appointments = appts.sortedBy { a -> a.startTime },
                    patients = patients,
                    reviews = reviews,
                    diplomas = diplomas,
                )
            }
        }
    }

    fun marquerTermine(apptId: Long) {
        viewModelScope.launch {
            doctorRepo.updateAppointmentStatus(apptId, "COMPLETED").onSuccess {
                _uiState.update { state ->
                    state.copy(
                        appointments = state.appointments.map { if (it.id == apptId) it.copy(status = "COMPLETED") else it },
                        feedback = "Rendez-vous marqué comme terminé.",
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(feedback = e.message ?: "Erreur lors de la mise à jour.") }
            }
        }
    }

    fun annulerRdv(apptId: Long) {
        viewModelScope.launch {
            doctorRepo.cancelAppointment(apptId, "Annulé par le médecin").onSuccess {
                _uiState.update { state ->
                    state.copy(
                        appointments = state.appointments.map { if (it.id == apptId) it.copy(status = "CANCELLED") else it },
                        feedback = "Rendez-vous annulé.",
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(feedback = e.message ?: "Erreur lors de l'annulation.") }
            }
        }
    }

    fun changerStatutPro(status: String) {
        viewModelScope.launch {
            doctorRepo.updateProfessionalStatus(status).onSuccess { updated ->
                _uiState.update { it.copy(profile = updated, feedback = "Statut mis à jour : $status") }
            }
        }
    }

    fun mettreAJourProfil(phone: String, addressLine: String, city: String, bio: String) {
        val p = _uiState.value.profile ?: return
        viewModelScope.launch {
            doctorRepo.updateMyProfile(
                firstName = p.firstName,
                lastName = p.lastName,
                title = p.title,
                bio = bio,
                licenseNumber = p.licenseNumber,
                phone = phone,
                addressLine = addressLine,
                city = city,
            ).onSuccess { updated ->
                _uiState.update { it.copy(profile = updated, feedback = "Profil médecin mis à jour !") }
            }.onFailure { e ->
                _uiState.update { it.copy(feedback = e.message ?: "Erreur de mise à jour.") }
            }
        }
    }

    fun supprimerDiplome(id: String) {
        viewModelScope.launch {
            doctorRepo.deleteDiploma(id).onSuccess {
                _uiState.update { state ->
                    state.copy(
                        diplomas = state.diplomas.filterNot { it.id == id },
                        feedback = "Diplôme supprimé.",
                    )
                }
            }
        }
    }

    fun effacerFeedback() {
        _uiState.update { it.copy(feedback = null) }
    }

    fun ouvrirChatAvecPatient(
        patient: DoctorPatientSummary,
        onOuvert: (conversationId: String, nomContact: String, userId: String) -> Unit,
    ) {
        viewModelScope.launch {
            try {
                val conv = chatRepository.creerOuOuvrirConversation(patient.id, patient.name)
                onOuvert(conv.id, conv.nomContact, currentUserId())
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(feedback = e.message ?: "Impossible d'ouvrir la messagerie.")
                }
            }
        }
    }

    fun seDeconnecter() {
        viewModelScope.launch {
            preferences.clearSavedToken()
            clinicRepo.seDeconnecter()
            _uiState.update { it.copy(estDeconnecte = true) }
        }
    }
}
