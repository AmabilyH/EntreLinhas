package br.edu.ifpe.entrelinhas.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Representa um pedido realizado por um cliente.
// Responsabilidade: armazenar os dados principais de cada pedido.
@Entity
data class Pedido(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val clienteId: Long? = null,

    val nomeCliente: String,

    val telefone: String? = null,

    val data: Long,

    val observacao: String? = null,

    val pago: Boolean = false,

    val entregue: Boolean = false,

    val total: Long,

    // Quando ficou pago e entregue (começa a contar os 5 dias). null = ainda não concluído.
    val concluidoEm: Long? = null,

    // true = saiu da lista depois de concluído; continua valendo para o faturamento.
    val arquivado: Boolean = false,

    // Dia em que o app deve lembrar de cobrar (pedido entregue e não pago). null = sem lembrete.
    val lembrarEm: Long? = null
)