package br.edu.ifpe.entrelinhas.ui.features.estoque

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.Rotulo
import br.edu.ifpe.entrelinhas.ui.features.components.TituloComBotao
import br.edu.ifpe.entrelinhas.ui.features.components.cartao
import br.edu.ifpe.entrelinhas.ui.navigation.EspacoBarraInferior
import br.edu.ifpe.entrelinhas.ui.navigation.NavTarget
import br.edu.ifpe.entrelinhas.ui.navigation.TelaComBarra
import br.edu.ifpe.entrelinhas.ui.navigation.irParaAba
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.TextoEscuro
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.util.formatarQuantidade
import br.edu.ifpe.entrelinhas.ui.util.formatarReais

// Aba Estoque: materiais agrupados por tipo, com busca.
@Composable
fun TelaEstoque(
    navController: NavController,
    viewModel: EstoqueViewModel = viewModel()
) {
    val materiais by viewModel.materiais.collectAsState()
    val tipos by viewModel.tipos.collectAsState()
    val erro by viewModel.erro.collectAsState()
    var mostrarNovo by remember { mutableStateOf(false) }
    var busca by remember { mutableStateOf("") }
    var materialDaCompra by remember { mutableStateOf<Material?>(null) }

    // Filtra por nome do material ou nome do tipo
    val filtrados = remember(materiais, tipos, busca) {
        val termo = busca.trim()
        if (termo.isEmpty()) {
            materiais
        } else {
            val nomesDosTipos = tipos.associate { it.id to it.nome }
            materiais.filter {
                it.nome.contains(termo, ignoreCase = true) ||
                        nomesDosTipos[it.tipoId].orEmpty().contains(termo, ignoreCase = true)
            }
        }
    }

    // Um grupo por tipo, só com os tipos que têm material
    val grupos = remember(filtrados, tipos) {
        tipos.mapNotNull { tipo ->
            val lista = filtrados.filter { it.tipoId == tipo.id }
            if (lista.isEmpty()) null else tipo to lista
        }
    }

    TelaComBarra(
        rotaAtual = NavTarget.Estoque.route,
        onNavegar = { rota -> navController.irParaAba(rota) }
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                top = 16.dp,
                end = 20.dp,
                bottom = EspacoBarraInferior
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TituloComBotao(
                    titulo = stringResource(R.string.aba_estoque),
                    botao = stringResource(R.string.novo_material),
                    onClick = { mostrarNovo = true }
                )
            }

            item {
                Campo(
                    valor = busca,
                    onMudou = { busca = it },
                    dica = stringResource(R.string.estoque_busca)
                )
            }

            if (erro) {
                item {
                    Text(
                        text = stringResource(R.string.erro_salvar),
                        color = NegativoTexto,
                        fontSize = 14.sp
                    )
                }
            }

            if (materiais.isEmpty() || grupos.isEmpty()) {
                item {
                    Text(
                        text = stringResource(
                            if (materiais.isEmpty()) R.string.estoque_vazio else R.string.estoque_sem_resultado
                        ),
                        fontSize = 15.sp,
                        color = TextoSecundario,
                        modifier = Modifier
                            .fillMaxWidth()
                            .cartao(28.dp)
                            .padding(20.dp)
                    )
                }
            }

            grupos.forEach { (tipo, lista) ->
                item(key = "tipo-${tipo.id}") {
                    Rotulo(tipo.nome, Modifier.padding(top = 4.dp))
                }
                items(lista, key = { "material-${it.id}" }) { material ->
                    CartaoMaterial(
                        material = material,
                        onNovaCompra = { materialDaCompra = material }
                    )
                }
            }
        }

        if (mostrarNovo) {
            NovoMaterialSheet(
                tipos = tipos,
                onFechar = { mostrarNovo = false },
                onSalvar = { dados -> viewModel.salvarMaterial(dados) }
            )
        }

        materialDaCompra?.let { alvo ->
            NovaCompraSheet(
                material = alvo,
                onFechar = { materialDaCompra = null },
                onSalvar = { quantidade, valorPago ->
                    viewModel.registrarCompra(alvo.id, quantidade, valorPago)
                }
            )
        }
    }
}

@Composable
private fun CartaoMaterial(material: Material, onNovaCompra: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cartao(28.dp)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = material.nome,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoEscuro,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${formatarQuantidade(material.quantidade)} ${material.unidade}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoEscuro
            )
        }
        Text(
            text = stringResource(
                R.string.estoque_detalhe,
                formatarQuantidade(material.avisarEm),
                formatarReais(material.custoUnidade),
                material.unidade
            ),
            fontSize = 13.sp,
            color = TextoSecundario
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onNovaCompra) {
                Text("+ " + stringResource(R.string.estoque_nova_compra))
            }
            val link = material.linkLoja
            if (link != null) {
                TextButton(onClick = {
                    try {
                        uriHandler.openUri(link)
                    } catch (e: Exception) {
                        // link inválido ou sem navegador: ignora
                    }
                }) { Text(stringResource(R.string.estoque_onde_comprar)) }
            }
        }
    }
}
