package br.edu.ifpe.entrelinhas.ui.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Pedido
import br.edu.ifpe.entrelinhas.ui.theme.AlertaFundo
import br.edu.ifpe.entrelinhas.ui.theme.AlertaIcone
import br.edu.ifpe.entrelinhas.ui.theme.TextoEscuro
import br.edu.ifpe.entrelinhas.ui.util.formatarReais

// Aviso no topo da tela inicial: pedidos entregues cujo prazo de cobrança venceu.
@Composable
fun AvisoCobrancas(
    pedidos: List<Pedido>,
    onPago: (Pedido) -> Unit,
    onLembrarDeNovo: (Pedido) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AlertaFundo)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = AlertaIcone,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = stringResource(R.string.cobranca_titulo),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextoEscuro,
                modifier = Modifier.padding(start = 10.dp)
            )
        }

        pedidos.forEach { pedido ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${pedido.nomeCliente} · ${formatarReais(pedido.total)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoEscuro
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onPago(pedido) }) {
                        Text(stringResource(R.string.cobranca_ja_pago))
                    }
                    TextButton(onClick = { onLembrarDeNovo(pedido) }) {
                        Text(stringResource(R.string.cobranca_lembrar_de_novo))
                    }
                }
            }
        }
    }
}
