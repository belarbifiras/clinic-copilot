package com.clinic.copilot.feature.profile.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.feature.profile.data.ProfilePreferences
import com.clinic.copilot.feature.profile.domain.PatientProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

data class ProfileUiState(
    val profile: PatientProfile = PatientProfile(),
    val estDeconnecte: Boolean = false,
    val isSaving: Boolean = false,
    val showEditDialog: Boolean = false,
    val messageFeedback: String? = null,
)

/**
 * ViewModel du profil patient – Connecté à [ClinicRepository] (REST) et [ProfilePreferences] (DataStore).
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ClinicRepository,
    private val preferences: ProfilePreferences,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.patientProfile,
                repository.rendezVous,
                preferences.prefsFlow,
            ) { dto, rdvs, prefs ->
                val phone = dto?.phoneNumber ?: dto?.phone ?: "—"
                val addr = dto?.address ?: "—"
                val allergiesList = prefs.allergies.ifBlank { dto?.allergies.orEmpty() }
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val antecedentsList = prefs.antecedents.ifBlank { dto?.medicalHistory.orEmpty() }
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }

                PatientProfile(
                    nomComplet = repository.nomCompletUtilisateur(),
                    email = repository.emailUtilisateur(),
                    telephone = phone,
                    adresse = addr,
                    photoPath = prefs.photoPath,
                    numeroSecuMasque = phone,
                    consultationsCount = rdvs.size,
                    medecinTraitant = "—",
                    medecinTraitantNom = "—",
                    dateNaissance = dto?.dateOfBirth ?: "—",
                    groupeSanguin = prefs.groupeSanguin.ifBlank { dto?.bloodType ?: "O+" },
                    allergies = allergiesList,
                    antecedents = antecedentsList,
                    consentementTriageIA = prefs.consentementTriageIA,
                    rappelsRdvActifs = prefs.rappelsRdvActifs,
                )
            }.collect { profile ->
                _uiState.update { it.copy(profile = profile, estDeconnecte = false) }
            }
        }
    }

    fun toggleConsentementTriageIA(actif: Boolean) {
        viewModelScope.launch { preferences.setConsentementTriage(actif) }
    }

    fun toggleRappelsRdv(actif: Boolean) {
        viewModelScope.launch { preferences.setRappelsRdv(actif) }
    }

    fun ouvrirEditionProfil() {
        _uiState.update { it.copy(showEditDialog = true) }
    }

    fun fermerEditionProfil() {
        _uiState.update { it.copy(showEditDialog = false) }
    }

    fun enregistrerProfil(
        telephone: String,
        adresse: String,
        groupeSanguin: String,
        allergies: String,
        antecedents: String,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = repository.mettreAJourProfil(telephone, adresse)
            preferences.setInfosMedicales(groupeSanguin, allergies, antecedents)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    showEditDialog = false,
                    messageFeedback = if (result.isSuccess) {
                        "Profil mis à jour et enregistré !"
                    } else {
                        "Infos médicales enregistrées localement (serveur : ${result.exceptionOrNull()?.message ?: "erreur"})."
                    },
                )
            }
        }
    }

    fun sauvegarderPhotoBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                val file = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                file.absolutePath
            }
            preferences.setPhotoPath(path)
            _uiState.update { it.copy(messageFeedback = "Photo de profil mise à jour !") }
        }
    }

    fun sauvegarderPhotoUri(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                val file = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output -> input.copyTo(output) }
                }
                file.absolutePath
            }
            preferences.setPhotoPath(path)
            _uiState.update { it.copy(messageFeedback = "Photo de profil mise à jour !") }
        }
    }

    fun effacerFeedback() {
        _uiState.update { it.copy(messageFeedback = null) }
    }

    fun seDeconnecter() {
        viewModelScope.launch {
            preferences.clearSavedToken()
            repository.seDeconnecter()
            _uiState.update { it.copy(estDeconnecte = true) }
        }
    }
}
