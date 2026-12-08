package br.edu.ifpe.entrelinhas.ui.features.estoque

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import br.edu.ifpe.entrelinhas.ui.util.formatarQuantidade
import br.edu.ifpe.entrelinhas.ui.util.formatarReais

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
    
    var materialParaEditar by remember { mutableStateOf<Material?>(null) }
    var materialParaExcluir by remember { mutableStateOf<Material?>(null) }
    var materialDaCompra by remember { mutableStateOf<Material?>(null) }
    
    var linksParaEscolher by remember { mutableStateOf<List<String>?>(null) }
    val uriHandler = LocalUriHandler.current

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
                        color = MaterialTheme.colorScheme.error,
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        onNovaCompra = { materialDaCompra = material },
                        onEditar = { materialParaEditar = material },
                        onExcluir = { materialParaExcluir = material },
                        onAbrirLinks = { links ->
                            if (links.size == 1) {
                                try { uriHandler.openUri(links[0]) } catch (e: Exception) {}
                            } else {
                                linksParaEscolher = links
                            }
                        }
                    )
                }
            }
        }

        // Sheets e Dialogs permanecem os mesmos, mas agora usam o containerColor do tema
        if (mostrarNovo || materialParaEditar != null) {
            NovoMaterialSheet(
                tipos = tipos,
                materialEdicao = materialParaEditar,
                onFechar = { 
                    mostrarNovo = false
                    materialParaEditar = null
                },
                onSalvar = { dados -> 
                    if (materialParaEditar != null) {
                        viewModel.atualizarMaterial(materialParaEditar!!.id, dados)
                    } else {
                        viewModel.salvarMaterial(dados)
                    }
                }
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

        if (materialParaExcluir != null) {
            AlertDialog(
                onDismissRequest = { materialParaExcluir = null },
                title = { Text(stringResource(R.string.excluir_material_titulo)) },
                text = { Text(stringResource(R.string.excluir_material_msg, materialParaExcluir?.nome ?: "")) },
                confirmButton = {
                    TextButton(onClick = {
                        materialParaExcluir?.let { viewModel.excluirMaterial(it) }
                        materialParaExcluir = null
                    }) {
                        Text(stringResource(R.string.excluir), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { materialParaExcluir = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }
        
        linksParaEscolher?.let { links ->
            AlertDialog(
                onDismissRequest = { linksParaEscolher = null },
                title = { Text(stringResource(R.string.escolher_fornecedor_titulo)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        links.forEachIndexed { index, url ->
                            TextButton(
                                onClick = {
                                    try { uriHandler.openUri(url) } catch (e: Exception) {}
                                    linksParaEscolher = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.loja_n, index + 1))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { linksParaEscolher = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }
    }
}

@Composable
private fun CartaoMaterial(
    material: Material, 
    onNovaCompra: () -> Unit,
    onEditar: () -> Unit,
    onExcluir: () -> Unit,
    onAbrirLinks: (List<String>) -> Unit
) {
    val links = remember(material.links) { 
        material.links?.split("|")?.filter { it.isNotBlank() } ?: emptyList() 
    }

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
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${formatarQuantidade(material.quantidade)} ${material.unidade}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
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
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(
                    onClick = onNovaCompra,
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Text("+ " + stringResource(R.string.estoque_nova_compra))
                }
                
                if (links.isNotEmpty()) {
                    IconButton(
                        onClick = { onAbrirLinks(links) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = stringResource(R.string.estoque_carrinho),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Row {
                IconButton(onClick = onEditar, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = stringResource(R.string.editar),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onExcluir, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = stringResource(R.string.excluir),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
