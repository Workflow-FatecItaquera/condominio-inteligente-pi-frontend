package org.example.condominio.presentation.portaria

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.LocalDateTime
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*
import org.example.condominio.util.dataHoraFormatada

private enum class Operacao(val titulo: String) { ENTRADA("Registrar entrada"), SAIDA("Registrar saída"), RECUSA("Recusar entrada") }

internal fun LocalDateTime?.diaEHora(): String = if (this == null) "—" else dataHoraFormatada().let { it.take(5) + " " + it.takeLast(5) }

@Composable
fun VisitantesEsperadosPortaria(
    estado: EstadoCentralPortaria,
    acoes: AcoesCentralPortaria,
    modifier: Modifier = Modifier,
    /** Em telas com abas, leva também até a comparação. */
    aoComparar: (visitaId: Long) -> Unit = acoes.conferir
) {
    var pendente by remember { mutableStateOf<Pair<VisitanteEsperado, Operacao>?>(null) }
    Painel(modifier.fillMaxWidth()) {
        Secao("Visitantes esperados hoje")
        Text(
            "Compare a foto, escolha a visita e decida: Autorizar ou Recusar. Depois de autorizar, peça a abertura do LED " +
                "(se houver equipamento) e registre a entrada.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 16.sp
        )
        ConteudoCarga(estado.visitantes, acoes.atualizar) { lista ->
            if (lista.isEmpty()) EstadoVazio("Nenhum visitante esperado para hoje.")
            else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${lista.size} ${if (lista.size == 1) "visita prevista" else "visitas previstas"}", color = CorTextoSecundario, fontSize = 13.sp)
                lista.sortedWith(compareBy<VisitanteEsperado> { it.status == "FINALIZADA" }.thenBy { it.inicio }).forEach { v ->
                    CartaoVisitante(
                        v, !estado.registrandoVisita, v.id == estado.visitaEmConferencia, v.id in estado.autorizadasPeloPorteiro,
                        { aoComparar(v.id) }, { acoes.autorizar(v.id) }
                    ) { pendente = v to it }
                }
            }
        }
    }
    pendente?.let { (visitante, operacao) ->
        var texto by remember(visitante.id, operacao) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendente = null },
            title = { Text(operacao.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${visitante.nome} · unidade ${visitante.apartamento}")
                    when (operacao) {
                        Operacao.ENTRADA -> Text("Confirma que ${visitante.nome} entrou no condomínio? Isso não depende do pedido de abertura do LED.")
                        Operacao.RECUSA -> CampoTexto("Motivo", texto, { texto = it }, "Obrigatório")
                        Operacao.SAIDA -> Text("Confirma que o visitante saiu do condomínio?")
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = operacao != Operacao.RECUSA || texto.isNotBlank(), onClick = {
                    when (operacao) {
                        Operacao.ENTRADA -> acoes.registrarEntrada(visitante.id)
                        Operacao.RECUSA -> acoes.recusar(visitante.id, texto)
                        Operacao.SAIDA -> acoes.registrarSaida(visitante.id)
                    }
                    pendente = null
                }, modifier = Modifier.mao(operacao != Operacao.RECUSA || texto.isNotBlank())) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { pendente = null }, modifier = Modifier.mao()) { Text("Voltar") } }
        )
    }
    estado.avisoDeVisita?.let { MensagemDialogo("Portaria", it, acoes.dispensarAvisoDeVisita) }
}

@Composable
private fun CartaoVisitante(
    v: VisitanteEsperado, habilitado: Boolean, emComparacao: Boolean, autorizada: Boolean,
    aoComparar: () -> Unit, aoAutorizar: () -> Unit, aoEscolher: (Operacao) -> Unit
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma).background(CorCampo)
            .border(if (emComparacao) 2.dp else 1.dp, if (emComparacao) CorTerracota else CorBorda, forma).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FotoDoVisitante(v.foto, v.nome, Modifier.size(56.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(v.nome, fontWeight = FontWeight.SemiBold, color = CorTexto, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("Unidade ${v.apartamento}", color = CorTextoSecundario, fontSize = 13.sp)
                Text("De ${v.inicio.diaEHora()} até ${v.fim.diaEHora()}", color = CorTextoSecundario, fontSize = 13.sp)
                Text("Autorizado por ${v.autorizadoPor}", color = CorTextoSecundario, fontSize = 13.sp)
                v.entrada?.let { entrada ->
                    Text("Entrada ${entrada.diaEHora()}" + (v.saida?.let { " · saída ${it.diaEHora()}" } ?: ""), color = CorTexto, fontSize = 13.sp)
                }
                Situacao(v.situacao)
            }
        }
        if (v.status != "FINALIZADA")
            BotaoSecundario(if (emComparacao) "Em comparação" else "Comparar com a câmera", aoComparar, Modifier.fillMaxWidth())
        if (v.status == "AUTORIZADA") {
            if (autorizada) {
                Text(
                    "Autorizada por você. Próximos passos: pedir a abertura do LED (painel do equipamento) e registrar a entrada.",
                    color = CorTexto, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold
                )
                BotaoPrimario("Registrar entrada", { aoEscolher(Operacao.ENTRADA) }, habilitado)
            } else BotaoPrimario("Autorizar", aoAutorizar, habilitado)
            BotaoSecundario("Recusar", { if (habilitado) aoEscolher(Operacao.RECUSA) }, Modifier.fillMaxWidth())
        }
        if (v.status == "ENTRADA_REGISTRADA") BotaoPrimario("Registrar saída", { aoEscolher(Operacao.SAIDA) }, habilitado)
    }
}
