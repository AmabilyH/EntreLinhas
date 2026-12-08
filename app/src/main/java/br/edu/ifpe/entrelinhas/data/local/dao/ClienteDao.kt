package br.edu.ifpe.entrelinhas.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import br.edu.ifpe.entrelinhas.data.local.entity.Cliente
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Insert
    suspend fun inserir(cliente: Cliente): Long

    @Update
    suspend fun atualizar(cliente: Cliente)

    @Query("SELECT * FROM Cliente ORDER BY nome")
    fun listar(): Flow<List<Cliente>>

    @Query("SELECT * FROM Cliente WHERE id = :id")
    suspend fun buscarPorId(id: Long): Cliente?
}