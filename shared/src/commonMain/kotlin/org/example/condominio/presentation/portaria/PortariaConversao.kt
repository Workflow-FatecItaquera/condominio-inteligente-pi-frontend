package org.example.condominio.presentation.portaria

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.domain.model.*
import org.example.condominio.util.dataHoraFormatada
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

/** Instante ISO-8601 da API no fuso deste aparelho. */
@OptIn(ExperimentalTime::class)
internal fun String?.noFusoLocal(): LocalDateTime? = this
    ?.let { runCatching { Instant.parse(it) }.getOrNull() }
    ?.toLocalDateTime(TimeZone.currentSystemDefault())

/** "dd/MM/aaaa HH:mm:ss" */
internal fun LocalDateTime?.comSegundos(): String =
    if (this == null) "—" else dataHoraFormatada().take(10) + " " + paraTextoIso().substring(11, 19)

internal fun LocalDateTime?.hora(): String = if (this == null) "—" else dataHoraFormatada().takeLast(5)

fun EventoDispositivo.paraMovimentacao() = MovimentacaoDetectada(
    // O texto do equipamento não tem fuso: é exibido como ele enviou, sem conversão.
    noDispositivo = if (horarioDisponivel) timestamp?.paraDataHoraOuNull() else null,
    recebidaEm = receivedAt.noFusoLocal(),
    sensor = sensor,
    cameraAcionada = cameraTriggered
)

fun Dispositivo.paraPortaria(): DispositivoPortaria = DispositivoPortaria(
    id = id,
    deviceId = deviceId,
    nome = nome.ifBlank { deviceId },
    localizacao = localizacao,
    areaComumId = areaComumId,
    situacao = SituacaoDispositivo.entries.firstOrNull { it.name == statusAtivacao } ?: SituacaoDispositivo.DESCONHECIDA,
    produto = produto?.nome,
    ultimoContato = ultimoContatoEm.noFusoLocal(),
    ultimaMovimentacao = ultimoMovimento?.paraMovimentacao(),
    detalhes = listOfNotNull(
        DetalheDispositivo("Identificador (deviceId)", deviceId),
        produto?.let { DetalheDispositivo("Produto", it.nome) },
        numeroSerie?.let { DetalheDispositivo("Número de série", it) },
        ativadoEm.noFusoLocal()?.let { DetalheDispositivo("Ativado em", it.dataHoraFormatada()) },
        DetalheDispositivo("Último contato conhecido", ultimoContatoEm.noFusoLocal()?.comSegundos() ?: "Nenhum recebido"),
        DetalheDispositivo("Conectividade", "Desconhecida: o equipamento não envia sinal periódico"),
        macAddress?.let { DetalheDispositivo("Endereço MAC", it) },
        ipAddress?.let { DetalheDispositivo("Endereço IP", it) }
    )
)

fun SituacaoDoDispositivo.paraDisponibilidade() =
    DisponibilidadeAbertura(podeSolicitarAbertura, motivoIndisponibilidade, modoTransporte)

fun nomeDoTransporte(modo: String) = when (modo) {
    "SIMULADO" -> "Simulado"
    "MQTT" -> "MQTT"
    "DESATIVADO" -> "Desativado"
    else -> modo.ifBlank { "—" }
}

fun EventoDispositivo.paraHistorico(): EventoPortaria {
    val m = paraMovimentacao()
    return EventoPortaria(
        id = "m$id",
        tipo = TipoEventoPortaria.MOVIMENTACAO,
        em = m.recebidaEm,
        titulo = if (eventType == "MOTION_DETECTED") "Movimentação detectada" else eventType,
        detalhes = listOf(
            "Horário no equipamento: " + (m.noDispositivo?.comSegundos() ?: "não informado"),
            "Recebido pelo servidor: " + m.recebidaEm.comSegundos(),
            "Sensor $sensor · " + if (cameraTriggered) "LED da câmera acionado (sem fotografia)" else "câmera não acionada"
        )
    )
}

fun ComandoDispositivo.paraHistorico(): EventoPortaria {
    val tipo = when (status) {
        "ENVIADO" -> TipoEventoPortaria.ABERTURA_ENVIADA
        "FALHOU", "EXPIRADO" -> TipoEventoPortaria.ABERTURA_FALHOU
        else -> TipoEventoPortaria.ABERTURA_PENDENTE
    }
    val titulo = when (status) {
        "ENVIADO" -> if (simulado) "Abertura solicitada (simulada)" else "Comando de abertura enviado"
        "FALHOU" -> "Comando de abertura não enviado"
        "EXPIRADO" -> "Pedido de abertura expirado"
        else -> "Pedido de abertura em andamento"
    }
    return EventoPortaria(
        id = "c$id", tipo = tipo, em = solicitadoEm.noFusoLocal(), titulo = titulo,
        detalhes = listOfNotNull(
            "Solicitado por $solicitadoPor" + (visitaId?.let { " · visita nº $it" } ?: ""),
            mensagem.ifBlank { motivoFalha.orEmpty() }.ifBlank { null }
        )
    )
}

fun VisitaEsperada.paraPortaria() = VisitanteEsperado(
    id = id, nome = nome, foto = foto, apartamento = unidade, autorizadoPor = autorizadoPor,
    inicio = inicioPrevisto.noFusoLocal(), fim = fimPrevisto.noFusoLocal(), status = status,
    situacao = statusDaVisita(status), entrada = entradaEm.noFusoLocal(), saida = saidaEm.noFusoLocal()
)

/** Resposta aceita pelo servidor. Só o status ENVIADO significa que o comando saiu. */
fun ComandoDispositivo.paraEstado(dispositivoId: Long): ComandoAbertura =
    if (status == "ENVIADO") ComandoAbertura.Enviado(dispositivoId, mensagem, simulado)
    else ComandoAbertura.Falhou(dispositivoId, "Comando não enviado", mensagem.ifBlank { motivoFalha.orEmpty() })

fun estadoDaFalha(dispositivoId: Long, falha: Throwable): ComandoAbertura {
    val status = (falha as? ApiException)?.status
        ?: return ComandoAbertura.SemResposta(dispositivoId, falha.mensagemAmigavel())
    val titulo = when (status) {
        401, 403 -> "Sem permissão para abrir"
        404 -> "Equipamento não encontrado"
        409 -> "Equipamento indisponível"
        502 -> "Falha de comunicação com o equipamento"
        503 -> "Envio de comandos indisponível"
        else -> "Comando não enviado"
    }
    return ComandoAbertura.Falhou(dispositivoId, titulo, falha.mensagemAmigavel())
}
