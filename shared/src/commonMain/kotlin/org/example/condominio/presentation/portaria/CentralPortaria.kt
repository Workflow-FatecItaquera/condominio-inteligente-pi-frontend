package org.example.condominio.presentation.portaria

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

private val DUAS_COLUNAS = 740.dp

/**
 * Controle de acesso da portaria. Recebe somente [estado] e [acoes]: não acessa rede, sessão nem navegação.
 * Em telas largas, câmera e visitantes ficam lado a lado e as ações ficam fixas embaixo; em telas
 * estreitas tudo rola na ordem câmera, visitantes, ações e histórico.
 */
@Composable
fun CentralPortariaConteudo(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val margem = if (maxWidth < 600.dp) 14.dp else 20.dp
        if (maxWidth >= DUAS_COLUNAS) Column(Modifier.fillMaxSize().padding(margem), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Topo(estado, acoes)
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Coluna(Modifier.weight(.56f)) {
                    Equipamento(estado, acoes)
                    ComparacaoVisualPortaria(estado)
                    Historico(estado, acoes)
                    Ficha(estado)
                }
                Coluna(Modifier.weight(.44f)) { VisitantesEsperadosPortaria(estado, acoes) }
            }
            AcessoDoVisitante(estado, acoes, emLinha = true)
        } else Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(margem),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Topo(estado, acoes)
            Equipamento(estado, acoes)
            ComparacaoVisualPortaria(estado)
            VisitantesEsperadosPortaria(estado, acoes)
            AcessoDoVisitante(estado, acoes, emLinha = false)
            Historico(estado, acoes)
            Ficha(estado)
        }
    }
}

@Composable
private fun Coluna(modifier: Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp), content = conteudo)
}

@Composable
private fun Topo(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Controle de acesso", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = (-.6).sp)
                estado.atualizadoEm?.let { Text("Atualizado às $it", color = CorTextoSecundario, fontSize = 12.sp) }
            }
            acoes.abrirDispositivos?.let {
                TextButton(onClick = it, modifier = Modifier.mao()) { Text("Dispositivos", color = CorTerracota, fontWeight = FontWeight.Bold) }
            }
            IconButton(onClick = acoes.atualizar, modifier = Modifier.mao()) { Icon(icones.getValue("refresh"), "Atualizar dados da portaria", tint = CorTerracota) }
        }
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

/** Equipamento em uso; com mais de um, a troca é feita pelo deviceId. */
@Composable
private fun Equipamento(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    ConteudoCarga(estado.dispositivos, acoes.atualizar) { lista ->
        if (lista.isEmpty()) EstadoVazio(SEM_EQUIPAMENTOS)
        else if (lista.size > 1) Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            lista.forEach { d -> Filtro(d.deviceId, d.id == estado.selecionadoId) { acoes.selecionar(d.id) } }
        }
    }
    estado.selecionado?.let { d ->
        CabecalhoDispositivoPortaria(
            d, estado.salvandoNome, estado.erroNome,
            acoes.renomear?.let { renomear -> { nome: String -> renomear(d.id, nome) } }
        )
    }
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
