package br.edu.ifpe.entrelinhas.ui.features.estoque

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.TipoMaterial
import br.edu.ifpe.entrelinhas.ui.features.components.Bloco
import br.edu.ifpe.entrelinhas.ui.features.components.BotaoPrincipal
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.FolhaFormulario
import br.edu.ifpe.entrelinhas.ui.features.components.GrupoFormulario
import br.edu.ifpe.entrelinhas.ui.features.components.Rotulo
import br.edu.ifpe.entrelinhas.ui.features.components.Seletor
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import br.edu.ifpe.entrelinhas.ui.util.reaisParaCentavos
import kotlin.math.roundToLong

data class NovoMaterialDados(
    val nome: String,
    val tipoId: Long?,
    val novoTipoNome: String?,
    val unidade: String,
    val quantidade: Double,
    val avisarEm: Double,
    val custoUnidade: Long,
    val links: List<String>
)

@Composable
fun NovoMaterialSheet(
    tipos: List<TipoMaterial>,
    materialEdicao: Material? = null,
    onFechar: () -> Unit,
    onSalvar: (NovoMaterialDados) -> Unit
) {
    val unidades = stringArrayResource(R.array.unidades_material)

    var nome by remember { mutableStateOf(materialEdicao?.nome ?: "") }
    var tipo by remember(materialEdicao, tipos) { 
        mutableStateOf(materialEdicao?.let { m -> tipos.find { it.id == m.tipoId } }) 
    }
    var novoTipo by remember { mutableStateOf("") }
    
    var indiceUnidade by remember { 
        mutableStateOf(
            if (materialEdicao != null) {
                unidades.indexOf(materialEdicao.unidade).coerceAtLeast(0)
            } else 0
        )
    }
    
    var quantidade by remember { mutableStateOf(materialEdicao?.quantidade?.toString() ?: "") }
    var avisarEm by remember { mutableStateOf(materialEdicao?.avisarEm?.toString() ?: "10") }
    var valorPago by remember { mutableStateOf("") }
    
    // Lista de links (máximo 10)
    val links = remember { 
        val initialLinks = materialEdicao?.links?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
        mutableStateListOf<String>().apply { 
            addAll(initialLinks)
            if (isEmpty()) add("") 
        }
    }

    var erro by remember { mutableStateOf<String?>(null) }
    val msgNome = stringResource(R.string.erro_nome_material)
    val msgTipo = stringResource(R.string.erro_nome_tipo)
    val msgValor = stringResource(R.string.erro_valor_invalido)
    val textoNovoTipo = stringResource(R.string.material_tipo_novo)

    val qtdAtual = if (quantidade.isBlank()) 0.0 else numero(quantidade)
    val pagoAtual = if (valorPago.isBlank()) null else reaisParaCentavos(valorPago)
    
    val custoCalculado: Long = if (pagoAtual != null && qtdAtual != null && qtdAtual > 0) {
        (pagoAtual / qtdAtual).roundToLong()
    } else {
        materialEdicao?.custoUnidade ?: 0L
    }

    FolhaFormulario(
        titulo = if (materialEdicao == null) stringResource(R.string.material_dialog_titulo) else stringResource(R.string.material_dialog_titulo_editar),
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

        Bloco(stringResource(R.string.material_valor_pago)) {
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

        if (valorPago.isNotBlank()) {
            Text(
                text = stringResource(R.string.material_custo_calculado, formatarReais(custoCalculado)),
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }

        // Seção de Links/Fornecedores
        GrupoFormulario {
            Rotulo(stringResource(R.string.material_links_titulo))
            
            links.forEachIndexed { index, link ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Campo(
                            valor = link,
                            onMudou = { links[index] = it },
                            dica = stringResource(R.string.material_link_dica),
                            teclado = KeyboardType.Uri
                        )
                    }
                    if (links.size > 1) {
                        IconButton(onClick = { links.removeAt(index) }) {
                            Icon(Icons.Default.Delete, null, tint = NegativoTexto, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            
            if (links.size < 10) {
                BotaoPrincipal(
                    texto = stringResource(R.string.material_add_link),
                    comMais = true,
                    onClick = { links.add("") }
                )
            }
        }

        erro?.let { mensagem ->
            Text(text = mensagem, fontSize = 13.sp, color = NegativoTexto)
        }

        BotaoPrincipal(
            texto = stringResource(R.string.material_salvar),
            onClick = {
                val aviso = if (avisarEm.isBlank()) 0.0 else numero(avisarEm)
                val linksFinais = links.map { it.trim() }.filter { it.isNotBlank() }

                if (nome.isBlank()) {
                    erro = msgNome
                } else if (tipo == null && novoTipo.isBlank()) {
                    erro = msgTipo
                } else if (qtdAtual == null || qtdAtual < 0 || aviso == null || aviso < 0) {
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
                            links = linksFinais
                        )
                    )
                    onFechar()
                }
            }
        )
    }
}

private fun numero(texto: String): Double? =
    texto.trim().replace(",", ".").toDoubleOrNull()
