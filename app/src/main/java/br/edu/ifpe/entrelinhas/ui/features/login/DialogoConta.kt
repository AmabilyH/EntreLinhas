// FRONTEIRA: a ser escrito pelo grupo
package br.edu.ifpe.entrelinhas.ui.features.login

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.edu.ifpe.entrelinhas.R

// Caixinha "Sua conta": mostra o e-mail e deixa sair.
@Composable
fun DialogoConta(
    email: String?,
    onSair: () -> Unit,
    onFechar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onFechar,
        title = { Text(stringResource(R.string.conta_titulo)) },
        text = { Text(email ?: stringResource(R.string.conta_sem_email)) },
        confirmButton = {
            TextButton(onClick = onSair) { Text(stringResource(R.string.conta_sair)) }
        },
        dismissButton = {
            TextButton(onClick = onFechar) { Text(stringResource(R.string.cancelar)) }
        }
    )
}
