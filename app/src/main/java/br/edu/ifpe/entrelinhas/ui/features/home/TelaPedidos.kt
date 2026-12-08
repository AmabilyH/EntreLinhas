package br.edu.ifpe.entrelinhas.ui.features.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Pedido
import br.edu.ifpe.entrelinhas.model.PedidoComItens
import br.edu.ifpe.entrelinhas.ui.features.components.cartao
import br.edu.ifpe.entrelinhas.ui.features.login.DialogoConta
import br.edu.ifpe.entrelinhas.ui.features.login.LoginViewModel
import br.edu.ifpe.entrelinhas.ui.features.login.SettingsViewModel
import br.edu.ifpe.entrelinhas.ui.navigation.EspacoBarraInferior
import br.edu.ifpe.entrelinhas.ui.navigation.NavTarget
import br.edu.ifpe.entrelinhas.ui.navigation.TelaComBarra
import br.edu.ifpe.entrelinhas.ui.navigation.irParaAba
import br.edu.ifpe.entrelinhas.ui.theme.FonteCaligrafica
import br.edu.ifpe.entrelinhas.ui.theme.FonteClassica
import br.edu.ifpe.entrelinhas.ui.theme.VerdePago
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPedidos(
    navController: NavController,
    viewModel: PedidosViewModel = viewModel()
) {
    val pedidos by viewModel.pedidos.collectAsState()
    val abertos by viewModel.abertos.collectAsState()
    val estoqueBaixo by viewModel.estoqueBaixo.collectAsState()
    val produtos by viewModel.produtos.collectAsState()
    val categorias by viewModel.categorias.collectAsState()
    val clientes by viewModel.clientes.collectAsState()
    val cobrancas by viewModel.cobrancas.collectAsState()
    val filtro by viewModel.filtro.collectAsState()
    val ordem by viewModel.ordem.collectAsState()
    val busca by viewModel.busca.collectAsState()
    val ganhoMes by viewModel.ganhoMes.collectAsState()
    val gastoMes by viewModel.gastoMes.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.recalcularPeriodo()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val loginViewModel: LoginViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val prefs by settingsViewModel.userPreferences.collectAsState()

    val contexto = LocalContext.current
    var mostrarNovoPedido by remember { mutableStateOf(false) }
    var mostrarConta by remember { mutableStateOf(false) }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var paraExcluir by remember { mutableStateOf<PedidoComItens?>(null) }
    var paraLembrar by remember { mutableStateOf<Long?>(null) }
    val pendente by viewModel.pendente.collectAsState()
    val erro by viewModel.erro.collectAsState()

    TelaComBarra(
        rotaAtual = NavTarget.Home.route,
        onNavegar = { rota -> navController.irParaAba(rota) }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = EspacoBarraInferior),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Cabecalho(
                    abertos = abertos,
                    onConta = { mostrarConta = true },
                    appName = prefs.appName,
                    ownerPrefix = prefs.ownerPrefix,
                    ownerName = prefs.ownerName,
                    photoUri = prefs.profilePhotoUri,
                    useClassicFont = prefs.useClassicFont
                )
            }

            if (erro) {
                item {
                    Text(text = stringResource(R.string.erro_salvar), color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }
            }

            item { CartaoFaturamento(ganho = ganhoMes, gasto = gastoMes, onClick = {}) }

            if (estoqueBaixo.isNotEmpty()) {
                item { AvisoEstoqueBaixo(nomes = estoqueBaixo.map { it.nome }) }
            }

            if (cobrancas.isNotEmpty()) {
                item {
                    AvisoCobrancas(
                        pedidos = cobrancas,
                        onPago = { p -> viewModel.alternarPago(p) },
                        onLembrarDeNovo = { p -> paraLembrar = p.id }
                    )
                }
            }

            item {
                CampoBusca(valor = busca, onMudou = { b -> viewModel.setBusca(b) })
            }

            item {
                TituloPedidos(onNovoPedido = { mostrarNovoPedido = true }, onAbrirFiltro = { mostrarFiltros = true })
            }

            if (pedidos.isEmpty()) {
                item { MensagemListaVazia() }
            } else {
                items(pedidos, key = { it.pedido.id }) { item ->
                    CartaoPedido(
                        item = item,
                        onAlternarPago = { viewModel.alternarPago(item.pedido) },
                        onAlternarEntregue = {
                            val vaiEntregar = !item.pedido.entregue
                            viewModel.alternarEntregue(item.pedido)
                            if (vaiEntregar && !item.pedido.pago) paraLembrar = item.pedido.id
                        },
                        onExcluir = { paraExcluir = item }
                    )
                }
            }
        }

        if (mostrarFiltros) {
            ModalBottomSheet(
                onDismissRequest = { mostrarFiltros = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                FiltrosConteudo(
                    filtroAtual = filtro,
                    ordemAtual = ordem,
                    onFiltroSelecionado = { f -> viewModel.setFiltro(f); mostrarFiltros = false },
                    onOrdemSelecionada = { o -> viewModel.setOrdem(o); mostrarFiltros = false }
                )
            }
        }

        if (mostrarNovoPedido) {
            NovoPedidoSheet(
                produtos = produtos, categorias = categorias, clientes = clientes,
                onFechar = { mostrarNovoPedido = false },
                onSalvar = { d -> viewModel.salvarPedido(d); mostrarNovoPedido = false }
            )
        }

        if (mostrarConta) {
            DialogoConta(
                email = loginViewModel.email,
                onSair = {
                    mostrarConta = false
                    loginViewModel.sair(contexto) {
                        navController.navigate(NavTarget.Login.route) {
                            popUpTo(NavTarget.Home.route) { inclusive = true }
                        }
                    }
                },
                onFechar = { mostrarConta = false }
            )
        }

        paraExcluir?.let { alvo ->
            AlertDialog(
                onDismissRequest = { paraExcluir = null },
                title = { Text(stringResource(R.string.excluir_pedido_titulo)) },
                text = { Text(stringResource(R.string.excluir_pedido_msg)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.excluirPedido(alvo)
                        paraExcluir = null
                    }) { Text(stringResource(R.string.excluir), color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { paraExcluir = null }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }

        paraLembrar?.let { pedidoId ->
            PrazoCobrancaDialog(
                onConfirmar = { dias -> viewModel.definirLembrete(pedidoId, dias) },
                onFechar = { paraLembrar = null }
            )
        }

        pendente?.let { aguardando ->
            AlertDialog(
                onDismissRequest = { viewModel.cancelarPendente() },
                text = {
                    Text(
                        stringResource(
                            R.string.estoque_insuficiente_msg,
                            aguardando.materiaisEmFalta.joinToString(", ")
                        )
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmarPendente() }) {
                        Text(stringResource(R.string.salvar_mesmo_assim))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.cancelarPendente() }) {
                        Text(stringResource(R.string.cancelar))
                    }
                }
            )
        }
    }
}

@Composable
private fun Cabecalho(
    abertos: Int, onConta: () -> Unit, appName: String, ownerPrefix: String,
    ownerName: String, photoUri: String?, useClassicFont: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).clickable(onClick = onConta).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (photoUri != null) {
                AsyncImage(model = photoUri, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Image(painter = painterResource(id = R.drawable.icone_entrelinhas), contentDescription = null, modifier = Modifier.size(52.dp))
            }
        }

        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = appName,
                fontFamily = if (useClassicFont) FonteClassica else FonteCaligrafica,
                fontSize = 30.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = "$ownerPrefix $ownerName".trim(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        val textoAbertos = if (abertos == 1) stringResource(R.string.um_aberto) else stringResource(R.string.n_abertos, abertos)
        Text(
            text = textoAbertos, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.cartao(20.dp).padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun CartaoFaturamento(
    ganho: Long,
    gasto: Long,
    onClick: () -> Unit
) {
    val lucro = ganho - gasto
    val percentualTexto = if (ganho > 0) {
        "${(lucro * 100.0 / ganho).roundToInt()}%"
    } else {
        "—"
    }
    val fracao = if (ganho > 0) (lucro.toFloat() / ganho).coerceIn(0f, 1f) else 0f
    val positivo = lucro >= 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cartao(32.dp)
            .clickable(onClick = onClick)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.faturamento_titulo).uppercase(),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ValorFaturamento(
                rotulo = stringResource(R.string.ganho),
                valor = formatarReais(ganho),
                cor = MaterialTheme.colorScheme.onSurface
            )
            ValorFaturamento(
                rotulo = stringResource(R.string.gasto),
                valor = formatarReais(gasto),
                cor = MaterialTheme.colorScheme.onSurface
            )
            ValorFaturamento(
                rotulo = stringResource(R.string.lucro),
                valor = formatarReais(lucro),
                cor = if (positivo) VerdePago else MaterialTheme.colorScheme.error,
                subtexto = stringResource(R.string.lucro_percentual, percentualTexto)
            )
        }
        LinearProgressIndicator(
            progress = { fracao },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (positivo) VerdePago else MaterialTheme.colorScheme.error,
            trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun ValorFaturamento(rotulo: String, valor: String, cor: Color, subtexto: String? = null) {
    Column {
        Text(text = rotulo, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = cor)
        if (subtexto != null) {
            Text(text = subtexto, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AvisoEstoqueBaixo(nomes: List<String>) {
    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(22.dp))
        Text(text = buildAnnotatedString { append(stringResource(R.string.estoque_baixo) + " "); withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(nomes.joinToString(", ")) } }, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
private fun CampoBusca(valor: String, onMudou: (String) -> Unit) {
    TextField(
        value = valor, onValueChange = onMudou, modifier = Modifier.fillMaxWidth().cartao(28.dp),
        placeholder = { Text(stringResource(R.string.busca_dica), color = MaterialTheme.colorScheme.onSurfaceVariant) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
        singleLine = true, colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
    )
}

@Composable
private fun TituloPedidos(onNovoPedido: () -> Unit, onAbrirFiltro: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(R.string.pedidos_titulo), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            IconButton(onClick = onAbrirFiltro) { Icon(Icons.Default.FilterAlt, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Button(onClick = onNovoPedido) { Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp)); Text(stringResource(R.string.novo_pedido), modifier = Modifier.padding(start = 6.dp)) }
    }
}

@Composable
private fun MensagemListaVazia() {
    Text(text = stringResource(R.string.lista_vazia), fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().cartao(28.dp).padding(20.dp))
}

@Composable
private fun CartaoPedido(item: PedidoComItens, onAlternarPago: () -> Unit, onAlternarEntregue: () -> Unit, onExcluir: () -> Unit) {
    val context = LocalContext.current
    val pedido = item.pedido
    Column(modifier = Modifier.fillMaxWidth().cartao(28.dp).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Text(text = pedido.nomeCliente, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                if (!pedido.telefone.isNullOrBlank()) {
                    IconButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${pedido.telefone.filter { it.isDigit() }}"))) }, modifier = Modifier.size(24.dp)) { Icon(Icons.AutoMirrored.Filled.Send, null, tint = VerdePago, modifier = Modifier.size(18.dp)) }
                }
            }
            Text(text = formatarReais(pedido.total), fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip(stringResource(if (pedido.pago) R.string.pago else R.string.nao_pago).uppercase(), pedido.pago, VerdePago, onAlternarPago)
                StatusChip(stringResource(if (pedido.entregue) R.string.entregue else R.string.para_fazer).uppercase(), pedido.entregue, MaterialTheme.colorScheme.primary, onAlternarEntregue)
            }
            IconButton(onClick = onExcluir, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
private fun StatusChip(texto: String, ativo: Boolean, corAtiva: Color, onClick: () -> Unit) {
    Text(text = texto, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (ativo) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clip(CircleShape).background(if (ativo) corAtiva else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 6.dp))
}

@Composable
private fun FiltrosConteudo(filtroAtual: FiltroPedido, ordemAtual: OrdemPedido, onFiltroSelecionado: (FiltroPedido) -> Unit, onOrdemSelecionada: (OrdemPedido) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp, start = 24.dp, end = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = stringResource(R.string.filtro_status_titulo), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        FiltroPedido.entries.forEach { op -> ItemSelecao(stringResource(when(op){ FiltroPedido.TODOS->R.string.filtro_todos; FiltroPedido.PAGOS->R.string.filtro_pagos; FiltroPedido.NAO_PAGOS->R.string.filtro_nao_pagos; FiltroPedido.ENTREGUES->R.string.filtro_entregues; else->R.string.filtro_para_fazer }), filtroAtual == op, { onFiltroSelecionado(op) }) }
        HorizontalDivider()
        Text(text = stringResource(R.string.filtro_ordem_titulo), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        OrdemPedido.entries.forEach { op -> ItemSelecao(stringResource(when(op){ OrdemPedido.ANTIGOS->R.string.ordem_antigos; OrdemPedido.RECENTES->R.string.ordem_recentes; OrdemPedido.ALFABETICA->R.string.ordem_alfabetica; OrdemPedido.MAIORES->R.string.ordem_maiores; else->R.string.ordem_menores }), ordemAtual == op, { onOrdemSelecionada(op) }) }
    }
}

@Composable
private fun ItemSelecao(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RadioButton(selected = selecionado, onClick = null)
        Text(text = texto, fontSize = 16.sp, color = if (selecionado) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun resumoDoPedido(item: PedidoComItens): String {
    val itens = item.itens.joinToString(" · ") { i -> "${i.quantidade}× ${i.descricao}" }
    return listOfNotNull(itens.takeIf { it.isNotEmpty() }, item.pedido.observacao?.takeIf { it.isNotBlank() }).joinToString(" · ")
}
