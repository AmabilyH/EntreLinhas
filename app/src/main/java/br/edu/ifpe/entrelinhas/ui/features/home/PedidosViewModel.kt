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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

// Pedido que está esperando a confirmação da usuária porque falta material no estoque.
data class PedidoPendente(
    val dados: NovoPedidoDados,
    val materiaisEmFalta: List<String>
)

class PedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val banco = AppDatabase.getInstance(application)

    // true quando alguma operação no banco falhou.
    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    // Se a leitura do banco falhar, a tela mostra a lista vazia.
    val pedidos: StateFlow<List<PedidoComItens>> = banco.pedidoDao().listarComItens()
        .catch { emit(emptyList()) }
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

    // Preenchido quando falta material: a tela mostra a pergunta "Salvar mesmo assim?"
    private val _pendente = MutableStateFlow<PedidoPendente?>(null)
    val pendente: StateFlow<PedidoPendente?> = _pendente

    init {
        arquivarPedidosAntigos()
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
                                    telefone = dados.telefone
                                )
                            )
                        } else {
                            null
                        }

                    val total = dados.itens.sumOf {
                        it.quantidade * it.precoUnitario
                    }

                    // Se o cliente já existia, buscamos o telefone dele para salvar no pedido também
                    val telefoneFinal = dados.telefone ?: clienteId?.let { 
                        banco.clienteDao().buscarPorId(it)?.telefone 
                    }

                    val pedidoId = banco.pedidoDao().inserir(
                        Pedido(
                            clienteId = clienteId,
                            nomeCliente = dados.nome,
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
