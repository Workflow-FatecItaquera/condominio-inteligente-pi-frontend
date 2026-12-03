package org.example.condominio.presentation.portaria

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

// Tons usados nos estados da portaria, alinhados ao `Situacao` existente em ResultadosPortal.
internal val FundoErro = Color(0xFFF5DDD1)
internal val FundoAlerta = Color(0xFFF8E3B8)
internal val FundoNeutro = Color(0xFFF5E6D0)
internal val FundoSelecao = Color(0xFFF8E5D1)

/** Mostra progresso, falha (com "Tentar novamente") ou o conteúdo carregado. */
@Composable
internal fun <T> ConteudoCarga(carga: Carga<T>, aoTentarNovamente: (() -> Unit)?, conteudo: @Composable (T) -> Unit) {
    when (carga) {
        Carga.Carregando -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorTerracota, trackColor = CorAreia)
        is Carga.Falha -> Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MascoteLume(Expressao.TRISTE, Modifier.size(42.dp, 56.dp))
            Column(Modifier.weight(1f)) {
                Text(carga.mensagem, color = CorVermelho, fontSize = 14.sp)
                if (aoTentarNovamente != null) TextButton(onClick = aoTentarNovamente) { Text("Tentar novamente") }
            }
        }
        is Carga.Dados -> conteudo(carga.valor)
    }
}

@Composable
internal fun EstadoVazio(texto: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        MascoteLume(Expressao.DUVIDA, Modifier.size(42.dp, 56.dp))
        Text(texto, color = CorTextoSecundario, fontSize = 14.sp)
    }
}

@Composable
internal fun Divisor() {
    androidx.compose.material3.HorizontalDivider(color = CorBorda)
}

/** Opção de filtro ou de aba. */
@Composable
internal fun Filtro(texto: String, ativo: Boolean, aoClicar: () -> Unit) {
    Text(
        texto,
        Modifier.clip(RoundedCornerShape(20.dp)).background(if (ativo) CorTerracota else FundoNeutro)
            .pointerHoverIcon(PointerIcon.Hand).semantics { selected = ativo }
            .clickable(onClickLabel = "Mostrar $texto", onClick = aoClicar)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        color = if (ativo) Color.White else CorTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
    )
}
