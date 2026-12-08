package br.edu.ifpe.entrelinhas.ui.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.ui.features.components.Bloco
import br.edu.ifpe.entrelinhas.ui.features.components.Campo

@Composable
fun PrazoCobrancaDialog(
    onConfirmar: (Int?) -> Unit,
    onFechar: () -> Unit
) {
    var dias by remember { mutableStateOf("3") }
    val atalhos = listOf(1 to R.string.dias_1, 3 to R.string.dias_3, 7 to R.string.dias_7)

    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { 
            Text(
                stringResource(R.string.lembrete_titulo),
                color = MaterialTheme.colorScheme.onSurface
            ) 
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.lembrete_msg),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    atalhos.forEach { (valor, rotulo) ->
                        val selecionado = dias == valor.toString()
                        val fundo = if (selecionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        val texto = if (selecionado) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        
                        Text(
                            text = stringResource(rotulo),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = texto,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(fundo)
                                .clickable { dias = valor.toString() }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Bloco(stringResource(R.string.lembrete_outro)) {
                    Campo(
                        valor = dias,
                        onMudou = { dias = it.filter(Char::isDigit) },
                        dica = "3",
                        teclado = KeyboardType.Number
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val quantidade = dias.toIntOrNull()
                if (quantidade != null && quantidade > 0) {
                    onConfirmar(quantidade)
                    onFechar()
                }
            }) { Text(stringResource(R.string.lembrete_confirmar)) }
        },
        dismissButton = {
            TextButton(onClick = {
                onConfirmar(null)
                onFechar()
            }) { Text(stringResource(R.string.lembrete_nao)) }
        }
    )
}
