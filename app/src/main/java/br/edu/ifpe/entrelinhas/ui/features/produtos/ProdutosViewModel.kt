package br.edu.ifpe.entrelinhas.ui.features.produtos

import android.app.Application
import android.util.Log
import androidx.room.withTransaction
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.ProdutoMaterial
import kotlinx.coroutines.flow.map
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.edu.ifpe.entrelinhas.data.local.AppDatabase
import br.edu.ifpe.entrelinhas.data.local.entity.Categoria
import br.edu.ifpe.entrelinhas.data.local.entity.Produto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProdutosViewModel(application: Application) : AndroidViewModel(application) {

    private val banco = AppDatabase.getInstance(application)

    val produtos: StateFlow<List<Produto>> = banco.produtoDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categorias: StateFlow<List<Categoria>> = banco.categoriaDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val materiais: StateFlow<List<Material>> = banco.materialDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val materiaisPorProduto: StateFlow<Map<Long, List<ProdutoMaterial>>> =
        banco.produtoMaterialDao().listarTodos()
            .map { vinculos -> vinculos.groupBy { it.produtoId } }
            .catch { emit(emptyMap()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    fun limparErro() {
        _erro.value = false
    }

    fun salvar(nome: String, categoriaId: Long, preco: Long, materiais: List<ProdutoMaterial>) = executar {
        banco.withTransaction {
            val produtoId = banco.produtoDao().inserir(
                Produto(categoriaId = categoriaId, nome = nome, preco = preco)
            )
            banco.produtoMaterialDao().inserirTodos(materiais.map { it.copy(produtoId = produtoId) })
        }
    }

    fun atualizarProduto(produto: Produto, materiais: List<ProdutoMaterial>) = executar {
        banco.withTransaction {
            banco.produtoDao().atualizar(produto)
            banco.produtoMaterialDao().excluirPorProduto(produto.id)
            banco.produtoMaterialDao().inserirTodos(materiais.map { it.copy(produtoId = produto.id) })
        }
    }

    fun salvarCategoria(nome: String, precoCombinado: Boolean) = executar {
        banco.categoriaDao().inserir(Categoria(nome = nome, precoCombinado = precoCombinado))
    }

    fun atualizarCategoria(categoria: Categoria) = executar {
        banco.categoriaDao().atualizar(categoria)
    }

    fun excluirProduto(produto: Produto) = executar {
        banco.produtoDao().excluir(produto)
    }

    fun excluirCategoria(categoria: Categoria) = executar {
        banco.categoriaDao().excluir(categoria)
    }

    private fun executar(acao: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                acao()
                _erro.value = false
            } catch (e: Exception) {
                _erro.value = true
                Log.e("ProdutosViewModel", "Erro na operação do banco", e)
            }
        }
    }
}
