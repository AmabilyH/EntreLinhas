package br.edu.ifpe.entrelinhas.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import br.edu.ifpe.entrelinhas.data.local.entity.Pedido
import br.edu.ifpe.entrelinhas.model.PedidoComItens
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    @Transaction
    @Query("SELECT * FROM Pedido WHERE arquivado = 0 ORDER BY entregue ASC, pago DESC, data ASC")
    fun listarComItens(): Flow<List<PedidoComItens>>

    @Query("SELECT * FROM Pedido ORDER BY entregue ASC, pago DESC, data ASC")
    fun listar(): Flow<List<Pedido>>

    @Query("SELECT COUNT(*) FROM Pedido WHERE entregue = 0 AND arquivado = 0")
    fun contarAbertos(): Flow<Int>

    @Insert
    suspend fun inserir(pedido: Pedido): Long

    @Update
    suspend fun atualizar(pedido: Pedido)

    @Delete
    suspend fun deletar(pedido: Pedido)

    @Query("SELECT * FROM Pedido WHERE id = :id")
    suspend fun buscarPorId(id: Long): Pedido?

    // Arquiva os pedidos pagos e entregues desde antes do limite: saem da lista e perdem o que
    // é pessoal (nome e observação). Data, total e itens ficam para o faturamento.
    @Query(
        "UPDATE Pedido SET arquivado = 1, nomeCliente = '', observacao = NULL " +
            "WHERE arquivado = 0 AND pago = 1 AND entregue = 1 " +
            "AND concluidoEm IS NOT NULL AND concluidoEm <= :limite"
    )
    suspend fun arquivarConcluidosAntes(limite: Long)

    // Cobranças vencidas: entregues, não pagas, com o prazo de lembrete já passado.
    @Query(
        "SELECT * FROM Pedido WHERE arquivado = 0 AND pago = 0 AND entregue = 1 " +
            "AND lembrarEm IS NOT NULL AND lembrarEm <= :agora ORDER BY lembrarEm ASC"
    )
    fun listarCobrancasVencidas(agora: Long): Flow<List<Pedido>>

    // Ganho = soma dos pedidos pagos entre duas datas. Pedidos arquivados continuam contando.
    @Query("SELECT COALESCE(SUM(total), 0) FROM Pedido WHERE pago = 1 AND data >= :inicio AND data < :fim")
    fun ganhoEntre(inicio: Long, fim: Long): Flow<Long>
}