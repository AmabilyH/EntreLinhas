package br.edu.ifpe.entrelinhas.ui.features.produtos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifpe.entrelinhas.R
import br.edu.ifpe.entrelinhas.data.local.entity.Categoria
import br.edu.ifpe.entrelinhas.data.local.entity.Material
import br.edu.ifpe.entrelinhas.data.local.entity.Produto
import br.edu.ifpe.entrelinhas.data.local.entity.ProdutoMaterial
import br.edu.ifpe.entrelinhas.ui.features.components.Bloco
import br.edu.ifpe.entrelinhas.ui.features.components.BotaoPrincipal
import br.edu.ifpe.entrelinhas.ui.features.components.Campo
import br.edu.ifpe.entrelinhas.ui.features.components.FolhaFormulario
import br.edu.ifpe.entrelinhas.ui.features.components.GrupoFormulario
import br.edu.ifpe.entrelinhas.ui.features.components.LinhaRemovivel
import br.edu.ifpe.entrelinhas.ui.features.components.Rotulo
import br.edu.ifpe.entrelinhas.ui.features.components.Seletor
import br.edu.ifpe.entrelinhas.ui.theme.NegativoTexto
import br.edu.ifpe.entrelinhas.ui.theme.TextoSecundario
import br.edu.ifpe.entrelinhas.ui.util.formatarQuantidade
import br.edu.ifpe.entrelinhas.ui.util.formatarReais
import br.edu.ifpe.entrelinhas.ui.util.reaisParaCentavos

@Composable
fun NovoProdutoSheet(
    categorias: List<Categoria>,
    materiais: List<Material>,
    categoriaInicial: Categoria? = null,
    produtoEdicao: Produto? = null,
    materiaisEdicao: List<ProdutoMaterial> = emptyList(),
    onFechar: () -> Unit,
    onSalvar: (String, Long, Long, List<ProdutoMaterial>) -> Unit
) {
    // Usamos o produtoEdicao como chave para resetar o estado quando mudar o item editado
    var nome by remember(produtoEdicao) { mutableStateOf(produtoEdicao?.nome ?: "") }
    var categoria by remember(produtoEdicao, categorias, categoriaInicial) { 
        mutableStateOf(
            if (produtoEdicao != null) {
                categorias.find { it.id == produtoEdicao.categoriaId }
            } else {
                categoriaInicial
            }
        ) 
    }
    var preco by remember(produtoEdicao) { 
        mutableStateOf(
            if (produtoEdicao != null) {
                formatarReais(produtoEdicao.preco).replace("R$", "").trim()
            } else ""
        ) 
    }

    var usados by remember(materiaisEdicao) { mutableStateOf(materiaisEdicao) }
    var materialEscolhido by remember { mutableStateOf<Material?>(null) }
    var quantidade by remember { mutableStateOf("") }

    var erro by remember { mutableStateOf<String?>(null) }
    val msgNome = stringResource(R.string.erro_nome_produto)
    val msgCategoria = stringResource(R.string.erro_categoria_produto)
    val msgValor = stringResource(R.string.erro_valor_invalido)
    val msgMaterial = stringResource(R.string.erro_material_obrigatorio)

    FolhaFormulario(
        titulo = if (produtoEdicao == null) stringResource(R.string.produto_dialog_titulo) else stringResource(R.string.produto_dialog_titulo_editar),
        onFechar = onFechar
    ) {
        Bloco(stringResource(R.string.produto_nome)) {
            Campo(
                valor = nome,
                onMudou = {
                    nome = it
                    erro = null
                },
                dica = stringResource(R.string.produto_nome_dica)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Bloco(stringResource(R.string.produto_categoria), Modifier.weight(1f)) {
                Seletor(
                    escolhido = categoria?.nome,
                    dica = stringResource(R.string.produto_categoria),
                    opcoes = categorias.map { it.nome },
                    habilitado = categorias.isNotEmpty(),
                    onEscolher = { indice ->
                        categoria = categorias[indice]
                        erro = null
                    }
                )
            }
            Bloco(stringResource(R.string.produto_preco), Modifier.weight(1f)) {
                Campo(
                    valor = preco,
                    onMudou = {
                        preco = it
                        erro = null
                    },
                    dica = "0,00",
                    teclado = KeyboardType.Decimal
                )
            }
        }

        if (categorias.isEmpty()) {
            Text(
                text = stringResource(R.string.produto_sem_categorias),
                fontSize = 13.sp,
                color = NegativoTexto
            )
        }

        GrupoFormulario {
            Rotulo(stringResource(R.string.produto_materiais_titulo))

            if (materiais.isEmpty()) {
                Text(
                    text = stringResource(R.string.produto_sem_materiais),
                    fontSize = 14.sp,
                    color = TextoSecundario
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Bloco(stringResource(R.string.produto_material_escolha), Modifier.weight(1f)) {
                    Seletor(
                        escolhido = materialEscolhido?.nome,
                        dica = stringResource(R.string.produto_material_escolha),
                        opcoes = materiais.map { it.nome },
                        habilitado = materiais.isNotEmpty(),
                        onEscolher = { indice ->
                            materialEscolhido = materiais[indice]
                            if (quantidade.isBlank()) quantidade = "1"
                            erro = null
                        }
                    )
                }
                Bloco(stringResource(R.string.produto_material_quantidade), Modifier.weight(1f)) {
                    Campo(
                        valor = quantidade,
                        onMudou = {
                            quantidade = it
                            erro = null
                        },
                        dica = "1",
                        teclado = KeyboardType.Decimal
                    )
                }
            }

            BotaoPrincipal(
                texto = stringResource(R.string.produto_adicionar_material),
                comMais = true,
                habilitado = materialEscolhido != null,
                onClick = {
                    val escolhido = materialEscolhido
                    val valor = quantidade.trim().replace(",", ".").toDoubleOrNull()
                    if (escolhido != null && valor != null && valor > 0.0) {
                        usados = usados.filter { it.materialId != escolhido.id } +
                                ProdutoMaterial(
                                    produtoId = produtoEdicao?.id ?: 0,
                                    materialId = escolhido.id,
                                    quantidadePorUnidade = valor
                                )
                        materialEscolhido = null
                        quantidade = ""
                        erro = null
                    } else {
                        erro = msgValor
                    }
                }
            )
        }

        usados.forEachIndexed { indice, item ->
            val material = materiais.firstOrNull { it.id == item.materialId }
            LinhaRemovivel(
                texto = "${material?.nome.orEmpty()} · ${formatarQuantidade(item.quantidadePorUnidade)} ${material?.unidade.orEmpty()}",
                onRemover = { usados = usados.filterIndexed { i, _ -> i != indice } }
            )
        }

        erro?.let { mensagem ->
            Text(text = mensagem, fontSize = 13.sp, color = NegativoTexto)
        }
        BotaoPrincipal(
            texto = stringResource(R.string.produto_salvar),
            habilitado = categorias.isNotEmpty() && materiais.isNotEmpty(),
            onClick = {
                val centavos = if (categoria?.precoCombinado == true && preco.isBlank()) 0L else reaisParaCentavos(preco)
                val escolhida = categoria

                // Tenta adicionar o material que está preenchido nos campos
                var listaMateriais = usados
                val matPendente = materialEscolhido
                val qtdPendente = quantidade.trim().replace(",", ".").toDoubleOrNull()
                
                if (matPendente != null && qtdPendente != null && qtdPendente > 0.0) {
                    listaMateriais = listaMateriais.filter { it.materialId != matPendente.id } +
                            ProdutoMaterial(
                                produtoId = produtoEdicao?.id ?: 0,
                                materialId = matPendente.id,
                                quantidadePorUnidade = qtdPendente
                            )
                }

                if (nome.isBlank()) {
                    erro = msgNome
                } else if (escolhida == null) {
                    erro = msgCategoria
                } else if (centavos == null || centavos < 0) {
                    erro = msgValor
                } else if (listaMateriais.isEmpty()) {
                    erro = msgMaterial
                } else {
                    onSalvar(nome.trim(), escolhida.id, centavos, listaMateriais)
                    onFechar()
                }
            }
        )
    }
}
