// FRONTEIRA: a ser escrito pelo grupo
package br.edu.ifpe.entrelinhas.ui.features.estoque

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.ui.features.components.Bloco
import br.edu.ifpe.entrelinhas.ui.features.components.BotaoPrincipal
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.FolhaFormulario
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import br.edu.ifpe.entrelinhas.ui.util.reaisParaCentavos
import kotlin.math.roundToLong

// Folha "Nova compra" de um material. Devolve (quantidade comprada, valor pago em centavos).
@Composable
fun NovaCompraSheet(
    material: Material,
    onFechar: () -> Unit,
    onSalvar: (Double, Long) -> Unit
) {
    var quantidade by remember { mutableStateOf("") }
    var valorPago by remember { mutableStateOf("") }
    var erro by remember { mutableStateOf<String?>(null) }
    val msgValor = stringResource(R.string.erro_valor_invalido)

    val qtd = numero(quantidade)
    val pago = if (valorPago.isBlank()) null else reaisParaCentavos(valorPago)
    // Custo por unidade desta compra = valor pago ÷ quantidade comprada
    val custo: Long? = if (qtd != null && qtd > 0 && pago != null) (pago / qtd).roundToLong() else null

    FolhaFormulario(
        titulo = stringResource(R.string.compra_titulo, material.nome),
        onFechar = onFechar
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Bloco(stringResource(R.string.compra_quantidade), Modifier.weight(1f)) {
                Campo(
                    valor = quantidade,
                    onMudou = {
                        quantidade = it
                        erro = null
                    },
                    dica = material.unidade,
                    teclado = KeyboardType.Decimal
                )
            }
            Bloco(stringResource(R.string.material_valor_pago), Modifier.weight(1f)) {
                Campo(
                    valor = valorPago,
                    onMudou = {
                        valorPago = it
                        erro = null
                    },
                    dica = "0,00",
                    teclado = KeyboardType.Decimal
                )
            }
        }

        if (custo != null) {
            Text(
                text = stringResource(R.string.material_custo_calculado, formatarReais(custo)),
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }

        erro?.let { mensagem ->
            Text(text = mensagem, fontSize = 13.sp, color = NegativoTexto)
        }

        BotaoPrincipal(
            texto = stringResource(R.string.compra_salvar),
            onClick = {
                if (qtd != null && qtd > 0 && pago != null && pago >= 0) {
                    onSalvar(qtd, pago)
                    onFechar()
                } else {
                    erro = msgValor
                }
            }
        )
    }
}

// "1,5" ou "1.5" viram 1.5; texto inválido vira null.
private fun numero(texto: String): Double? =
    texto.trim().replace(",", ".").toDoubleOrNull()
