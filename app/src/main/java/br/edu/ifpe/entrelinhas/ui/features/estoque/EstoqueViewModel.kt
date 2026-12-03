package br.edu.ifpe.entrelinhas.ui.features.estoque

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import br.edu.ifpe.entrelinhas.data.local.AppDatabase
import br.edu.ifpe.entrelinhas.data.local.entity.CompraMaterial
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.TipoMaterial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

class EstoqueViewModel(application: Application) : AndroidViewModel(application) {

    private val banco = AppDatabase.getInstance(application)

    val materiais: StateFlow<List<Material>> = banco.materialDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val tipos: StateFlow<List<TipoMaterial>> = banco.tipoMaterialDao().listar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _erro = MutableStateFlow(false)
    val erro: StateFlow<Boolean> = _erro

    fun salvarMaterial(dados: NovoMaterialDados) = executar {
        banco.withTransaction {
            val tipoId = dados.tipoId
                ?: banco.tipoMaterialDao().inserir(TipoMaterial(nome = dados.novoTipoNome.orEmpty()))
            banco.materialDao().inserir(
                Material(
                    nome = dados.nome,
                    tipoId = tipoId,
                    unidade = dados.unidade,
                    quantidade = dados.quantidade,
                    avisarEm = dados.avisarEm,
                    custoUnidade = dados.custoUnidade,
                    links = dados.links.joinToString("|")
                )
            )
        }
    }

    fun atualizarMaterial(id: Long, dados: NovoMaterialDados) = executar {
        banco.withTransaction {
            val tipoId = dados.tipoId
                ?: banco.tipoMaterialDao().inserir(TipoMaterial(nome = dados.novoTipoNome.orEmpty()))
            
            val atual = banco.materialDao().buscarPorId(id)
            if (atual != null) {
                banco.materialDao().atualizar(
                    atual.copy(
                        nome = dados.nome,
                        tipoId = tipoId,
                        unidade = dados.unidade,
                        quantidade = dados.quantidade,
                        avisarEm = dados.avisarEm,
                        custoUnidade = dados.custoUnidade,
                        links = dados.links.joinToString("|")
                    )
                )
            }
        }
    }

    fun excluirMaterial(material: Material) = executar {
        banco.materialDao().excluir(material)
    }

    fun registrarCompra(materialId: Long, quantidade: Double, valorPago: Long) = executar {
        banco.withTransaction {
            val atual = banco.materialDao().buscarPorId(materialId) ?: return@withTransaction
            
            val novaQuantidade = atual.quantidade + quantidade
            val custo = if (novaQuantidade > 0) {
                val valorTotalAtual = atual.quantidade * atual.custoUnidade
                ((valorTotalAtual + valorPago) / novaQuantidade).roundToLong()
            } else {
                atual.custoUnidade
            }

            banco.compraMaterialDao().inserir(
                CompraMaterial(
                    materialId = materialId,
                    quantidade = quantidade,
                    valorPago = valorPago,
                    data = System.currentTimeMillis()
                )
            )
            banco.materialDao().atualizar(
                atual.copy(quantidade = novaQuantidade, custoUnidade = custo)
            )
        }
    }

    private fun executar(acao: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                acao()
                _erro.value = false
            } catch (e: Exception) {
                _erro.value = true
                Log.e("EstoqueViewModel", "Erro no banco", e)
            }
        }
    }
}
