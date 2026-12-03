package org.example.condominio.presentation.portaria

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/**
 * Pedido de abertura do portão.
 *
 * O botão só envia depois de um diálogo de confirmação e só fica ativo quando o servidor informa
 * `podeSolicitarAbertura`. Nenhum estado afirma que o portão abriu: o equipamento não confirma.
 */
@Composable
fun PainelAberturaPortao(
    dispositivo: DispositivoPortaria,
    estado: EstadoCentralPortaria,
    acoes: AcoesCentralPortaria,
    modifier: Modifier = Modifier
) {
    val comando = estado.comando.paraDispositivo(dispositivo.id)
    var confirmando by remember(dispositivo.id) { mutableStateOf(false) }
    val disponibilidade = estado.disponibilidade.valorOuNull
    val pode = acoes.solicitarAbertura != null && disponibilidade?.podeSolicitar == true &&
        estado.comando !is ComandoAbertura.Enviando
    val candidatas = estado.visitantes.valorOuNull.orEmpty().filter { it.status != "FINALIZADA" }

    Painel(modifier.fillMaxWidth()) {
        Legenda("Portão")
        Secao("Abertura do portão")
        if (acoes.solicitarAbertura != null) {
            if (pode && candidatas.isNotEmpty()) CampoSelecao(
                "Visita relacionada (opcional)", estado.visitaDaAbertura?.toString().orEmpty(),
                listOf("" to "Sem visita relacionada") + candidatas.map { it.id.toString() to "${it.nome} · unidade ${it.apartamento}" },
                { acoes.escolherVisitaDaAbertura(it.toLongOrNull()) }, "Sem visita relacionada"
            )
            BotaoPrimario(if (comando is ComandoAbertura.Enviando) "Enviando…" else "Abrir portão", { confirmando = true }, habilitado = pode)
        }
        ConteudoCarga(estado.disponibilidade, acoes.atualizar) { d ->
            if (!d.podeSolicitar) Faixa(FundoAlerta, CorTexto, "alert", "Abertura indisponível",
                d.motivo ?: "O servidor não permite o pedido neste momento.")
            Text(
                "Transporte de comandos: ${nomeDoTransporte(d.transporte)}" +
                    if (d.transporte == "SIMULADO") " — nada é enviado a um equipamento." else "",
                color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            "No protótipo, o LED verde representa a trava. O equipamento não confirma se a abertura aconteceu.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 17.sp
        )
        SituacaoDoComando(comando, aoTentarNovamente = if (pode) ({ confirmando = true }) else null, aoDispensar = acoes.dispensarComando)
    }

    val abrir = acoes.solicitarAbertura
    if (confirmando && abrir != null) {
        val visita = candidatas.firstOrNull { it.id == estado.visitaDaAbertura }
        ConfirmarDialogo(
            titulo = "Pedir a abertura do portão?",
            mensagem = buildString {
                append("O pedido será enviado para “${dispositivo.nome}” (${dispositivo.localizacaoExibida}).")
                visita?.let { append(" Visita relacionada: ${it.nome}, unidade ${it.apartamento}.") }
                if (disponibilidade?.transporte == "SIMULADO") append(" O envio é simulado.")
                append(" Confirme somente depois de verificar quem está pedindo a entrada.")
                if (comando is ComandoAbertura.SemResposta)
                    append("\n\nO pedido anterior ficou sem resposta. Verifique o histórico e o local antes de repetir.")
            },
            aoCancelar = { confirmando = false },
            aoConfirmar = { confirmando = false; abrir(dispositivo.id) },
            textoConfirmar = "Enviar pedido"
        )
    }
}

@Composable
private fun SituacaoDoComando(comando: ComandoAbertura, aoTentarNovamente: (() -> Unit)?, aoDispensar: () -> Unit) {
    when (comando) {
        ComandoAbertura.Ocioso -> Unit
        is ComandoAbertura.Enviando -> Faixa(FundoNeutro, CorTexto, "clock", "Enviando pedido ao servidor…",
            "Aguarde a resposta.", progresso = true)
        is ComandoAbertura.Enviado -> Faixa(FundoNeutro, CorTexto, "gate",
            if (comando.simulado) "Pedido registrado (simulado)" else "Comando enviado",
            comando.mensagem + " Abertura física não confirmada.", aoDispensar = aoDispensar)
        is ComandoAbertura.Falhou -> Faixa(FundoErro, CorVermelho, "alert", comando.titulo, comando.detalhe,
            aoTentarNovamente = aoTentarNovamente, aoDispensar = aoDispensar)
        is ComandoAbertura.SemResposta -> Faixa(FundoAlerta, CorTexto, "alert", "Sem resposta do servidor",
            comando.detalhe + " Não sabemos se o comando saiu: confira o histórico antes de repetir.",
            aoTentarNovamente = aoTentarNovamente, aoDispensar = aoDispensar)
    }
}

@Composable
private fun Faixa(
    fundo: Color, tinta: Color, icone: String, titulo: String, texto: String,
    progresso: Boolean = false, aoTentarNovamente: (() -> Unit)? = null, aoDispensar: (() -> Unit)? = null
) {
    val forma = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma).background(fundo).border(1.dp, tinta.copy(alpha = .35f), forma).padding(14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icone(icone, tinta, Modifier.size(20.dp))
            Text(titulo, color = tinta, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Text(texto, color = CorTexto, fontSize = 13.sp, lineHeight = 19.sp)
        if (progresso) LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorTerracota, trackColor = CorAreia)
        if (aoTentarNovamente != null || aoDispensar != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                aoTentarNovamente?.let { BotaoPrimario("Tentar novamente", it, modificador = Modifier.weight(1f)) }
                aoDispensar?.let { BotaoSecundario("Dispensar", it, Modifier.weight(1f)) }
            }
        }
    }
}
