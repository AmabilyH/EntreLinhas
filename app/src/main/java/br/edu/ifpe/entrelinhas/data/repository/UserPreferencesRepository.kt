package br.edu.ifpe.entrelinhas.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

data class UserPreferences(
    val ownerName: String,
    val ownerPrefix: String,
    val appName: String,
    val profilePhotoUri: String?,
    val useDarkTheme: Boolean,
    val useClassicFont: Boolean
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val OWNER_NAME = stringPreferencesKey("owner_name")
        val OWNER_PREFIX = stringPreferencesKey("owner_prefix")
        val APP_NAME = stringPreferencesKey("app_name")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val USE_DARK_THEME = booleanPreferencesKey("use_dark_theme")
        val USE_CLASSIC_FONT = booleanPreferencesKey("use_classic_font")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data
        .map { preferences ->
            UserPreferences(
                ownerName = preferences[PreferencesKeys.OWNER_NAME] ?: "Suuh",
                ownerPrefix = preferences[PreferencesKeys.OWNER_PREFIX] ?: "Ateliê da",
                appName = preferences[PreferencesKeys.APP_NAME] ?: "EntreLinhas",
                profilePhotoUri = preferences[PreferencesKeys.PROFILE_PHOTO_URI],
                useDarkTheme = preferences[PreferencesKeys.USE_DARK_THEME] ?: false,
                useClassicFont = preferences[PreferencesKeys.USE_CLASSIC_FONT] ?: false
            )
        }

    suspend fun updateOwnerName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.OWNER_NAME] = name
        }
    }

    suspend fun updateOwnerPrefix(prefix: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.OWNER_PREFIX] = prefix
        }
    }

    suspend fun updateAppName(name: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.APP_NAME] = name
        }
    }

    suspend fun updateProfilePhotoUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) {
                prefs.remove(PreferencesKeys.PROFILE_PHOTO_URI)
            } else {
                prefs[PreferencesKeys.PROFILE_PHOTO_URI] = uri
            }
        }
    }

    suspend fun updateUseDarkTheme(useDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.USE_DARK_THEME] = useDark
        }
    }

    suspend fun updateUseClassicFont(useClassic: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.USE_CLASSIC_FONT] = useClassic
        }
    }
}
