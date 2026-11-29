package com.clinic.copilot.feature.profile.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.feature.profile.domain.PatientProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val profile: PatientProfile = PatientProfile(),
    val estDeconnecte: Boolean = false,
)

/**
 * ViewModel du profil patient – Connecté à [ClinicRepository].
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ClinicRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.patientProfile.collect { dto ->
                _uiState.update {
                    it.copy(
                        profile = PatientProfile(
                            nomComplet = repository.nomCompletUtilisateur(),
                            email = repository.emailUtilisateur(),
                            numeroSecuMasque = dto?.phone ?: "—",
                            medecinTraitant = "—",
                            medecinTraitantNom = "—",
                            dateNaissance = dto?.dateOfBirth ?: "—",
                            groupeSanguin = dto?.bloodType ?: "—",
                            allergies = dto?.allergies?.split(",")?.map { s -> s.trim() }?.filter { s -> s.isNotEmpty() } ?: emptyList(),
                            antecedents = dto?.medicalHistory?.split(",")?.map { s -> s.trim() }?.filter { s -> s.isNotEmpty() } ?: emptyList(),
                            consentementTriageIA = true,
                            rappelsRdvActifs = true,
                        ),
                        estDeconnecte = false,
                    )
                }
            }
        }
    }

    fun toggleConsentementTriageIA(actif: Boolean) {
        _uiState.update { it.copy(profile = it.profile.copy(consentementTriageIA = actif)) }
    }

    fun toggleRappelsRdv(actif: Boolean) {
        _uiState.update { it.copy(profile = it.profile.copy(rappelsRdvActifs = actif)) }
    }

    fun seDeconnecter() {
        repository.seDeconnecter()
        _uiState.update { it.copy(estDeconnecte = true) }
    }
}
