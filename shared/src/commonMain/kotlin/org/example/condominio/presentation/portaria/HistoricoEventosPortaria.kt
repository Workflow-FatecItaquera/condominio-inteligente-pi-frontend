package org.example.condominio.presentation.portaria

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

private fun TipoEventoPortaria.icone() = when (this) {
    TipoEventoPortaria.MOVIMENTACAO -> "camera"
    TipoEventoPortaria.ABERTURA_ENVIADA -> "gate"
    TipoEventoPortaria.ABERTURA_FALHOU -> "alert"
    TipoEventoPortaria.ABERTURA_PENDENTE -> "clock"
}

private fun TipoEventoPortaria.cores(): Pair<Color, Color> =
    if (this == TipoEventoPortaria.ABERTURA_FALHOU) FundoErro to CorVermelho else FundoNeutro to CorTexto

@Composable
fun HistoricoEventosPortaria(
    movimentacoes: Carga<Historico>,
    aberturas: Carga<Historico>,
    aoCarregarMais: (GrupoEvento) -> Unit,
    aoTentarNovamente: () -> Unit,
    modifier: Modifier = Modifier
) {
    Painel(modifier.fillMaxWidth()) {
        Secao("Histórico do equipamento")
        var escolhido by rememberSaveable { mutableStateOf(GrupoEvento.MOVIMENTACAO.name) }
        val grupo = GrupoEvento.valueOf(escolhido)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GrupoEvento.entries.forEach { g -> Filtro(g.rotulo, g == grupo) { escolhido = g.name } }
        }
        ConteudoCarga(if (grupo == GrupoEvento.MOVIMENTACAO) movimentacoes else aberturas, aoTentarNovamente) { historico ->
            if (historico.itens.isEmpty()) EstadoVazio(
                if (grupo == GrupoEvento.MOVIMENTACAO) "Nenhuma movimentação registrada." else "Nenhum pedido de abertura registrado."
            )
            else {
                Text("Exibindo ${historico.itens.size} de ${historico.total}", color = CorTextoSecundario, fontSize = 12.sp)
                Column(Modifier.fillMaxWidth()) {
                    historico.itens.forEachIndexed { i, e ->
                        if (i > 0) Divisor()
                        LinhaEvento(e)
                    }
                }
                if (historico.total > historico.itens.size && historico.itens.size < 100)
                    BotaoSecundario("Carregar anteriores", { aoCarregarMais(grupo) })
            }
        }
    }
}

@Composable
private fun LinhaEvento(e: EventoPortaria) {
    val (fundo, tinta) = e.tipo.cores()
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(34.dp).background(fundo, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icone(e.tipo.icone(), tinta, Modifier.size(18.dp))
        }
        var aberto by rememberSaveable(e.id) { mutableStateOf(false) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(e.titulo, color = CorTexto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(e.em.comSegundos(), color = CorTextoSecundario, fontSize = 12.sp)
            if (aberto) e.detalhes.forEach { Text(it, color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp) }
            if (e.detalhes.isNotEmpty()) Text(
                if (aberto) "Ocultar detalhes" else "Ver detalhes",
                Modifier.mao().clickable { aberto = !aberto }.padding(vertical = 6.dp),
                color = CorTerracota, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}
