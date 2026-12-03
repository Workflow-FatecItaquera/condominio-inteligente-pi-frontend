package org.example.condominio.presentation.portaria

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*

internal const val SEM_EQUIPAMENTOS =
    "Este condomínio não tem equipamentos vinculados. O controle de visitantes continua disponível."

/** Equipamentos do condomínio em uso, com busca local e seleção. */
@Composable
fun ListaDispositivosPortaria(
    dispositivos: Carga<List<DispositivoPortaria>>,
    selecionadoId: Long?,
    aoSelecionar: (Long) -> Unit,
    aoTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier,
    aoGerenciar: (() -> Unit)? = null
) {
    Painel(modifier.fillMaxWidth()) {
        Secao("Equipamentos")
        ConteudoCarga(dispositivos, aoTentarNovamente) { lista ->
            var busca by rememberSaveable { mutableStateOf("") }
            val ativados = lista.count { it.situacao == SituacaoDispositivo.ATIVADO }
            if (lista.isNotEmpty()) Text("${lista.size} no total · $ativados ativado(s)", color = CorTextoSecundario, fontSize = 13.sp)
            if (lista.size > 4) CampoTexto("Localizar equipamento", busca, { busca = it }, "Nome, local ou identificador")
            val filtrados = lista.filter { d ->
                busca.isBlank() || listOf(d.nome, d.localizacao.orEmpty(), d.deviceId).any { it.contains(busca, ignoreCase = true) }
            }
            when {
                lista.isEmpty() -> EstadoVazio(SEM_EQUIPAMENTOS)
                filtrados.isEmpty() -> EstadoVazio("Nenhum equipamento corresponde à busca.")
                else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filtrados.forEach { LinhaDispositivo(it, it.id == selecionadoId) { aoSelecionar(it.id) } }
                }
            }
        }
        aoGerenciar?.let { BotaoSecundario("Gerenciar equipamentos", it) }
    }
}

@Composable
private fun Detalhe(texto: String) {
    Text(texto, color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun LinhaDispositivo(d: DispositivoPortaria, selecionado: Boolean, aoClicar: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(forma)
            .background(if (selecionado) FundoSelecao else CorCampo)
            .border(if (selecionado) 2.dp else 1.dp, if (selecionado) CorTerracota else CorBorda, forma)
            .pointerHoverIcon(PointerIcon.Hand)
            .semantics { selected = selecionado }
            .mao().clickable(onClickLabel = "Selecionar equipamento ${d.nome}", onClick = aoClicar)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(d.nome, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = CorTexto, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Situacao(d.situacao.rotulo)
            }
            Detalhe(d.localizacaoExibida)
            Detalhe(d.deviceId)
            Detalhe(d.ultimaMovimentacao?.let { "Movimento: ${it.recebidaEm.comSegundos()}" } ?: "Sem movimentação")
        }
    }
}
