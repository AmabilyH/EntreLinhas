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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.TipoMaterial
import br.edu.ifpe.entrelinhas.ui.features.components.Bloco
import br.edu.ifpe.entrelinhas.ui.features.components.BotaoPrincipal
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.FolhaFormulario
import br.edu.ifpe.entrelinhas.ui.features.components.Seletor
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import br.edu.ifpe.entrelinhas.ui.util.reaisParaCentavos
import kotlin.math.roundToLong

// Tudo o que a folha entrega ao ViewModel.
data class NovoMaterialDados(
    val nome: String,
    val tipoId: Long?,          // não nulo = tipo que já existia
    val novoTipoNome: String?,  // preenchido quando é para criar um tipo novo
    val unidade: String,
    val quantidade: Double,
    val avisarEm: Double,
    val custoUnidade: Long,     // centavos, calculado: valor pago ÷ quantidade
    val linkLoja: String?
)

// Folha para cadastrar um material, como na tela "Novo material" do protótipo.
@Composable
fun NovoMaterialSheet(
    tipos: List<TipoMaterial>,
    onFechar: () -> Unit,
    onSalvar: (NovoMaterialDados) -> Unit
) {
    val unidades = stringArrayResource(R.array.unidades_material)

    var nome by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf<TipoMaterial?>(null) } // null = criar tipo novo
    var novoTipo by remember { mutableStateOf("") }
    var indiceUnidade by remember { mutableStateOf(0) }
    var quantidade by remember { mutableStateOf("") }
    var avisarEm by remember { mutableStateOf("10") }
    var valorPago by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    var erro by remember { mutableStateOf<String?>(null) }
    val msgNome = stringResource(R.string.erro_nome_material)
    val msgTipo = stringResource(R.string.erro_nome_tipo)
    val msgValor = stringResource(R.string.erro_valor_invalido)
    val textoNovoTipo = stringResource(R.string.material_tipo_novo)

    // Custo por unidade = valor pago ÷ quantidade (em centavos).
    // Campo vazio vale 0; texto inválido deixa o custo como null.
    val qtdAtual = if (quantidade.isBlank()) 0.0 else numero(quantidade)
    val pagoAtual = if (valorPago.isBlank()) 0L else reaisParaCentavos(valorPago)
    val custoCalculado: Long? = if (pagoAtual == null) {
        null
    } else if (qtdAtual != null && qtdAtual > 0) {
        (pagoAtual / qtdAtual).roundToLong()
    } else {
        0L
    }

    FolhaFormulario(
        titulo = stringResource(R.string.material_dialog_titulo),
        onFechar = onFechar
    ) {
        Bloco(stringResource(R.string.material_nome)) {
            Campo(
                valor = nome,
                onMudou = {
                    nome = it
                    erro = null
                },
                dica = stringResource(R.string.material_nome_dica)
            )
        }

        Bloco(stringResource(R.string.material_tipo)) {
            Seletor(
                escolhido = tipo?.nome ?: textoNovoTipo,
                dica = textoNovoTipo,
                opcoes = listOf(textoNovoTipo) + tipos.map { it.nome },
                onEscolher = { indice ->
                    tipo = if (indice == 0) null else tipos[indice - 1]
                    erro = null
                }
            )
        }

        if (tipo == null) {
            Campo(
                valor = novoTipo,
                onMudou = {
                    novoTipo = it
                    erro = null
                },
                dica = stringResource(R.string.material_tipo_novo_dica)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Bloco(stringResource(R.string.material_unidade), Modifier.weight(1f)) {
                // Lista fixa: não dá para digitar nem apagar a unidade.
                Seletor(
                    escolhido = unidades[indiceUnidade],
                    dica = stringResource(R.string.material_unidade),
                    opcoes = unidades.toList(),
                    onEscolher = { indice -> indiceUnidade = indice }
                )
            }
            Bloco(stringResource(R.string.material_quantidade), Modifier.weight(1f)) {
                Campo(
                    valor = quantidade,
                    onMudou = {
                        quantidade = it
                        erro = null
                    },
                    dica = "0",
                    teclado = KeyboardType.Decimal
                )
            }
            Bloco(stringResource(R.string.material_avisar_em), Modifier.weight(1f)) {
                Campo(
                    valor = avisarEm,
                    onMudou = {
                        avisarEm = it
                        erro = null
                    },
                    dica = "10",
                    teclado = KeyboardType.Decimal
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
            Bloco(stringResource(R.string.material_link), Modifier.weight(1f)) {
                Campo(
                    valor = link,
                    onMudou = { link = it },
                    dica = "https://",
                    teclado = KeyboardType.Uri
                )
            }
        }

        // Mostra o custo por unidade calculado, na hora, enquanto ela digita.
        if (valorPago.isNotBlank()) {
            val temConta = custoCalculado != null && qtdAtual != null && qtdAtual > 0
            Text(
                text = if (temConta && custoCalculado != null) {
                    stringResource(R.string.material_custo_calculado, formatarReais(custoCalculado))
                } else {
                    stringResource(R.string.material_custo_sem_quantidade)
                },
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }

        erro?.let { mensagem ->
            Text(text = mensagem, fontSize = 13.sp, color = NegativoTexto)
        }

        BotaoPrincipal(
            texto = stringResource(R.string.material_salvar),
            onClick = {
                val aviso = if (avisarEm.isBlank()) 0.0 else numero(avisarEm)

                if (nome.isBlank()) {
                    erro = msgNome
                } else if (tipo == null && novoTipo.isBlank()) {
                    erro = msgTipo
                } else if (qtdAtual == null || qtdAtual < 0 || aviso == null || aviso < 0 || custoCalculado == null) {
                    erro = msgValor
                } else {
                    onSalvar(
                        NovoMaterialDados(
                            nome = nome.trim(),
                            tipoId = tipo?.id,
                            novoTipoNome = if (tipo == null) novoTipo.trim() else null,
                            unidade = unidades[indiceUnidade],
                            quantidade = qtdAtual,
                            avisarEm = aviso,
                            custoUnidade = custoCalculado,
                            linkLoja = link.trim().ifBlank { null }
                        )
                    )
                    onFechar()
                }
            }
        )
    }
}

// "1,5" ou "1.5" viram 1.5; texto inválido vira null.
private fun numero(texto: String): Double? =
    texto.trim().replace(",", ".").toDoubleOrNull()