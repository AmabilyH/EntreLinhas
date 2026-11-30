package br.edu.ifpe.entrelinhas.data.repository

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import br.edu.ifpe.entrelinhas.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    // Quem está logado (null = ninguém). O Firebase guarda a sessão no aparelho,
    // então a pessoa só entra uma vez.
    val usuarioAtual: FirebaseUser?
        get() = auth.currentUser

    // "activity" precisa ser o contexto da tela, para a janela de contas do Google abrir.
    suspend fun entrarComGoogle(activity: Context): Result<FirebaseUser> {
        return try {
            val opcao = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(activity.getString(R.string.default_web_client_id))
                .build()
            val pedido = GetCredentialRequest.Builder()
                .addCredentialOption(opcao)
                .build()

            val resposta = CredentialManager.create(activity).getCredential(activity, pedido)
            val credencial = resposta.credential

            if (credencial is CustomCredential &&
                credencial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val token = GoogleIdTokenCredential.createFrom(credencial.data).idToken
                val resultado = auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                val usuario = resultado.user
                if (usuario != null) {
                    Result.success(usuario)
                } else {
                    Result.failure(IllegalStateException("Login sem usuário"))
                }
            } else {
                Result.failure(IllegalStateException("Credencial inesperada"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sair(contexto: Context) {
        auth.signOut()
        try {
            CredentialManager.create(contexto).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            // Sair do Firebase já basta; limpar o estado do Google é só um extra.
        }
    }
}