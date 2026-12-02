package com.clinic.copilot.feature.admin.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.feature.admin.domain.AdminDoctorDetail
import com.clinic.copilot.feature.admin.domain.AdminDoctorRepository
import com.clinic.copilot.feature.admin.domain.AdminDoctorSummary
import com.clinic.copilot.feature.admin.domain.DownloadedAdminDiploma
import com.clinic.copilot.feature.profile.data.ProfilePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminDoctorUiState(
    val isLoading: Boolean = true,
    val pendingDoctors: List<AdminDoctorSummary> = emptyList(),
    val selectedDoctor: AdminDoctorDetail? = null,
    val isLoadingDetail: Boolean = false,
    val busyDiplomaId: String? = null,
    val downloadedDiploma: DownloadedAdminDiploma? = null,
    val error: String? = null,
    val feedback: String? = null,
    val estDeconnecte: Boolean = false,
)

@HiltViewModel
class AdminDoctorViewModel @Inject constructor(
    private val repository: AdminDoctorRepository,
    private val preferences: ProfilePreferences,
    private val tokenProvider: SessionTokenProvider,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDoctorUiState())
    val uiState: StateFlow<AdminDoctorUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getPendingDoctors()
                .onSuccess { doctors ->
                    _uiState.update { it.copy(isLoading = false, pendingDoctors = doctors) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Impossible de charger les demandes.")
                    }
                }
        }
    }

    fun openDoctor(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDetail = true, selectedDoctor = null, error = null) }
            repository.getDoctorDetail(id)
                .onSuccess { detail ->
                    _uiState.update { it.copy(isLoadingDetail = false, selectedDoctor = detail) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoadingDetail = false, error = error.message ?: "Impossible de charger le dossier.")
                    }
                }
        }
    }

    fun closeDoctor() {
        _uiState.update { it.copy(selectedDoctor = null, error = null) }
    }

    fun approveDiploma(id: String) = reviewDiploma(id, "VERIFIED", null)

    fun rejectDiploma(id: String, reason: String) = reviewDiploma(id, "REJECTED", reason.trim())

    private fun reviewDiploma(id: String, decision: String, reason: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyDiplomaId = id, error = null, feedback = null) }
            repository.reviewDiploma(id, decision, reason)
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            busyDiplomaId = null,
                            selectedDoctor = detail,
                            feedback = if (decision == "VERIFIED") {
                                "Justificatif validé. Le médecin peut maintenant accéder à son compte."
                            } else {
                                "Justificatif refusé."
                            },
                        )
                    }
                    repository.getPendingDoctors()
                        .onSuccess { doctors -> _uiState.update { it.copy(pendingDoctors = doctors) } }
                        .onFailure { error ->
                            _uiState.update {
                                it.copy(error = error.message ?: "La liste des demandes n'a pas pu être actualisée.")
                            }
                        }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            busyDiplomaId = null,
                            error = error.message ?: "La décision n'a pas pu être enregistrée.",
                        )
                    }
                }
        }
    }

    fun downloadDiploma(id: String, filename: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(busyDiplomaId = id, error = null) }
            repository.downloadDiploma(id, filename)
                .onSuccess { file -> _uiState.update { it.copy(busyDiplomaId = null, downloadedDiploma = file) } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(busyDiplomaId = null, error = error.message ?: "Impossible d'ouvrir le justificatif.")
                    }
                }
        }
    }

    fun clearDownloadedDiploma() {
        _uiState.update { it.copy(downloadedDiploma = null) }
    }

    fun seDeconnecter() {
        viewModelScope.launch {
            preferences.clearSavedToken()
            tokenProvider.effacerSession()
            _uiState.update { it.copy(estDeconnecte = true) }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, feedback = null) }
    }
}
