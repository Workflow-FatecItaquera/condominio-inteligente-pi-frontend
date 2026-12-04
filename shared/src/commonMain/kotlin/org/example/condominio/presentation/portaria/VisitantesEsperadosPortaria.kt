package org.example.condominio.presentation.portaria

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDateTime
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*
import org.example.condominio.util.dataHoraFormatada

internal fun LocalDateTime?.diaEHora(): String = if (this == null) "—" else dataHoraFormatada().let { it.take(5) + " " + it.takeLast(5) }

/** Visitas do dia. Tocar em uma a seleciona: é o único lugar em que se escolhe o visitante. */
@Composable
fun VisitantesEsperadosPortaria(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, modifier: Modifier = Modifier) {
    Painel(modifier.fillMaxWidth()) {
        Secao("Visitantes esperados hoje")
        ConteudoCarga(estado.visitantes, acoes.atualizar) { lista ->
            if (lista.isEmpty()) EstadoVazio("Nenhum visitante esperado para hoje.")
            else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${lista.size} ${if (lista.size == 1) "visita" else "visitas"}. Toque para selecionar.", color = CorTextoSecundario, fontSize = 13.sp)
                lista.sortedWith(compareBy<VisitanteEsperado> { !it.emAberto }.thenBy { it.inicio }).forEach { v ->
                    val selecionada = v.id == estado.visitaEmConferencia
                    CartaoVisitante(v, selecionada) { acoes.conferir(if (selecionada) null else v.id) }
                }
            }
        }
    }
}

@Composable
private fun CartaoVisitante(v: VisitanteEsperado, selecionada: Boolean, aoTocar: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    val base = Modifier.fillMaxWidth().semantics { selected = selecionada }
    // Visitas encerradas ficam na lista como consulta.
    val superficie = if (v.emAberto) base.superficieClicavel(forma, if (selecionada) FundoSelecao else CorCampo,
        if (selecionada) CorTerracota else CorBorda, aoTocar) else base
    Row(superficie.padding(10.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FotoDoVisitante(v.foto, v.nome, Modifier.size(60.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(v.nome, fontWeight = FontWeight.Bold, color = CorTexto, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text("Unidade ${v.apartamento} · autorizado por ${v.autorizadoPor}", color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 17.sp)
            Text("De ${v.inicio.diaEHora()} até ${v.fim.diaEHora()}", color = CorTextoSecundario, fontSize = 13.sp)
            v.entrada?.let { entrada ->
                Text("Entrada ${entrada.diaEHora()}" + (v.saida?.let { " · saída ${it.diaEHora()}" } ?: ""), color = CorTexto, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Situacao(v.situacao)
                if (selecionada) Text("Selecionado", color = CorTerracota, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
