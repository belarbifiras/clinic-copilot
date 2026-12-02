package com.clinic.copilot.feature.auth.data

import com.clinic.copilot.core.data.ClinicRepository
import com.clinic.copilot.core.network.ClinicApiService
import com.clinic.copilot.core.network.RegisterUserRequest
import com.clinic.copilot.core.session.SessionTokenProvider
import com.clinic.copilot.feature.auth.domain.AuthRepository
import com.clinic.copilot.feature.auth.domain.AuthResult
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implémentation réelle de [AuthRepository] connectée à Keycloak (`/realms/clinic/...`)
 * et `identity-profile-service` (`/api/auth/register`) via l'API Gateway.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: ClinicApiService,
    private val tokenProvider: SessionTokenProvider,
    private val clinicRepository: ClinicRepository,
) : AuthRepository {

    override suspend fun seConnecter(email: String, motDePasse: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || motDePasse.isBlank()) {
            return AuthResult.Erreur("Veuillez saisir votre e-mail et votre mot de passe.")
        }
        return try {
            val tokenRes = api.loginKeycloak(
                username = cleanEmail,
                password = motDePasse,
            )
            tokenProvider.enregistrerToken(tokenRes.accessToken)
            clinicRepository.chargerAnnuaireMedecins()
            clinicRepository.chargerDonneesPatient()
            AuthResult.Succes(tokenProvider.obtenirUtilisateurId().ifBlank { cleanEmail })
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                400, 401 -> "E-mail ou mot de passe incorrect."
                403 -> "Ce compte est désactivé."
                else -> "Erreur serveur (${e.code()})."
            }
            AuthResult.Erreur(msg)
        } catch (_: Exception) {
            AuthResult.Erreur("Impossible de joindre le serveur. Vérifiez votre connexion.")
        }
    }

    override suspend fun sInscrire(
        prenom: String,
        nom: String,
        email: String,
        motDePasse: String,
        dateNaissance: String,
        role: String,
    ): AuthResult {
        val cleanEmail = email.trim().lowercase()
        val cleanDob = dateNaissance.trim().ifBlank { "1995-01-01" }
        if (prenom.isBlank() || nom.isBlank() || cleanEmail.isBlank() || motDePasse.length < 8) {
            return AuthResult.Erreur("Vérifiez les champs (mot de passe de 8 caractères minimum).")
        }
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(cleanDob)) {
            return AuthResult.Erreur("Date de naissance invalide (format AAAA-MM-JJ).")
        }
        return try {
            api.register(
                RegisterUserRequest(
                    firstName = prenom.trim(),
                    lastName = nom.trim(),
                    email = cleanEmail,
                    password = motDePasse,
                    dateOfBirth = cleanDob,
                    role = role,
                ),
            )
            seConnecter(cleanEmail, motDePasse)
        } catch (e: HttpException) {
            val msg = when (e.code()) {
                409 -> "Un compte existe déjà avec cet e-mail."
                400 -> "Vérifiez les informations saisies."
                else -> "Erreur lors de l'inscription (${e.code()})."
            }
            AuthResult.Erreur(msg)
        } catch (_: Exception) {
            AuthResult.Erreur("Impossible de joindre le serveur. Vérifiez votre connexion.")
        }
    }
}
