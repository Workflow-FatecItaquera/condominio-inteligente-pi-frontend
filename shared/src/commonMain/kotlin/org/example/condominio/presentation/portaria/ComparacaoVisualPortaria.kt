package org.example.condominio.presentation.portaria

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/**
 * Comparação visual MANUAL: a imagem demonstrativa da câmera ao lado da fotografia cadastrada do
 * visitante selecionado na lista. Não há reconhecimento facial, pontuação nem aprovação automática:
 * a decisão é do porteiro e a abertura continua sendo um pedido separado e confirmado.
 */
@Composable
fun ComparacaoVisualPortaria(estado: EstadoCentralPortaria, modifier: Modifier = Modifier) {
    val visitante = estado.visitaSelecionada
    Painel(modifier.fillMaxWidth()) {
        Secao("Câmera e fotografia")
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val camera: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Legenda("Câmera (demonstração)")
                    ImagemDemonstrativa(Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                }
            }
            val lado = maxWidth >= 420.dp
            val cadastrada: @Composable (Modifier) -> Unit = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Legenda("Fotografia cadastrada")
                    val quadro = Modifier.fillMaxWidth().aspectRatio(4f / 3f)
                    if (visitante != null) FotoDoVisitante(visitante.foto, visitante.nome, quadro)
                    else Box(
                        (if (lado) quadro else Modifier.fillMaxWidth().heightIn(min = 90.dp)).clip(FormaCartao).background(CorAreiaSuave).padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Selecione um visitante esperado.", color = CorTexto, fontSize = 13.sp) }
                }
            }
            if (lado) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                camera(Modifier.weight(1f)); cadastrada(Modifier.weight(1f))
            } else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                camera(Modifier.fillMaxWidth()); cadastrada(Modifier.fillMaxWidth())
            }
        }
        UltimaMovimentacaoEmDestaque(estado.selecionado)
        Text(
            "A imagem da câmera é demonstrativa, uma ilustração local e não uma captura; no protótipo, o LED amarelo representa a foto. " +
                "A comparação é sua: o sistema não reconhece rostos nem aprova entradas.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 16.sp
        )
    }
}

@Composable
private fun UltimaMovimentacaoEmDestaque(dispositivo: DispositivoPortaria?) {
    val movimento = dispositivo?.ultimaMovimentacao
    val forma = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma).background(FundoSelecao).border(2.dp, if (movimento == null) CorBorda else CorTerracota, forma)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Legenda("Última movimentação")
        if (movimento == null) Text(
            if (dispositivo == null) "Nenhum equipamento selecionado." else "Nenhuma movimentação recebida.",
            color = CorTexto, fontSize = 14.sp
        ) else {
            Text(movimento.recebidaEm.comSegundos(), color = CorTerracota, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
            Text("${movimento.tipo} · sensor ${movimento.sensor} · câmera " + if (movimento.cameraAcionada) "acionada" else "não acionada",
                color = CorTexto, fontSize = 13.sp)
            Text("Horário informado pelo equipamento: " + (movimento.noDispositivo?.comSegundos() ?: "não informado"),
                color = CorTextoSecundario, fontSize = 12.sp)
        }
    }
}
