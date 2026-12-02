package com.clinic.copilot.core.session

import android.util.Base64
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Source unique du jeton JWT utilisé par les appels réseau de l'application.
 */
interface TokenProvider {
    fun obtenirToken(): String?
    fun obtenirUtilisateurId(): String
}

/**
 * Implémentation en mémoire de la session JWT Keycloak.
 */
@Singleton
class SessionTokenProvider @Inject constructor() : TokenProvider {

    @Volatile
    private var token: String? = null

    @Volatile
    private var userId: String = ""

    @Volatile
    var email: String = ""
        private set

    @Volatile
    var prenom: String = ""
        private set

    @Volatile
    var nom: String = ""
        private set

    @Volatile
    var role: String = "PATIENT"
        private set

    fun enregistrerToken(nouveauToken: String?) {
        val clean = nouveauToken?.takeIf { it.isNotBlank() }
        token = clean
        if (clean == null) {
            userId = ""
            email = ""
            prenom = ""
            nom = ""
            role = "PATIENT"
            return
        }
        try {
            val parts = clean.split(".")
            if (parts.size >= 2) {
                val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP))
                val obj = JSONObject(payloadJson)
                userId = obj.optString("sub", "")
                email = obj.optString("email", obj.optString("preferred_username", ""))
                prenom = obj.optString("given_name", "")
                nom = obj.optString("family_name", "")
                val rolesArr = obj.optJSONObject("realm_access")?.optJSONArray("roles")
                var detected = "PATIENT"
                if (rolesArr != null) {
                    val list = (0 until rolesArr.length()).map { rolesArr.optString(it) }
                    detected = when {
                        list.contains("ADMIN") -> "ADMIN"
                        list.contains("DOCTOR") -> "DOCTOR"
                        else -> "PATIENT"
                    }
                }
                role = detected
            }
        } catch (_: Exception) {
            // JWT illisible : on conserve le token brut
        }
    }

    fun effacerSession() {
        enregistrerToken(null)
    }

    override fun obtenirToken(): String? = token

    override fun obtenirUtilisateurId(): String = userId
}
