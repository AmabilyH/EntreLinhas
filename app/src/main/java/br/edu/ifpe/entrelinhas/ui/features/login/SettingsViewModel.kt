package br.edu.ifpe.entrelinhas.ui.features.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.entrelinhas.data.repository.UserPreferences
import br.edu.ifpe.entrelinhas.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UserPreferencesRepository(application)

    val userPreferences: StateFlow<UserPreferences> = repository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences("Suuh", "Ateliê da", "EntreLinhas", null, false, false)
        )

    fun updateOwnerName(name: String) = viewModelScope.launch {
        repository.updateOwnerName(name)
    }

    fun updateOwnerPrefix(prefix: String) = viewModelScope.launch {
        repository.updateOwnerPrefix(prefix)
    }

    fun updateAppName(name: String) = viewModelScope.launch {
        repository.updateAppName(name)
    }

    fun updateProfilePhoto(uri: String?) = viewModelScope.launch {
        repository.updateProfilePhotoUri(uri)
    }

    fun toggleDarkTheme(enabled: Boolean) = viewModelScope.launch {
        repository.updateUseDarkTheme(enabled)
    }

    fun toggleClassicFont(enabled: Boolean) = viewModelScope.launch {
        repository.updateUseClassicFont(enabled)
    }
}
