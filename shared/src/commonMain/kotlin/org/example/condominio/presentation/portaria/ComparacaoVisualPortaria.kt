package org.example.condominio.presentation.portaria

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/**
 * Comparação visual MANUAL: a imagem demonstrativa da câmera ao lado da fotografia cadastrada do
 * visitante escolhido. Não há reconhecimento facial, pontuação, aprovação automática nem registro do
 * parecer: a decisão é do porteiro, e a abertura continua sendo um pedido separado e confirmado.
 */
@Composable
fun ComparacaoVisualPortaria(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, modifier: Modifier = Modifier) {
    val candidatas = estado.visitantes.valorOuNull.orEmpty().filter { it.status != "FINALIZADA" }
    val visitante = candidatas.firstOrNull { it.id == estado.visitaEmConferencia }
    Painel(modifier.fillMaxWidth()) {
        Secao("Comparação visual manual")
        if (candidatas.isNotEmpty()) CampoSelecao(
            "Visitante em conferência", visitante?.id?.toString().orEmpty(),
            listOf("" to "Nenhum") + candidatas.map { it.id.toString() to "${it.nome} · unidade ${it.apartamento}" },
            { acoes.conferir(it.toLongOrNull()) }, "Escolha um visitante esperado"
        ) else Text(
            if (estado.visitantes is Carga.Dados) "Não há visitantes a conferir hoje." else "Aguardando a lista de visitantes.",
            color = CorTextoSecundario, fontSize = 13.sp
        )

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
                    // Empilhado, um quadro vazio só empurraria a câmera para fora da tela.
                    else Box(if (lado) quadro else Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        EstadoVazio("Escolha um visitante.")
                    }
                }
            }
            if (lado) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                camera(Modifier.weight(1f)); cadastrada(Modifier.weight(1f))
            } else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                cadastrada(Modifier.fillMaxWidth()); camera(Modifier.fillMaxWidth())
            }
        }

        visitante?.let {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${it.nome} · unidade ${it.apartamento}", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Esperado de ${it.inicio.diaEHora()} até ${it.fim.diaEHora()}", color = CorTexto, fontSize = 13.sp)
                Text("${it.situacao} · autorizado por ${it.autorizadoPor}", color = CorTextoSecundario, fontSize = 13.sp)
            }
        }
        val movimento = estado.selecionado?.ultimaMovimentacao
        Text(
            if (movimento == null) "Nenhuma movimentação recebida do equipamento selecionado."
            else "Última movimentação recebida em ${movimento.recebidaEm.comSegundos()} · LED da câmera " +
                if (movimento.cameraAcionada) "acionado" else "não acionado",
            color = CorTexto, fontSize = 13.sp
        )
        Text(
            "A imagem da câmera é uma ilustração local, não uma captura; o LED amarelo representa a fotografia. " +
                "Compare você mesmo: o sistema não reconhece rostos nem aprova entradas.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 16.sp
        )
    }
}
