package br.edu.ifpe.entrelinhas.ui.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.*
import br.edu.ifpe.entrelinhas.ui.features.components.*
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import br.edu.ifpe.entrelinhas.ui.util.reaisParaCentavos
import java.text.SimpleDateFormat
import java.util.*

data class NovoPedidoDados(
    val clienteId: Long?,
    val nome: String,
    val telefone: String?,
    val salvarCliente: Boolean,
    val dataMillis: Long,
    val observacao: String?,
    val itens: List<ItemPedido>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NovoPedidoSheet(
    produtos: List<Produto>,
    categorias: List<Categoria>,
    clientes: List<Cliente>,
    onFechar: () -> Unit,
    onSalvar: (NovoPedidoDados) -> Unit
) {
    var cliente by remember { mutableStateOf<Cliente?>(null) }
    var nome by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var salvarCliente by remember { mutableStateOf(false) }
    var dataMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var mostrarCalendario by remember { mutableStateOf(false) }

    var categoria by remember { mutableStateOf<Categoria?>(null) }
    var produto by remember { mutableStateOf<Produto?>(null) }
    var quantidade by remember { mutableStateOf("1") }
    var preco by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }

    var itens by remember { mutableStateOf(listOf<ItemPedido>()) }
    var observacao by remember { mutableStateOf("") }

    val categoriasDisponiveis = remember(produtos, categorias) {
        categorias.filter { c -> c.precoCombinado || produtos.any { it.categoriaId == c.id } }
    }
    val produtosDaCategoria = remember(produtos, categoria) {
        produtos.filter { it.categoriaId == categoria?.id }
    }

    val itemPendente = remember(categoria, produto, quantidade, preco, descricao) {
        val qtd = quantidade.toIntOrNull() ?: 0
        if (qtd <= 0) return@remember null
        
        if (categoria?.precoCombinado == true) {
            val centavos = reaisParaCentavos(preco)
            if (descricao.isNotBlank() && centavos != null && centavos > 0) {
                ItemPedido(0, 0, null, descricao.trim(), qtd, centavos)
            } else null
        } else {
            produto?.let { ItemPedido(0, 0, it.id, it.nome, qtd, it.preco) }
        }
    }
    
    val total = (itens + (itemPendente?.let { listOf(it) } ?: emptyList())).sumOf { it.quantidade * it.precoUnitario }

    FolhaFormulario(titulo = "Novo pedido", onFechar = onFechar) {
        Bloco("Cliente") {
            Seletor(
                escolhido = cliente?.nome ?: "Cliente novo",
                dica = "Cliente novo",
                opcoes = listOf("Cliente novo") + clientes.map { it.nome },
                onEscolher = { indice ->
                    if (indice == 0) {
                        cliente = null
                        nome = ""
                        telefone = ""
                    } else {
                        val c = clientes[indice - 1]
                        cliente = c
                        nome = c.nome
                        telefone = c.telefone ?: ""
                    }
                }
            )
        }

        if (cliente == null) {
            Campo(valor = nome, onMudou = { nome = it }, dica = "Nome de quem pediu")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Bloco("Telefone", Modifier.weight(1f)) {
                Campo(valor = telefone, onMudou = { telefone = it }, dica = "(00) 0 0000-0000", teclado = KeyboardType.Phone)
            }
            Bloco("Data", Modifier.weight(1f)) {
                CampoData(dataMillis) { mostrarCalendario = true }
            }
        }

        if (cliente == null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = salvarCliente, onCheckedChange = { salvarCliente = it })
                Text("Salvar cliente", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        GrupoFormulario {
            Rotulo("Itens")
            Seletor(
                escolhido = categoria?.nome, dica = "Categoria",
                opcoes = categoriasDisponiveis.map { it.nome },
                onEscolher = { indice -> 
                    categoria = categoriasDisponiveis[indice]
                    produto = null; preco = ""; descricao = ""
                }
            )

            if (categoria != null && categoria?.precoCombinado == false) {
                Seletor(
                    escolhido = produto?.nome, dica = "Produto",
                    opcoes = produtosDaCategoria.map { it.nome },
                    onEscolher = { indice -> produto = produtosDaCategoria[indice] }
                )
            }

            if (categoria?.precoCombinado == true) {
                Campo(valor = descricao, onMudou = { descricao = it }, dica = "Descrição")
            }

            if (categoria?.precoCombinado == true || produto != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Bloco("Qtd", Modifier.weight(0.8f)) {
                        Campo(valor = quantidade, onMudou = { quantidade = it.filter(Char::isDigit) }, dica = "1", teclado = KeyboardType.Number)
                    }
                    val valorMostrar = if (categoria?.precoCombinado == true) preco else formatarReais(produto?.preco ?: 0L)
                    
                    Bloco(if (categoria?.precoCombinado == true) "Valor" else "Preço", Modifier.weight(1.2f)) {
                        if (categoria?.precoCombinado == true) {
                            Campo(valor = preco, onMudou = { preco = it }, dica = "0,00", teclado = KeyboardType.Decimal)
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = FormaCampo,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ) {
                                Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(start = 16.dp)) {
                                    Text(valorMostrar, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
                BotaoPrincipal(
                    texto = "Adicionar item", comMais = true,
                    habilitado = itemPendente != null,
                    onClick = {
                        itemPendente?.let { itens = itens + it }
                        produto = null; preco = ""; descricao = ""; quantidade = "1"
                    }
                )
            }
        }

        itens.forEachIndexed { i, item ->
            LinhaRemovivel(texto = "${item.quantidade}× ${item.descricao} — ${formatarReais(item.quantidade * item.precoUnitario)}") {
                itens = itens.filterIndexed { index, _ -> index != i }
            }
        }

        Bloco("Observação") {
            Campo(valor = observacao, onMudou = { observacao = it }, dica = "Detalhes extras...", linhaUnica = false)
        }

        Row(
            modifier = Modifier.fillMaxWidth().clip(FormaCampo).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Rotulo("Total", Modifier.weight(1f))
            Text(formatarReais(total), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }

        BotaoPrincipal(
            texto = "Salvar pedido",
            habilitado = itens.isNotEmpty() && (cliente != null || nome.isNotBlank()),
            onClick = {
                onSalvar(NovoPedidoDados(cliente?.id, nome.trim(), telefone.trim(), salvarCliente, dataMillis, observacao.trim(), itens))
            }
        )
    }

    if (mostrarCalendario) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dataMillis)
        DatePickerDialog(
            onDismissRequest = { mostrarCalendario = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { dataMillis = it }
                    mostrarCalendario = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun CampoData(millis: Long, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = FormaCampo,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis)),
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Default.DateRange, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
