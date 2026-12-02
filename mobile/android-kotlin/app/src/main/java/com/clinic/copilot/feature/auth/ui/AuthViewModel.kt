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
import org.json.JSONObject
import retrofit2.HttpException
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
    /** Vrai lorsqu'une inscription médecin complète a abouti (en attente de validation admin). */
    val medecinInscriptionTerminee: Boolean = false,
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

        val cleanPrenom = prenom.trim()
        val cleanNom = nom.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanDob = dateNaissance.trim().ifBlank { "1995-01-01" }
        val cleanLicense = licenseNumber.trim()
        val cleanPhone = phone.trim()
        val cleanCity = city.trim()
        val cleanAddress = addressLine.trim()
        val cleanDiplomaTitle = diplomaTitle.trim()

        val manquants = buildList {
            if (cleanPrenom.isBlank()) add("prénom")
            if (cleanNom.isBlank()) add("nom")
            if (cleanEmail.isBlank()) add("e-mail")
            if (cleanLicense.isBlank()) add("N° d'ordre")
            if (cleanCity.isBlank()) add("ville")
            if (cleanAddress.isBlank()) add("adresse")
            if (cleanDiplomaTitle.isBlank()) add("intitulé du diplôme")
            if (diplomaUri == null) add("fichier du diplôme")
        }
        if (manquants.isNotEmpty()) {
            _uiState.update { it.copy(errorMessage = "Champs manquants : ${manquants.joinToString(", ")}.") }
            return
        }

        val formatError = when {
            !cleanEmail.contains("@") -> "Adresse e-mail invalide."
            !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(cleanDob) ->
                "Date de naissance invalide (format AAAA-MM-JJ)."
            motDePasse.length < 8 ->
                "Le mot de passe doit contenir au moins 8 caractères."
            specialtyCode.isBlank() ->
                "Veuillez sélectionner une spécialité."
            cleanPhone.isNotBlank() && !Regex("""^[+0-9 ()-]*$""").matches(cleanPhone) ->
                "Numéro de téléphone invalide (chiffres, espaces, +, -, () uniquement)."
            else -> null
        }
        if (formatError != null) {
            _uiState.update { it.copy(errorMessage = formatError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val fileBytes = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(diplomaUri!!)?.use { it.readBytes() }
                }.getOrNull()
            }
            if (fileBytes == null || fileBytes.isEmpty()) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Impossible de lire le fichier de diplôme sélectionné.") }
                return@launch
            }
            if (fileBytes.size > 5 * 1024 * 1024) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Le fichier de diplôme dépasse 5 Mo.") }
                return@launch
            }
            val detectedExt = detectDiplomaExtension(fileBytes, context.contentResolver.getType(diplomaUri!!))
            if (detectedExt == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Format non accepté : sélectionnez un fichier PDF, JPG ou PNG.",
                    )
                }
                return@launch
            }

            val reg = repository.sInscrire(cleanPrenom, cleanNom, cleanEmail, motDePasse, cleanDob, "DOCTOR")
            if (reg is AuthResult.Erreur) {
                _uiState.update { it.copy(isLoading = false, errorMessage = reg.message) }
                return@launch
            }

            val profileRes = doctorRepository.createMyProfile(
                firstName = cleanPrenom,
                lastName = cleanNom,
                licenseNumber = cleanLicense,
                phone = cleanPhone.ifBlank { null },
                addressLine = cleanAddress,
                city = cleanCity,
                latitude = latitude,
                longitude = longitude,
            )
            if (profileRes.isFailure) {
                preferences.clearSavedToken()
                tokenProvider.effacerSession()
                val msg = readableDoctorError(profileRes.exceptionOrNull(), "Profil médecin")
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                return@launch
            }

            val specRes = doctorRepository.setSpecialties(specialtyCode)
            if (specRes.isFailure) {
                preferences.clearSavedToken()
                tokenProvider.effacerSession()
                val msg = readableDoctorError(specRes.exceptionOrNull(), "Spécialité")
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                return@launch
            }

            val mime = when (detectedExt) {
                "png" -> "image/png"
                "jpg" -> "image/jpeg"
                else -> "application/pdf"
            }
            val diplomaRes = doctorRepository.uploadDiploma(fileBytes, "diplome.$detectedExt", mime, cleanDiplomaTitle)
            if (diplomaRes.isFailure) {
                preferences.clearSavedToken()
                tokenProvider.effacerSession()
                val msg = readableDoctorError(diplomaRes.exceptionOrNull(), "Diplôme")
                _uiState.update { it.copy(isLoading = false, errorMessage = msg) }
                return@launch
            }

            // Le compte Keycloak médecin est désactivé côté backend tant que l'admin n'a pas validé le diplôme.
            preferences.clearSavedToken()
            tokenProvider.effacerSession()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = null,
                    medecinInscriptionTerminee = true,
                )
            }
        }
    }

    fun reinitialiserInscriptionMedecin() {
        _uiState.update { it.copy(medecinInscriptionTerminee = false, errorMessage = null) }
    }

    /** Efface le message d'erreur après que l'utilisateur en a pris connaissance. */
    fun effacerErreur() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun detectDiplomaExtension(bytes: ByteArray, contentType: String?): String? {
        if (bytes.size >= 4 &&
            bytes[0] == 0x25.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x44.toByte() && bytes[3] == 0x46.toByte()
        ) {
            return "pdf"
        }
        if (bytes.size >= 3 &&
            bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
        ) {
            return "jpg"
        }
        if (bytes.size >= 4 &&
            bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()
        ) {
            return "png"
        }
        return when {
            contentType?.contains("pdf", ignoreCase = true) == true -> "pdf"
            contentType?.contains("png", ignoreCase = true) == true -> "png"
            contentType?.contains("jpeg", ignoreCase = true) == true ||
                contentType?.contains("jpg", ignoreCase = true) == true -> "jpg"
            else -> null
        }
    }

    private fun readableDoctorError(t: Throwable?, step: String): String {
        if (t is HttpException) {
            val detail = runCatching {
                val raw = t.response()?.errorBody()?.string().orEmpty()
                if (raw.isNotBlank()) {
                    val obj = JSONObject(raw)
                    obj.optString("detail").ifBlank { obj.optString("message") }
                } else ""
            }.getOrNull().orEmpty()
            return when (t.code()) {
                409 -> detail.ifBlank { "$step : ce numéro d'ordre ou compte existe déjà." }
                403 -> "$step : accès refusé (le compte n'a pas le rôle médecin)."
                400 -> detail.ifBlank { "$step : vérifiez les informations saisies." }
                else -> detail.ifBlank { "$step : erreur serveur (${t.code()})." }
            }
        }
        return "$step : ${t?.message ?: "erreur réseau"}"
    }
}
