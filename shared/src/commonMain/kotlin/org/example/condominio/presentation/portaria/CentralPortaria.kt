package org.example.condominio.presentation.portaria

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/** Larguras a partir das quais a central mostra três colunas, duas ou uma com abas. */
private val TRES_COLUNAS = 1180.dp
private val DUAS_COLUNAS = 740.dp

private enum class Aba(val rotulo: String) { PORTAO("Portão"), VISITANTES("Visitantes"), HISTORICO("Histórico"), EQUIPAMENTO("Equipamento") }

/**
 * Central de portaria. Recebe somente [estado] e [acoes]: não acessa rede, sessão nem navegação.
 * Em telas largas, equipamentos, câmera e visitantes ficam visíveis ao mesmo tempo, cada coluna com
 * rolagem própria; em telas estreitas há um seletor de equipamento e abas.
 */
@Composable
fun CentralPortariaConteudo(
    estado: EstadoCentralPortaria,
    acoes: AcoesCentralPortaria,
    modifier: Modifier = Modifier,
    /** Nome do condomínio em uso, exibido ao lado do título. */
    condominio: String = "",
    /** Controle extra do topo, como a troca de condomínio. */
    contexto: @Composable () -> Unit = {}
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val largura = maxWidth
        val margem = if (largura < 600.dp) 14.dp else 20.dp
        if (largura >= DUAS_COLUNAS) Column(Modifier.fillMaxSize().padding(margem), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Topo(estado, acoes, condominio, contexto)
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (largura >= TRES_COLUNAS) {
                    Coluna(Modifier.width(300.dp)) { Equipamentos(estado, acoes) }
                    Coluna(Modifier.weight(1f)) { Operacao(estado, acoes); Historico(estado, acoes); Ficha(estado) }
                    Coluna(Modifier.width(360.dp)) { VisitantesEsperadosPortaria(estado, acoes) }
                } else {
                    Coluna(Modifier.weight(.43f)) { Equipamentos(estado, acoes); VisitantesEsperadosPortaria(estado, acoes) }
                    Coluna(Modifier.weight(.57f)) { Operacao(estado, acoes); Historico(estado, acoes); Ficha(estado) }
                }
            }
        } else Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margem),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Topo(estado, acoes, condominio, contexto)
            var escolhida by rememberSaveable { mutableStateOf(Aba.PORTAO.name) }
            val aba = Aba.valueOf(escolhida)
            val equipamentos = estado.dispositivos.valorOuNull.orEmpty()
            if (equipamentos.isNotEmpty()) CampoSelecao(
                "Equipamento", estado.selecionadoId?.toString().orEmpty(),
                equipamentos.map { it.id.toString() to "${it.nome} · ${it.localizacaoExibida}" },
                { valor -> valor.toLongOrNull()?.let(acoes.selecionar) }
            )
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Aba.entries.forEach { Filtro(it.rotulo, it == aba) { escolhida = it.name } }
            }
            when (aba) {
                Aba.PORTAO -> {
                    if (equipamentos.isEmpty()) Equipamentos(estado, acoes)
                    Operacao(estado, acoes)
                }
                Aba.VISITANTES -> VisitantesEsperadosPortaria(estado, acoes, aoComparar = {
                    acoes.conferir(it); escolhida = Aba.PORTAO.name
                })
                Aba.HISTORICO -> if (estado.selecionado == null) Equipamentos(estado, acoes) else Historico(estado, acoes)
                Aba.EQUIPAMENTO -> { Equipamentos(estado, acoes); Ficha(estado) }
            }
        }
    }
}

@Composable
private fun Coluna(modifier: Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp), content = conteudo)
}

@Composable
private fun Topo(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, condominio: String, contexto: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Central de portaria", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-.6).sp)
                val linha = listOfNotNull(condominio.ifBlank { null }, estado.atualizadoEm?.let { "atualizado às $it" })
                if (linha.isNotEmpty()) Text(linha.joinToString(" · "), color = CorTextoSecundario, fontSize = 12.sp)
            }
            IconButton(onClick = acoes.atualizar, modifier = Modifier.mao()) { Icon(icones.getValue("refresh"), "Atualizar dados da portaria", tint = CorTerracota) }
        }
        contexto()
        estado.falhaDeAtualizacao?.let {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FundoErro).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icone("alert", CorVermelho, Modifier.size(18.dp))
                Text("Falha ao atualizar: $it Os dados exibidos podem estar desatualizados.", color = CorTexto, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun Equipamentos(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    ListaDispositivosPortaria(estado.dispositivos, estado.selecionadoId, acoes.selecionar, acoes.atualizar,
        aoGerenciar = acoes.gerenciarEquipamentos)
}

/**
 * Equipamento selecionado: identificação, abertura, comparação com a câmera demonstrativa e última
 * movimentação. A abertura vem primeiro para o botão não ficar escondido no fim da rolagem.
 */
@Composable
private fun Operacao(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    val d = estado.selecionado
    if (d == null) {
        // Conferir quem chegou não depende de haver equipamento.
        ComparacaoVisualPortaria(estado, acoes)
        Painel(Modifier.fillMaxWidth()) {
            EstadoVazio(
                if (estado.dispositivos.valorOuNull?.isEmpty() == true) "Sem equipamentos, não há câmera nem abertura a operar."
                else "Os detalhes aparecem quando um equipamento estiver disponível."
            )
        }
        return
    }
    CabecalhoDispositivoPortaria(
        d, estado.salvandoNome, estado.erroNome,
        acoes.renomear?.let { renomear -> { nome: String -> renomear(d.id, nome) } }
    )
    PainelAberturaPortao(d, estado, acoes)
    ComparacaoVisualPortaria(estado, acoes)
    PainelMovimentacaoPortaria(d.ultimaMovimentacao)
}

@Composable
private fun Historico(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    if (estado.selecionado != null)
        HistoricoEventosPortaria(estado.movimentacoes, estado.aberturas, acoes.carregarMais, acoes.atualizar)
}

@Composable
private fun Ficha(estado: EstadoCentralPortaria) {
    estado.selecionado?.let { DetalhesDispositivoPortaria(it) }
}
