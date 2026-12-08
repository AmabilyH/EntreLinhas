package br.edu.ifpe.entrelinhas.ui.features.produtos

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Categoria
import br.edu.ifpe.entrelinhas.data.local.entity.Produto
import br.edu.ifpe.entrelinhas.ui.features.categorias.CategoriaSheet
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.Rotulo
import br.edu.ifpe.entrelinhas.ui.features.components.cartao
import br.edu.ifpe.entrelinhas.ui.navigation.EspacoBarraInferior
import br.edu.ifpe.entrelinhas.ui.navigation.NavTarget
import br.edu.ifpe.entrelinhas.ui.navigation.TelaComBarra
import br.edu.ifpe.entrelinhas.ui.navigation.irParaAba
import br.edu.ifpe.entrelinhas.ui.theme.PrimaryPurple
import br.edu.ifpe.entrelinhas.ui.util.formatarReais

@Composable
fun TelaProdutos(
    navController: NavController,
    viewModel: ProdutosViewModel = viewModel()
) {
    val produtos by viewModel.produtos.collectAsState()
    val categorias by viewModel.categorias.collectAsState()
    val materiais by viewModel.materiais.collectAsState()
    val materiaisPorProduto by viewModel.materiaisPorProduto.collectAsState()
    val erro by viewModel.erro.collectAsState()

    var novaCatNome by remember { mutableStateOf("") }
    var novaCatPrecoCombinado by remember { mutableStateOf(false) }

    var categoriaAlvoProduto by remember { mutableStateOf<Categoria?>(null) }
    var produtoParaExcluir by remember { mutableStateOf<Produto?>(null) }
    var produtoParaEditar by remember { mutableStateOf<Produto?>(null) }
    
    var categoriaParaEditar by remember { mutableStateOf<Categoria?>(null) }
    var categoriaParaExcluir by remember { mutableStateOf<Categoria?>(null) }

    val materiaisPorId = remember(materiais) { materiais.associateBy { it.id } }

    TelaComBarra(
        rotaAtual = NavTarget.Produtos.route,
        onNavegar = { rota -> navController.irParaAba(rota) }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = EspacoBarraInferior),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 8.dp)) {
                    Rotulo(stringResource(R.string.atelie_label))
                    Text(
                        text = stringResource(R.string.produtos_titulo),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bloco NOVA CATEGORIA
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().cartao(28.dp).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Rotulo(stringResource(R.string.nova_categoria_label))
                    Campo(valor = novaCatNome, onMudou = { novaCatNome = it }, dica = stringResource(R.string.nova_categoria_dica))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { novaCatPrecoCombinado = !novaCatPrecoCombinado }
                    ) {
                        Checkbox(checked = novaCatPrecoCombinado, onCheckedChange = { novaCatPrecoCombinado = it })
                        Text(text = stringResource(R.string.preco_combinado_checkbox), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            if (novaCatNome.isNotBlank()) {
                                viewModel.salvarCategoria(novaCatNome.trim(), novaCatPrecoCombinado)
                                novaCatNome = ""; novaCatPrecoCombinado = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Icon(Icons.Default.Add, null, Modifier.size(20.dp))
                        Text(stringResource(R.string.criar_categoria_botao), modifier = Modifier.padding(start = 8.dp), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (erro) {
                item { Text(text = stringResource(R.string.erro_salvar), color = MaterialTheme.colorScheme.error, fontSize = 14.sp) }
            }

            categorias.forEach { categoria ->
                val daCategoria = produtos.filter { it.categoriaId == categoria.id }
                item(key = "header-${categoria.id}") {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Rotulo(if (categoria.precoCombinado) "${categoria.nome.uppercase()} · ${stringResource(R.string.categoria_preco_combinado_tag)}" else categoria.nome.uppercase())
                            IconButton(onClick = { categoriaParaEditar = categoria }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                            }
                            IconButton(onClick = { categoriaParaExcluir = categoria }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                            }
                        }
                        Surface(onClick = { categoriaAlvoProduto = categoria }, color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shape = RoundedCornerShape(12.dp)) {
                            Text(text = stringResource(R.string.add_produto_botao), color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                        }
                    }
                }

                if (daCategoria.isEmpty()) {
                    item { Text(text = stringResource(R.string.produtos_vazio), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.padding(start = 4.dp)) }
                } else {
                    items(daCategoria, key = { "prod-${it.id}" }) { produto ->
                        val usados = materiaisPorProduto[produto.id].orEmpty()
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).cartao(24.dp).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = produto.nome, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = if (usados.isNotEmpty()) usados.joinToString(", ") { materiaisPorId[it.materialId]?.nome ?: "" } else stringResource(R.string.produto_sem_material), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(text = if (categoria.precoCombinado) stringResource(R.string.a_combinar) else formatarReais(produto.preco), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            IconButton(onClick = { produtoParaEditar = produto }) { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) }
                            IconButton(onClick = { produtoParaExcluir = produto }) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) }
                        }
                    }
                }
            }
        }

        if (categoriaAlvoProduto != null || produtoParaEditar != null) {
            NovoProdutoSheet(
                categorias = categorias,
                materiais = materiais,
                categoriaInicial = categoriaAlvoProduto,
                produtoEdicao = produtoParaEditar,
                materiaisEdicao = produtoParaEditar?.let { materiaisPorProduto[it.id] }.orEmpty(),
                onFechar = {
                    categoriaAlvoProduto = null
                    produtoParaEditar = null
                },
                onSalvar = { nome, catId, preco, materiaisUsados ->
                    val prodEdicao = produtoParaEditar
                    if (prodEdicao != null) {
                        viewModel.atualizarProduto(
                            prodEdicao.copy(nome = nome, categoriaId = catId, preco = preco),
                            materiaisUsados
                        )
                    } else {
                        viewModel.salvar(nome, catId, preco, materiaisUsados)
                    }
                    categoriaAlvoProduto = null
                    produtoParaEditar = null
                }
            )
        }

        categoriaParaEditar?.let { categoria ->
            CategoriaSheet(
                categoria = categoria,
                onFechar = { categoriaParaEditar = null },
                onSalvar = { novoNome, novoPrecoCombinado ->
                    viewModel.atualizarCategoria(categoria.copy(nome = novoNome, precoCombinado = novoPrecoCombinado))
                    categoriaParaEditar = null
                }
            )
        }

        if (categoriaParaExcluir != null) {
            AlertDialog(
                onDismissRequest = { categoriaParaExcluir = null },
                title = { Text(stringResource(R.string.excluir_categoria_titulo)) },
                text = { Text(stringResource(R.string.excluir_categoria_msg, categoriaParaExcluir?.nome ?: "")) },
                confirmButton = {
                    TextButton(onClick = {
                        categoriaParaExcluir?.let { viewModel.excluirCategoria(it) }
                        categoriaParaExcluir = null
                    }) {
                        Text(stringResource(R.string.excluir), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { categoriaParaExcluir = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }

        if (produtoParaExcluir != null) {
            AlertDialog(
                onDismissRequest = { produtoParaExcluir = null },
                title = { Text(stringResource(R.string.excluir_produto_titulo)) },
                text = { Text(stringResource(R.string.excluir_produto_msg, produtoParaExcluir?.nome ?: "")) },
                confirmButton = {
                    TextButton(onClick = {
                        produtoParaExcluir?.let { viewModel.excluirProduto(it) }
                        produtoParaExcluir = null
                    }) {
                        Text(stringResource(R.string.excluir), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { produtoParaExcluir = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }
    }
}
