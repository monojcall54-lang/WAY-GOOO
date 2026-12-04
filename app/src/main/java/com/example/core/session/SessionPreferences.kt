package com.example.core.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.config.AuthProviderMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wayGoooDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "way_gooo_session_prefs",
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserSession(
    val countryCode: String,
    val mobileNumber: String,
    val sessionToken: String,
    val authMode: AuthProviderMode,
    val signedInAtEpochMillis: Long,
) {
    val formattedPhone: String
        get() = if (mobileNumber.length == 10) {
            "$countryCode ${mobileNumber.substring(0, 5)} ${mobileNumber.substring(5)}"
        } else {
            "$countryCode $mobileNumber"
        }
}

interface SessionStore {
    val sessionFlow: Flow<UserSession?>
    val themeModeFlow: Flow<ThemeMode>
    suspend fun saveSession(session: UserSession)
    suspend fun clearSession()
    suspend fun setThemeMode(themeMode: ThemeMode)
}

class DataStoreSessionStore(private val context: Context) : SessionStore {

    private object Keys {
        val COUNTRY_CODE = stringPreferencesKey("session_country_code")
        val MOBILE_NUMBER = stringPreferencesKey("session_mobile_number")
        val SESSION_TOKEN = stringPreferencesKey("session_token")
        val AUTH_MODE = stringPreferencesKey("session_auth_mode")
        val SIGNED_IN_AT = longPreferencesKey("session_signed_in_at")
        val THEME_MODE = stringPreferencesKey("app_theme_mode")
    }

    override val sessionFlow: Flow<UserSession?> = context.wayGoooDataStore.data.map { prefs ->
        val mobile = prefs[Keys.MOBILE_NUMBER]
        val token = prefs[Keys.SESSION_TOKEN]
        if (mobile.isNullOrBlank() || token.isNullOrBlank()) {
            null
        } else {
            val modeName = prefs[Keys.AUTH_MODE] ?: AuthProviderMode.DEVELOPMENT_TEST_MODE.name
            val authMode = runCatching { AuthProviderMode.valueOf(modeName) }
                .getOrDefault(AuthProviderMode.DEVELOPMENT_TEST_MODE)
            UserSession(
                countryCode = prefs[Keys.COUNTRY_CODE] ?: "+91",
                mobileNumber = mobile,
                sessionToken = token,
                authMode = authMode,
                signedInAtEpochMillis = prefs[Keys.SIGNED_IN_AT] ?: 0L,
            )
        }
    }

    override val themeModeFlow: Flow<ThemeMode> = context.wayGoooDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    override suspend fun saveSession(session: UserSession) {
        context.wayGoooDataStore.edit { prefs ->
            prefs[Keys.COUNTRY_CODE] = session.countryCode
            prefs[Keys.MOBILE_NUMBER] = session.mobileNumber
            prefs[Keys.SESSION_TOKEN] = session.sessionToken
            prefs[Keys.AUTH_MODE] = session.authMode.name
            prefs[Keys.SIGNED_IN_AT] = session.signedInAtEpochMillis
        }
    }

    override suspend fun clearSession() {
        context.wayGoooDataStore.edit { prefs ->
            prefs.remove(Keys.COUNTRY_CODE)
            prefs.remove(Keys.MOBILE_NUMBER)
            prefs.remove(Keys.SESSION_TOKEN)
            prefs.remove(Keys.AUTH_MODE)
            prefs.remove(Keys.SIGNED_IN_AT)
        }
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        context.wayGoooDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }
}
