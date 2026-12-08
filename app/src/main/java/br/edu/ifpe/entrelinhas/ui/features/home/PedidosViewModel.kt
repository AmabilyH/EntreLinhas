package br.edu.ifpe.entrelinhas.ui.features.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import br.edu.ifpe.entrelinhas.data.local.AppDatabase
import br.edu.ifpe.entrelinhas.data.local.entity.Categoria
import br.edu.ifpe.entrelinhas.data.local.entity.Cliente
import br.edu.ifpe.entrelinhas.data.local.entity.ItemPedido
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.Pedido
import br.edu.ifpe.entrelinhas.data.local.entity.Produto
import br.edu.ifpe.entrelinhas.model.PedidoComItens
import br.edu.ifpe.entrelinhas.ui.util.periodoDoMesAtual
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class FiltroPedido {
    TODOS, PAGOS, NAO_PAGOS, ENTREGUES, PARA_FAZER
}

enum class OrdemPedido {
    ANTIGOS, RECENTES, ALFABETICA, MAIORES, MENORES
}

// Pedido que está esperando a confirmação da usuária porque falta material no estoque.
data class PedidoPendente(
    val dados: NovoPedidoDados,
    val materiaisEmFalta: List<String>
)

class PedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val banco = AppDatabase.getInstance(application)
    private val umDiaEmMilis = TimeUnit.DAYS.toMillis(1)

    // true quando alguma operação no banco falhou.
    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    private val _filtro = MutableStateFlow(FiltroPedido.TODOS)
    val filtro: StateFlow<FiltroPedido> = _filtro

    private val _ordem = MutableStateFlow(OrdemPedido.ANTIGOS)
    val ordem: StateFlow<OrdemPedido> = _ordem

    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca

    // Lista base vinda do banco (não arquivados)
    private val _pedidosBase = banco.pedidoDao().listarComItens()
        .catch { emit(emptyList()) }

    // Aplica o filtro, busca e a ordenação em cima da lista base.
    val pedidos: StateFlow<List<PedidoComItens>> = combine(_pedidosBase, _filtro, _ordem, _busca) { lista, f, o, b ->
        val dateFormat = SimpleDateFormat("dd 'de' MMM", Locale.forLanguageTag("pt-BR"))
        val dateFormatFull = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))
        
        val filtrada = lista.filter { item ->
            // Filtro de status
            val passaFiltro = when (f) {
                FiltroPedido.TODOS -> true
                FiltroPedido.PAGOS -> item.pedido.pago
                FiltroPedido.NAO_PAGOS -> !item.pedido.pago
                FiltroPedido.ENTREGUES -> item.pedido.entregue
                FiltroPedido.PARA_FAZER -> !item.pedido.entregue
            }
            
            // Filtro de busca (nome, data, observação e descrição dos itens)
            val passaBusca = if (b.isBlank()) {
                true
            } else {
                val query = b.lowercase()
                val dataFormatada = dateFormat.format(Date(item.pedido.data)).lowercase()
                val dataFormatadaFull = dateFormatFull.format(Date(item.pedido.data))
                
                item.pedido.nomeCliente.lowercase().contains(query) ||
                (item.pedido.observacao?.lowercase()?.contains(query) ?: false) ||
                dataFormatada.contains(query) ||
                dataFormatadaFull.contains(query) ||
                item.itens.any { it.descricao.lowercase().contains(query) }
            }
            
            passaFiltro && passaBusca
        }

        when (o) {
            OrdemPedido.ANTIGOS -> filtrada.sortedBy { it.pedido.data }
            OrdemPedido.RECENTES -> filtrada.sortedByDescending { it.pedido.data }
            OrdemPedido.ALFABETICA -> filtrada.sortedBy { it.pedido.nomeCliente.lowercase() }
            OrdemPedido.MAIORES -> filtrada.sortedByDescending { it.pedido.total }
            OrdemPedido.MENORES -> filtrada.sortedBy { it.pedido.total }
        }
    }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val abertos: StateFlow<Int> = banco.pedidoDao().contarAbertos()
        .catch { emit(0) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val estoqueBaixo: StateFlow<List<Material>> = banco.materialDao().listarEstoqueBaixo()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Produtos, categorias e clientes para escolher no formulário de novo pedido.
    val produtos: StateFlow<List<Produto>> = banco.produtoDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categorias: StateFlow<List<Categoria>> = banco.categoriaDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val clientes: StateFlow<List<Cliente>> = banco.clienteDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Pedidos entregues, ainda não pagos, cujo prazo de cobrança venceu (conferido ao abrir o app)
    val cobrancas: StateFlow<List<Pedido>> =
        banco.pedidoDao().listarCobrancasVencidas(System.currentTimeMillis())
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _periodo = MutableStateFlow(periodoDoMesAtual())

    fun recalcularPeriodo() {
        _periodo.value = periodoDoMesAtual()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val ganhoMes: StateFlow<Long> = _periodo
        .flatMapLatest { p -> banco.pedidoDao().ganhoEntre(p.inicio, p.fim) }
        .catch { emit(0L) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    @OptIn(ExperimentalCoroutinesApi::class)
    val gastoMes: StateFlow<Long> = _periodo
        .flatMapLatest { p -> banco.compraMaterialDao().gastoEntre(p.inicio, p.fim) }
        .catch { emit(0L) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    // Preenchido quando falta material: a tela mostra a pergunta "Salvar mesmo assim?"
    private val _pendente = MutableStateFlow<PedidoPendente?>(null)
    val pendente: StateFlow<PedidoPendente?> = _pendente

    init {
        arquivarPedidosAntigos()
    }

    fun setFiltro(novo: FiltroPedido) {
        _filtro.value = novo
    }

    fun setOrdem(nova: OrdemPedido) {
        _ordem.value = nova
    }

    fun setBusca(nova: String) {
        _busca.value = nova
    }

    fun cancelarPendente() {
        _pendente.value = null
    }

    fun confirmarPendente() {
        val pedido = _pendente.value ?: return
        _pendente.value = null
        salvarPedido(pedido.dados, confirmouFalta = true)
    }

    // Quanto de cada material o pedido gasta: id do material -> quantidade total.
    // Itens sem produto (preço combinado) não gastam estoque.
    private suspend fun gastoDeMateriais(itens: List<ItemPedido>): Map<Long, Double> {
        val total = mutableMapOf<Long, Double>()

        itens.forEach { item ->
            val produtoId = item.produtoId ?: return@forEach

            banco.produtoMaterialDao().buscarPorProduto(produtoId).forEach { uso ->
                total[uso.materialId] =
                    (total[uso.materialId] ?: 0.0) +
                    item.quantidade * uso.quantidadePorUnidade
            }
        }

        return total
    }

    // Grava cliente, pedido e itens juntos e desconta o estoque (RF10).
    // Se faltar material, pede confirmação antes.
    // Se algo falhar no meio, nada fica pela metade.
    fun salvarPedido(dados: NovoPedidoDados, confirmouFalta: Boolean = false) {
        viewModelScope.launch {
            try {
                val gasto = gastoDeMateriais(dados.itens)

                if (!confirmouFalta) {
                    val emFalta = gasto.mapNotNull { (materialId, preciso) ->
                        val material = banco.materialDao().buscarPorId(materialId)

                        if (material != null && material.quantidade < preciso) {
                            material.nome
                        } else {
                            null
                        }
                    }

                    if (emFalta.isNotEmpty()) {
                        _pendente.value = PedidoPendente(dados, emFalta)
                        return@launch
                    }
                }

                banco.withTransaction {
                    val clienteId: Long? = dados.clienteId
                        ?: if (dados.salvarCliente) {
                            banco.clienteDao().inserir(
                                Cliente(
                                    nome = dados.nome,
                                    telefone = dados.telefone?.takeIf { it.isNotBlank() }
                                )
                            )
                        } else {
                            null
                        }

                    val total = dados.itens.sumOf {
                        it.quantidade * it.precoUnitario
                    }

                    val telefoneFinal = dados.telefone?.takeIf { it.isNotBlank() }
                        ?: clienteId?.let { banco.clienteDao().buscarPorId(it)?.telefone }

                    val nomeFinal = dados.nome.ifBlank {
                        clienteId?.let { banco.clienteDao().buscarPorId(it)?.nome } ?: ""
                    }

                    if (clienteId != null) {
                        val clienteExistente = banco.clienteDao().buscarPorId(clienteId)
                        if (clienteExistente != null && (clienteExistente.telefone != telefoneFinal || clienteExistente.nome != nomeFinal)) {
                            banco.clienteDao().atualizar(
                                clienteExistente.copy(
                                    nome = nomeFinal,
                                    telefone = telefoneFinal
                                )
                            )
                        }
                    }

                    val pedidoId = banco.pedidoDao().inserir(
                        Pedido(
                            clienteId = clienteId,
                            nomeCliente = nomeFinal,
                            telefone = telefoneFinal,
                            data = dados.dataMillis,
                            observacao = dados.observacao,
                            total = total
                        )
                    )

                    banco.itemPedidoDao().inserirTodos(
                        dados.itens.map { it.copy(pedidoId = pedidoId) }
                    )

                    // Desconta integralmente o estoque.
                    // Pode ficar negativo se faltar material.
                    gasto.forEach { (materialId, preciso) ->
                        val material = banco.materialDao()
                            .buscarPorId(materialId) ?: return@forEach

                        banco.materialDao().atualizarQuantidade(
                            materialId,
                            material.quantidade - preciso
                        )
                    }
                }

                _erro.value = false

            } catch (e: Exception) {
                _erro.value = true
            }
        }
    }

    // Toda operação simples no banco passa por aqui.
    private fun executar(acao: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                acao()
                _erro.value = false
            } catch (e: Exception) {
                _erro.value = true
            }
        }
    }

    // Toque em PAGO / NÃO PAGO: inverte.
    fun alternarPago(pedido: Pedido) = executar {
        val novoPago = !pedido.pago
        val concluidoEm = if (novoPago && pedido.entregue) System.currentTimeMillis() else null
        
        banco.pedidoDao().atualizar(
            pedido.copy(pago = novoPago, concluidoEm = concluidoEm)
        )
    }

    // Toque em PARA FAZER / ENTREGUE: inverte.
    fun alternarEntregue(pedido: Pedido) = executar {
        val novoEntregue = !pedido.entregue
        val concluidoEm = if (pedido.pago && novoEntregue) System.currentTimeMillis() else null

        banco.pedidoDao().atualizar(
            pedido.copy(entregue = novoEntregue, concluidoEm = concluidoEm)
        )
    }

    // Guarda o dia em que o app deve lembrar de cobrar (dias = null apaga o lembrete).
    fun definirLembrete(pedidoId: Long, dias: Int?) = executar {
        val atual = banco.pedidoDao().buscarPorId(pedidoId) ?: return@executar
        banco.pedidoDao().atualizar(
            atual.copy(lembrarEm = dias?.let { System.currentTimeMillis() + it * umDiaEmMilis })
        )
    }

    private fun arquivarPedidosAntigos() {
        viewModelScope.launch {
            try {
                // Regra: 5 dias após a conclusão (pago e entregue).
                val limite = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(5)
                banco.pedidoDao().arquivarConcluidosAntes(limite)
            } catch (e: Exception) {
                // Falha silenciosa no arquivamento automático
            }
        }
    }

    // Exclui o pedido e devolve ao estoque o que ele gastou (RF16).
    // Os itens saem junto (CASCADE).
    fun excluirPedido(item: PedidoComItens) = executar {
        banco.withTransaction {
            val gasto = gastoDeMateriais(item.itens)

            gasto.forEach { (materialId, quantidade) ->
                val material = banco.materialDao()
                    .buscarPorId(materialId) ?: return@forEach

                banco.materialDao().atualizarQuantidade(
                    materialId,
                    material.quantidade + quantidade
                )
            }

            banco.pedidoDao().deletar(item.pedido)
        }
    }
}
