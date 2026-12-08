package br.edu.ifpe.entrelinhas.ui.features.login

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.entrelinhas.data.repository.AuthRepository
import br.edu.ifpe.entrelinhas.data.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = AuthRepository()
    private val prefsRepository = UserPreferencesRepository(application)

    private val _logado = MutableStateFlow(repositorio.usuarioAtual != null)
    val logado: StateFlow<Boolean> = _logado

    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando

    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    fun entrar(activity: Context) {
        viewModelScope.launch {
            _carregando.value = true
            _erro.value = false
            val resultado = repositorio.entrarComGoogle(activity)
            
            if (resultado.isSuccess) {
                val usuario = resultado.getOrNull()
                // Ao logar, atualizamos o nome do titular com o nome que vem do Google
                usuario?.displayName?.let { nomeGoogle ->
                    prefsRepository.updateOwnerName(nomeGoogle)
                }
                _logado.value = true
            } else {
                _erro.value = true
            }
            _carregando.value = false
        }
    }

    val email: String?
        get() = repositorio.usuarioAtual?.email

    fun sair(contexto: Context, aoTerminar: () -> Unit) {
        viewModelScope.launch {
            repositorio.sair(contexto)
            _logado.value = false
            aoTerminar()
        }
    }
}
