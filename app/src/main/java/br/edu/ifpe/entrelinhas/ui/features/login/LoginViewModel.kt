package br.edu.ifpe.entrelinhas.ui.features.login

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.entrelinhas.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = AuthRepository()

    // Começa como "logado" se o Firebase já lembra da conta neste aparelho
    private val _logado = MutableStateFlow(repositorio.usuarioAtual != null)
    val logado: StateFlow<Boolean> = _logado

    private val _carregando = MutableStateFlow(false)
    val carregando: StateFlow<Boolean> = _carregando

    // true quando o login falhou ou foi cancelado (a tela mostra a mensagem)
    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    // "activity" é o contexto da tela; só é usado durante a chamada, não fica guardado.
    fun entrar(activity: Context) {
        viewModelScope.launch {
            _carregando.value = true
            _erro.value = false
            val resultado = repositorio.entrarComGoogle(activity)
            _logado.value = resultado.isSuccess
            _erro.value = resultado.isFailure
            _carregando.value = false
        }
    }

    // E-mail da conta logada (para mostrar na caixinha "Sua conta")
    val email: String?
        get() = repositorio.usuarioAtual?.email

    // Sai da conta; quando terminar, chama aoTerminar (a tela volta para o login).
    fun sair(contexto: Context, aoTerminar: () -> Unit) {
        viewModelScope.launch {
            repositorio.sair(contexto)
            _logado.value = false
            aoTerminar()
        }
    }
}