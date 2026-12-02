package com.clinic.copilot.feature.profile.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.profileDataStore by preferencesDataStore(name = "clinic_profile_prefs")

data class StoredProfilePrefs(
    val photoPath: String? = null,
    val consentementTriageIA: Boolean = true,
    val rappelsRdvActifs: Boolean = true,
    val groupeSanguin: String = "O+",
    val allergies: String = "",
    val antecedents: String = "",
    val rememberedEmail: String = "",
    val savedToken: String = "",
)

/**
 * Persistance locale avec Preferences DataStore (Critère F).
 */
@Singleton
class ProfilePreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val PHOTO_PATH = stringPreferencesKey("photo_path")
        val CONSENT_TRIAGE = booleanPreferencesKey("consent_triage_ia")
        val RAPPELS_RDV = booleanPreferencesKey("rappels_rdv_actifs")
        val GROUPE_SANGUIN = stringPreferencesKey("groupe_sanguin")
        val ALLERGIES = stringPreferencesKey("allergies")
        val ANTECEDENTS = stringPreferencesKey("antecedents")
        val REMEMBERED_EMAIL = stringPreferencesKey("remembered_email")
        val SAVED_TOKEN = stringPreferencesKey("saved_token")
    }

    val prefsFlow: Flow<StoredProfilePrefs> = context.profileDataStore.data.map { prefs ->
        StoredProfilePrefs(
            photoPath = prefs[Keys.PHOTO_PATH],
            consentementTriageIA = prefs[Keys.CONSENT_TRIAGE] ?: true,
            rappelsRdvActifs = prefs[Keys.RAPPELS_RDV] ?: true,
            groupeSanguin = prefs[Keys.GROUPE_SANGUIN] ?: "O+",
            allergies = prefs[Keys.ALLERGIES] ?: "",
            antecedents = prefs[Keys.ANTECEDENTS] ?: "",
            rememberedEmail = prefs[Keys.REMEMBERED_EMAIL] ?: "",
            savedToken = prefs[Keys.SAVED_TOKEN] ?: "",
        )
    }

    suspend fun setRememberedSession(email: String, token: String) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.REMEMBERED_EMAIL] = email
            prefs[Keys.SAVED_TOKEN] = token
        }
    }

    suspend fun clearSavedToken() {
        context.profileDataStore.edit { prefs ->
            prefs.remove(Keys.SAVED_TOKEN)
        }
    }

    suspend fun setPhotoPath(path: String?) {
        context.profileDataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(Keys.PHOTO_PATH) else prefs[Keys.PHOTO_PATH] = path
        }
    }

    suspend fun setConsentementTriage(actif: Boolean) {
        context.profileDataStore.edit { it[Keys.CONSENT_TRIAGE] = actif }
    }

    suspend fun setRappelsRdv(actif: Boolean) {
        context.profileDataStore.edit { it[Keys.RAPPELS_RDV] = actif }
    }

    suspend fun setInfosMedicales(groupeSanguin: String, allergies: String, antecedents: String) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.GROUPE_SANGUIN] = groupeSanguin
            prefs[Keys.ALLERGIES] = allergies
            prefs[Keys.ANTECEDENTS] = antecedents
        }
    }
}
