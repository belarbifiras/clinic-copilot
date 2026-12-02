package com.clinic.copilot.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import android.net.Uri
import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.feature.auth.domain.AuthRepository
import com.clinic.copilot.feature.auth.domain.AuthResult
import com.clinic.copilot.feature.doctor.domain.DoctorSpaceRepository
import com.clinic.copilot.feature.profile.data.ProfilePreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** État partagé des deux écrans d'authentification (connexion + inscription). */
data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val rememberedEmail: String = "",
    val specialties: List<Pair<String, String>> = listOf(
        "GENERAL_MEDICINE" to "Médecine générale",
        "CARDIOLOGY" to "Cardiologie",
        "DERMATOLOGY" to "Dermatologie",
        "PEDIATRICS" to "Pédiatrie",
        "NEUROLOGY" to "Neurologie",
    ),
    val utilisateurRole: String = "PATIENT",
    /** Non-nul dès que l'authentification réussit ; contient le userId. */
    val utilisateurConnecteId: String? = null,
)

/**
 * ViewModel commun pour LoginScreen et RegisterScreen.
 *
 * @property repository Source d'authentification (Fake en démo, Retrofit en prod).
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val doctorRepository: DoctorSpaceRepository,
    private val preferences: ProfilePreferences,
    private val tokenProvider: SessionTokenProvider,
    private val clinicRepository: ClinicRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            doctorRepository.getSpecialties().onSuccess { list ->
                if (list.isNotEmpty()) _uiState.update { it.copy(specialties = list) }
            }
        }
        viewModelScope.launch {
            val prefs = preferences.prefsFlow.first()
            if (prefs.rememberedEmail.isNotBlank()) {
                _uiState.update { it.copy(rememberedEmail = prefs.rememberedEmail) }
            }
            if (prefs.savedToken.isNotBlank()) {
                tokenProvider.enregistrerToken(prefs.savedToken)
                val uid = tokenProvider.obtenirUtilisateurId()
                if (uid.isNotBlank()) {
                    if (tokenProvider.role != "DOCTOR") {
                        clinicRepository.chargerAnnuaireMedecins()
                        clinicRepository.chargerDonneesPatient()
                    }
                    _uiState.update { it.copy(utilisateurConnecteId = uid, utilisateurRole = tokenProvider.role) }
                }
            }
        }
    }

    /**
     * Lance la connexion avec email + mot de passe.
     *
     * @param email     E-mail saisi.
     * @param motDePasse Mot de passe saisi.
     */
    fun seConnecter(email: String, motDePasse: String, souvenir: Boolean = false) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.seConnecter(email, motDePasse)
            if (result is AuthResult.Succes) {
                val tok = tokenProvider.obtenirToken().orEmpty()
                if (souvenir && tok.isNotBlank()) {
                    preferences.setRememberedSession(email.trim().lowercase(), tok)
                } else {
                    preferences.clearSavedToken()
                }
            }
            _uiState.update {
                when (result) {
                    is AuthResult.Succes -> it.copy(
                        isLoading = false,
                        utilisateurConnecteId = result.userId,
                        utilisateurRole = tokenProvider.role,
                    )
                    is AuthResult.Erreur -> it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    /**
     * Lance la création d'un compte patient.
     *
     * @param prenom     Prénom saisi.
     * @param nom        Nom saisi.
     * @param email      E-mail saisi.
     * @param motDePasse Mot de passe saisi.
     */
    fun sInscrire(
        prenom: String,
        nom: String,
        email: String,
        motDePasse: String,
        dateNaissance: String = "1995-01-01",
    ) {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.sInscrire(prenom, nom, email, motDePasse, dateNaissance, "PATIENT")
            _uiState.update {
                when (result) {
                    is AuthResult.Succes -> it.copy(
                        isLoading = false,
                        utilisateurConnecteId = result.userId,
                        utilisateurRole = tokenProvider.role,
                    )
                    is AuthResult.Erreur -> it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun sInscrireMedecin(
        prenom: String,
        nom: String,
        email: String,
        motDePasse: String,
        dateNaissance: String,
        licenseNumber: String,
        specialtyCode: String,
        phone: String,
        city: String,
        addressLine: String,
        latitude: Double?,
        longitude: Double?,
        diplomaTitle: String,
        diplomaUri: Uri?,
    ) {
        if (_uiState.value.isLoading) return

        val manquants = buildList {
            if (licenseNumber.isBlank()) add("N° d'ordre")
            if (city.isBlank()) add("ville")
            if (addressLine.isBlank()) add("adresse")
            if (diplomaTitle.isBlank()) add("intitulé du diplôme")
        }
        if (manquants.isNotEmpty()) {
            _uiState.update { it.copy(errorMessage = "Champs manquants : ${manquants.joinToString(", ")}.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val reg = repository.sInscrire(prenom, nom, email, motDePasse, dateNaissance, "DOCTOR")
            if (reg is AuthResult.Erreur) {
                _uiState.update { it.copy(isLoading = false, errorMessage = reg.message) }
                return@launch
            }
            val uid = (reg as AuthResult.Succes).userId
            doctorRepository.createMyProfile(
                firstName = prenom,
                lastName = nom,
                licenseNumber = licenseNumber,
                phone = phone,
                addressLine = addressLine,
                city = city,
                latitude = latitude,
                longitude = longitude,
            ).onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = "Profil médecin : ${e.message}") }
                return@launch
            }
            doctorRepository.setSpecialties(specialtyCode)
            if (diplomaUri != null) {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(diplomaUri)?.use { it.readBytes() }
                }
                val mime = context.contentResolver.getType(diplomaUri) ?: "application/pdf"
                val ext = when {
                    mime.contains("png") -> "png"
                    mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
                    else -> "pdf"
                }
                if (bytes != null) {
                    doctorRepository.uploadDiploma(bytes, "diplome.$ext", mime, diplomaTitle)
                }
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    utilisateurConnecteId = uid,
                    utilisateurRole = tokenProvider.role,
                )
            }
        }
    }

    /** Efface le message d'erreur après que l'utilisateur en a pris connaissance. */
    fun effacerErreur() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
