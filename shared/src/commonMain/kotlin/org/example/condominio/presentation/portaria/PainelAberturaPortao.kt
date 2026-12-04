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
 * Botão do pedido de abertura (acionamento demonstrativo).
 *
 * Só envia depois de um diálogo de confirmação e só fica ativo quando o servidor informa
 * `podeSolicitarAbertura` e o visitante selecionado, se houver, já foi liberado. Nenhum estado afirma
 * que o portão abriu: o equipamento não confirma.
 */
@Composable
fun BotaoDoPortao(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria, modifier: Modifier = Modifier) {
    val dispositivo = estado.selecionado
    var confirmando by remember(dispositivo?.id) { mutableStateOf(false) }
    val disponibilidade = estado.disponibilidade.valorOuNull
    val selecionada = estado.visitaSelecionada
    val abrir = acoes.solicitarAbertura
    val enviando = estado.comando is ComandoAbertura.Enviando
    val pode = abrir != null && dispositivo != null && disponibilidade?.podeSolicitar == true && !enviando &&
        selecionada?.podeAcionar != false
    BotaoPrimario(if (enviando) "Enviando…" else "Abrir portão", { confirmando = true }, pode, modifier)
    if (confirmando && abrir != null && dispositivo != null) ConfirmarDialogo(
        titulo = "Pedir a abertura do portão?",
        mensagem = buildString {
            append("O pedido será enviado para ${dispositivo.deviceId} (${dispositivo.nome}).")
            selecionada?.let { append(" Visita relacionada: ${it.nome}, unidade ${it.apartamento}.") }
            if (disponibilidade?.transporte == "SIMULADO") append(" O envio é simulado.")
            append(" É um acionamento demonstrativo. Confirme somente depois de verificar quem pede a entrada.")
            if (estado.comando is ComandoAbertura.SemResposta)
                append("\n\nO pedido anterior ficou sem resposta. Verifique o histórico e o local antes de repetir.")
        },
        aoCancelar = { confirmando = false },
        aoConfirmar = { confirmando = false; abrir(dispositivo.id) },
        textoConfirmar = "Enviar pedido"
    )
}

/** Disponibilidade informada pelo servidor e resultado do último pedido. */
@Composable
fun SituacaoDaAbertura(estado: EstadoCentralPortaria, acoes: AcoesCentralPortaria) {
    val dispositivo = estado.selecionado
    if (dispositivo == null) {
        Text("Sem equipamento associado: registre as entradas e saídas normalmente.", color = CorTextoSecundario, fontSize = 12.sp)
        return
    }
    ConteudoCarga(estado.disponibilidade, acoes.atualizar) { d ->
        if (!d.podeSolicitar) Faixa(FundoAlerta, CorTexto, "alert", "Abertura indisponível",
            d.motivo ?: "O servidor não permite o pedido neste momento.")
        Text(
            "Portão: acionamento demonstrativo no LED do protótipo. Transporte: ${nomeDoTransporte(d.transporte)}" +
                (if (d.transporte == "SIMULADO") " (nada é enviado a um equipamento)" else "") +
                ". Enviar o pedido não confirma abertura física.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 16.sp
        )
    }
    SituacaoDoComando(estado.comando.paraDispositivo(dispositivo.id), acoes.dispensarComando)
}

@Composable
private fun SituacaoDoComando(comando: ComandoAbertura, aoDispensar: () -> Unit) {
    when (comando) {
        ComandoAbertura.Ocioso -> Unit
        is ComandoAbertura.Enviando -> Faixa(FundoNeutro, CorTexto, "clock", "Enviando pedido ao servidor…",
            "Aguarde a resposta.", progresso = true)
        is ComandoAbertura.Enviado -> Faixa(FundoNeutro, CorTexto, "gate",
            if (comando.simulado) "Pedido registrado (simulado)" else "Comando enviado",
            comando.mensagem.trimEnd('.') + ".", aoDispensar = aoDispensar)
        is ComandoAbertura.Falhou -> Faixa(FundoErro, CorVermelho, "alert", comando.titulo, comando.detalhe,
            aoDispensar = aoDispensar)
        is ComandoAbertura.SemResposta -> Faixa(FundoAlerta, CorTexto, "alert", "Sem resposta do servidor",
            comando.detalhe + " Não sabemos se o comando saiu: confira o histórico antes de repetir.",
            aoDispensar = aoDispensar)
    }
}

@Composable
private fun Faixa(
    fundo: Color, tinta: Color, icone: String, titulo: String, texto: String,
    progresso: Boolean = false, aoDispensar: (() -> Unit)? = null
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
        aoDispensar?.let { BotaoSecundario("Dispensar", it, Modifier.widthIn(max = 240.dp)) }
    }
}
