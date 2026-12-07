package br.edu.ifpe.entrelinhas.ui.features.home

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.model.PedidoComItens
import br.edu.ifpe.entrelinhas.ui.features.components.cartao
import br.edu.ifpe.entrelinhas.ui.features.login.DialogoConta
import br.edu.ifpe.entrelinhas.ui.features.login.LoginViewModel
import br.edu.ifpe.entrelinhas.ui.navigation.EspacoBarraInferior
import br.edu.ifpe.entrelinhas.ui.navigation.NavTarget
import br.edu.ifpe.entrelinhas.ui.navigation.TelaComBarra
import br.edu.ifpe.entrelinhas.ui.navigation.irParaAba
import br.edu.ifpe.entrelinhas.ui.theme.AlertaFundo
import br.edu.ifpe.entrelinhas.ui.theme.AlertaIcone
import br.edu.ifpe.entrelinhas.ui.theme.ChipNeutroFundo
import br.edu.ifpe.entrelinhas.ui.theme.FonteCaligrafica
import br.edu.ifpe.entrelinhas.ui.theme.NegativoFundo
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.PrimaryPurple
import br.edu.ifpe.entrelinhas.ui.theme.RoxoProfundo
import br.edu.ifpe.entrelinhas.ui.theme.TextoEscuro
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.theme.VerdePago
import br.edu.ifpe.entrelinhas.ui.theme.VerdePagoFundo
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Tela principal (aba Pedidos).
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

    var mostrarNovoPedido by remember { mutableStateOf(false) }
    val loginViewModel: LoginViewModel = viewModel()
    val contexto = LocalContext.current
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
            item { Cabecalho(abertos = abertos, onConta = { mostrarConta = true }) }

            if (erro) {
                item {
                    Text(
                        text = stringResource(R.string.erro_salvar),
                        color = NegativoTexto,
                        fontSize = 14.sp
                    )
                }
            }

            item { CartaoFaturamento(ganho = 0L, gasto = 0L) }

            if (estoqueBaixo.isNotEmpty()) {
                item { AvisoEstoqueBaixo(nomes = estoqueBaixo.map { it.nome }) }
            }

            if (cobrancas.isNotEmpty()) {
                item {
                    AvisoCobrancas(
                        pedidos = cobrancas,
                        onPago = { viewModel.alternarPago(it) },
                        onLembrarDeNovo = { paraLembrar = it.id }
                    )
                }
            }

            item {
                CampoBusca(
                    valor = busca,
                    onMudou = { viewModel.setBusca(it) }
                )
            }

            item {
                TituloPedidos(
                    onNovoPedido = { mostrarNovoPedido = true },
                    onAbrirFiltro = { mostrarFiltros = true }
                )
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
                            val semPagar = !item.pedido.pago
                            viewModel.alternarEntregue(item.pedido)
                            // Entregou e ainda não recebeu: pergunta se quer ser lembrada de cobrar
                            if (vaiEntregar && semPagar) paraLembrar = item.pedido.id
                        },
                        onExcluir = { paraExcluir = item }
                    )
                }
            }
        }

        if (mostrarFiltros) {
            ModalBottomSheet(
                onDismissRequest = { mostrarFiltros = false },
                sheetState = rememberModalBottomSheetState(),
                containerColor = Color.White
            ) {
                FiltrosConteudo(
                    filtroAtual = filtro,
                    ordemAtual = ordem,
                    onFiltroSelecionado = { 
                        viewModel.setFiltro(it)
                        mostrarFiltros = false
                    },
                    onOrdemSelecionada = { 
                        viewModel.setOrdem(it)
                        mostrarFiltros = false
                    }
                )
            }
        }

        if (mostrarNovoPedido) {
            NovoPedidoSheet(
                produtos = produtos,
                categorias = categorias,
                clientes = clientes,
                onFechar = { mostrarNovoPedido = false },
                onSalvar = { dados ->
                    viewModel.salvarPedido(dados)
                    mostrarNovoPedido = false
                }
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

        paraExcluir?.let { alvo ->
            AlertDialog(
                onDismissRequest = { paraExcluir = null },
                title = { Text(stringResource(R.string.excluir_pedido_titulo)) },
                text = { Text(stringResource(R.string.excluir_pedido_msg)) },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.excluirPedido(alvo)
                        paraExcluir = null
                    }) { Text(stringResource(R.string.excluir)) }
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
    }
}

@Composable
private fun FiltrosConteudo(
    filtroAtual: FiltroPedido,
    ordemAtual: OrdemPedido,
    onFiltroSelecionado: (FiltroPedido) -> Unit,
    onOrdemSelecionada: (OrdemPedido) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp, start = 24.dp, end = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.filtro_status_titulo),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextoEscuro
        )
        
        Column {
            FiltroPedido.entries.forEach { op ->
                ItemSelecao(
                    texto = when(op) {
                        FiltroPedido.TODOS -> stringResource(R.string.filtro_todos)
                        FiltroPedido.PAGOS -> stringResource(R.string.filtro_pagos)
                        FiltroPedido.NAO_PAGOS -> stringResource(R.string.filtro_nao_pagos)
                        FiltroPedido.ENTREGUES -> stringResource(R.string.filtro_entregues)
                        FiltroPedido.PARA_FAZER -> stringResource(R.string.filtro_para_fazer)
                    },
                    selecionado = filtroAtual == op,
                    onClick = { onFiltroSelecionado(op) }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = ChipNeutroFundo)

        Text(
            text = stringResource(R.string.filtro_ordem_titulo),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextoEscuro
        )

        Column {
            OrdemPedido.entries.forEach { op ->
                ItemSelecao(
                    texto = when(op) {
                        OrdemPedido.ANTIGOS -> stringResource(R.string.ordem_antigos)
                        OrdemPedido.RECENTES -> stringResource(R.string.ordem_recentes)
                        OrdemPedido.ALFABETICA -> stringResource(R.string.ordem_alfabetica)
                        OrdemPedido.MAIORES -> stringResource(R.string.ordem_maiores)
                        OrdemPedido.MENORES -> stringResource(R.string.ordem_menores)
                    },
                    selecionado = ordemAtual == op,
                    onClick = { onOrdemSelecionada(op) }
                )
            }
        }
    }
}

@Composable
private fun ItemSelecao(texto: String, selecionado: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = selecionado,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = PrimaryPurple)
        )
        Text(text = texto, fontSize = 16.sp, color = if (selecionado) TextoEscuro else TextoSecundario)
    }
}

@Composable
private fun Cabecalho(abertos: Int, onConta: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.icone_entrelinhas),
            contentDescription = stringResource(R.string.icone_descricao),
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .clickable(onClick = onConta)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontFamily = FonteCaligrafica,
                fontSize = 30.sp,
                color = RoxoProfundo
            )
            Text(
                text = stringResource(R.string.app_subtitulo),
                fontSize = 13.sp,
                color = TextoSecundario
            )
        }

        val textoAbertos = if (abertos == 1) {
            stringResource(R.string.um_aberto)
        } else {
            stringResource(R.string.n_abertos, abertos)
        }
        Text(
            text = textoAbertos,
            fontSize = 13.sp,
            color = TextoSecundario,
            modifier = Modifier
                .cartao(20.dp)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun CartaoFaturamento(ganho: Long, gasto: Long) {
    val lucro = ganho - gasto
    val percentual = if (ganho > 0) lucro * 100.0 / ganho else 0.0
    val fracao = if (ganho > 0) (lucro.toFloat() / ganho).coerceIn(0f, 1f) else 0f
    val positivo = lucro >= 0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cartao(32.dp)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.faturamento_titulo).uppercase(),
                fontSize = 12.sp,
                letterSpacing = 1.5.sp,
                color = TextoSecundario
            )
            Chip(
                texto = stringResource(R.string.lucro_percentual, formatarPercentual(percentual)),
                fundo = if (positivo) VerdePagoFundo else NegativoFundo,
                corTexto = if (positivo) VerdePago else NegativoTexto)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ValorFaturamento(
                rotulo = stringResource(R.string.ganho),
                valor = formatarReais(ganho),
                cor = TextoEscuro
            )
            ValorFaturamento(
                rotulo = stringResource(R.string.gasto),
                valor = formatarReais(gasto),
                cor = TextoEscuro
            )
            ValorFaturamento(
                rotulo = stringResource(R.string.lucro),
                valor = formatarReais(lucro),
                cor = if (positivo) VerdePago else NegativoTexto
            )
        }

        // Barra de progresso: quanto do ganho virou lucro
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(ChipNeutroFundo)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fracao)
                    .fillMaxHeight()
                    .background(VerdePago)
            )
        }
    }
}

@Composable
private fun ValorFaturamento(rotulo: String, valor: String, cor: Color) {
    Column {
        Text(text = rotulo, fontSize = 13.sp, color = TextoSecundario)
        Text(
            text = valor,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = cor
        )
    }
}

@Composable
private fun AvisoEstoqueBaixo(nomes: List<String>) {
    val rotulo = stringResource(R.string.estoque_baixo)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AlertaFundo)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = AlertaIcone,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = buildAnnotatedString {
                append(rotulo)
                append(" ")
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(nomes.joinToString(", "))
                }
            },
            fontSize = 15.sp,
            color = TextoEscuro,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

@Composable
private fun CampoBusca(valor: String, onMudou: (String) -> Unit) {
    TextField(
        value = valor,
        onValueChange = onMudou,
        modifier = Modifier
            .fillMaxWidth()
            .cartao(28.dp),
        placeholder = {
            Text(
                text = stringResource(R.string.busca_dica),
                fontSize = 16.sp,
                color = TextoSecundario
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = TextoSecundario,
                modifier = Modifier.size(22.dp)
            )
        },
        trailingIcon = {
            if (valor.isNotEmpty()) {
                IconButton(onClick = { onMudou("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Limpar",
                        tint = TextoSecundario
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = PrimaryPurple
        )
    )
}

@Composable
private fun TituloPedidos(onNovoPedido: () -> Unit, onAbrirFiltro: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.pedidos_titulo),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextoEscuro
            )
            IconButton(onClick = onAbrirFiltro) {
                Icon(
                    imageVector = Icons.Default.FilterAlt,
                    contentDescription = "Filtro",
                    tint = TextoSecundario
                )
            }
        }

        Button(
            onClick = onNovoPedido,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPurple)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.novo_pedido),
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

@Composable
private fun MensagemListaVazia() {
    Text(
        text = stringResource(R.string.lista_vazia),
        fontSize = 15.sp,
        color = TextoSecundario,
        modifier = Modifier
            .fillMaxWidth()
            .cartao(28.dp)
            .padding(20.dp)
    )
}

@Composable
private fun CartaoPedido(
    item: PedidoComItens,
    onAlternarPago: () -> Unit,
    onAlternarEntregue: () -> Unit = {},
    onExcluir: () -> Unit = {}
) {
    val context = LocalContext.current
    val pedido = item.pedido
    val resumo = resumoDoPedido(item)
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cartao(28.dp)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pedido.nomeCliente,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoEscuro
                )
                
                if (!pedido.telefone.isNullOrBlank()) {
                    IconButton(
                        onClick = {
                            val numero = pedido.telefone.filter { it.isDigit() }
                            val final = if (numero.length <= 11) "55$numero" else numero
                            val uri = Uri.parse("https://wa.me/$final")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.padding(start = 4.dp).size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.enviar_whatsapp),
                            tint = VerdePago,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Text(
                text = formatarReais(pedido.total),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoEscuro
            )
        }
        if (resumo.isNotEmpty()) {
            Text(text = resumo, fontSize = 15.sp, color = TextoSecundario)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Chip(
                    texto = stringResource(if (pedido.pago) R.string.pago else R.string.nao_pago).uppercase(),
                    fundo = if (pedido.pago) VerdePago else ChipNeutroFundo,
                    corTexto = if (pedido.pago) Color.White else TextoSecundario,
                    onClick = onAlternarPago
                )
                Chip(
                    texto = stringResource(if (pedido.entregue) R.string.entregue else R.string.para_fazer).uppercase(),
                    fundo = if (pedido.entregue) PrimaryPurple else ChipNeutroFundo,
                    corTexto = if (pedido.entregue) Color.White else TextoSecundario,
                    onClick = onAlternarEntregue
                )
            }
            Text(
                text = formatarData(pedido.data),
                fontSize = 12.sp,
                color = TextoSecundario,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.excluir_pedido),
                tint = TextoSecundario,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onExcluir)
                    .padding(8.dp)
                    .size(20.dp)
            )
        }
    }
}

@Composable
private fun Chip(texto: String, fundo: Color, corTexto: Color, onClick: () -> Unit = {}) {
    Text(
        text = texto,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = corTexto,
        maxLines = 1,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .background(fundo, CircleShape)
            .padding(horizontal = 12.dp, vertical = 6.dp)

    )
}
// "6× Foto Polaroid · Com a frase ..." (itens, depois a observação)
private fun resumoDoPedido(item: PedidoComItens): String {
    val itens = item.itens.joinToString(" · ") { "${it.quantidade}× ${it.descricao}" }
    val observacao = item.pedido.observacao?.takeIf { it.isNotBlank() }
    return listOfNotNull(itens.takeIf { it.isNotEmpty() }, observacao).joinToString(" · ")
}

private fun formatarPercentual(valor: Double): String =
    String.format(Locale.forLanguageTag("pt-BR"), "%.1f%%", valor)

// "06 de out."
private fun formatarData(milissegundos: Long): String =
    SimpleDateFormat("dd 'de' MMM", Locale.forLanguageTag("pt-BR")).format(Date(milissegundos))
