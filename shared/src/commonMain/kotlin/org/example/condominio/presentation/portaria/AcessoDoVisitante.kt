package org.example.condominio.presentation.portaria

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

private enum class Operacao(val titulo: String) { ENTRADA("Registrar entrada"), SAIDA("Registrar saída"), RECUSA("Recusar entrada") }

/** O que o porteiro pode fazer agora, conforme a situação da visita. */
private fun proximoPasso(v: VisitanteEsperado?) = when (v?.status) {
    null -> "Selecione um visitante na lista para liberar as ações."
    "AUTORIZADA" -> "Aguarda a sua decisão: autorize ou recuse."
    "LIBERADA_PELA_PORTARIA" -> "Entrada autorizada. Acione o portão, se precisar, e registre a entrada. Ainda é possível recusar."
    "ENTRADA_REGISTRADA" -> "Visitante no condomínio. Registre a saída quando acontecer."
    else -> "Esta visita já foi encerrada."
}

/**
 * Decisão e registro de acesso da visita selecionada. Autorizar, acionar o portão, registrar a entrada
 * e registrar a saída são operações separadas; o servidor confere cada uma.
 */
@Composable
fun AcessoDoVisitante(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, emLinha: Boolean, modifier: Modifier = Modifier) {
    val visita = estado.visitaSelecionada
    var pendente by remember(visita?.id) { mutableStateOf<Operacao?>(null) }
    Painel(modifier.fillMaxWidth()) {
        Secao("Decisão e acesso")
        visita?.let { Text("${it.nome} · unidade ${it.apartamento} · ${it.situacao}", color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        if (!acoes.operaVisitas) {
            Text("Consulta. Quem autoriza, recusa e registra entradas é o porteiro.", color = CorTextoSecundario, fontSize = 13.sp)
        } else {
            // O aviso de envio fica no texto: o mesmo estado cobre autorizar, recusar, entrada e saída.
            Text(if (estado.registrandoVisita) "Registrando…" else proximoPasso(visita),
                color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
            val livre = !estado.registrandoVisita
            val status = visita?.status
            val autorizar: @Composable (Modifier) -> Unit = { m ->
                BotaoPrimario("Autorizar entrada", { visita?.let { acoes.autorizar(it.id) } }, livre && status == "AUTORIZADA", m)
            }
            val recusar: @Composable (Modifier) -> Unit = { m ->
                BotaoSecundario("Recusar entrada", { pendente = Operacao.RECUSA }, m,
                    livre && (status == "AUTORIZADA" || status == "LIBERADA_PELA_PORTARIA"))
            }
            val portao: @Composable (Modifier) -> Unit = { m -> BotaoDoPortao(estado, acoes, m) }
            val entrada: @Composable (Modifier) -> Unit = { m ->
                BotaoPrimario("Registrar entrada", { pendente = Operacao.ENTRADA }, livre && status == "LIBERADA_PELA_PORTARIA", m)
            }
            val saida: @Composable (Modifier) -> Unit = { m ->
                BotaoPrimario("Registrar saída", { pendente = Operacao.SAIDA }, livre && status == "ENTRADA_REGISTRADA", m)
            }
            if (emLinha) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(autorizar, recusar, portao, entrada, saida).forEach { it(Modifier.weight(1f)) }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { autorizar(Modifier.weight(1f)); recusar(Modifier.weight(1f)) }
                portao(Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { entrada(Modifier.weight(1f)); saida(Modifier.weight(1f)) }
            }
            SituacaoDaAbertura(estado, acoes)
        }
    }
    val operacao = pendente
    if (operacao != null && visita != null) {
        var motivo by remember(visita.id, operacao) { mutableStateOf("") }
        val valido = operacao != Operacao.RECUSA || motivo.isNotBlank()
        AlertDialog(
            onDismissRequest = { pendente = null },
            title = { Text(operacao.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${visita.nome} · unidade ${visita.apartamento}")
                    when (operacao) {
                        Operacao.ENTRADA -> Text("Confirma que ${visita.nome} entrou no condomínio? O registro não depende do acionamento do portão.")
                        Operacao.RECUSA -> CampoTexto("Motivo", motivo, { motivo = it.take(255) }, "Obrigatório")
                        Operacao.SAIDA -> Text("Confirma que ${visita.nome} saiu do condomínio?")
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = valido, onClick = {
                    when (operacao) {
                        Operacao.ENTRADA -> acoes.registrarEntrada(visita.id)
                        Operacao.RECUSA -> acoes.recusar(visita.id, motivo)
                        Operacao.SAIDA -> acoes.registrarSaida(visita.id)
                    }
                    pendente = null
                }, modifier = Modifier.mao(valido)) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { pendente = null }, modifier = Modifier.mao()) { Text("Voltar") } }
        )
    }
    estado.avisoDeVisita?.let { MensagemDialogo("Portaria", it, acoes.dispensarAvisoDeVisita) }
}
