package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

/* Respostas dos endpoints de IoT (documentacao/CONTRATO_IOT.md, §4). Instantes em ISO-8601 UTC. */

@Serializable
data class ProdutoIot(
    val id: Long = 0,
    val codigo: String = "",
    val nome: String = "",
    val descricao: String = "",
    val disponivelParaVenda: Boolean = false
)

@Serializable
data class Dispositivo(
    val id: Long,
    /** Identificador físico usado nos tópicos MQTT; nunca é editado. */
    val deviceId: String = "",
    val nome: String = "",
    val localizacao: String? = null,
    val areaComumId: Long? = null,
    val condominioId: Long? = null,
    val produto: ProdutoIot? = null,
    val numeroSerie: String? = null,
    val statusAtivacao: String = "",
    val ativadoEm: String? = null,
    val macAddress: String? = null,
    val ipAddress: String? = null,
    val ultimoContatoEm: String? = null,
    val conectividade: String = "DESCONHECIDA",
    val ultimoMovimento: EventoDispositivo? = null
)

@Serializable
data class EventoDispositivo(
    val id: Long,
    val dispositivoId: Long? = null,
    val deviceId: String = "",
    val nomeDispositivo: String = "",
    val eventType: String = "",
    val sensor: String = "",
    val macAddress: String = "",
    val ipAddress: String = "",
    /** Hora local do equipamento, sem fuso; nula se ele não tinha relógio. */
    val timestamp: String? = null,
    val ocorridoEm: String? = null,
    val horarioDisponivel: Boolean = false,
    /** Quando o servidor recebeu. Não é a hora da movimentação. */
    val receivedAt: String = "",
    /** O LED da câmera foi acionado; não existe fotografia. */
    val cameraTriggered: Boolean = false,
    val imagemReal: Boolean = false
)

@Serializable
data class SituacaoDoDispositivo(
    val dispositivo: Dispositivo,
    val modoTransporte: String = "",
    val podeSolicitarAbertura: Boolean = false,
    val motivoIndisponibilidade: String? = null
)

@Serializable
data class ComandoDispositivo(
    val id: Long,
    val dispositivoId: Long = 0,
    val deviceId: String = "",
    val tipo: String = "",
    val status: String = "",
    val solicitadoPor: String = "",
    val visitaId: Long? = null,
    val solicitadoEm: String = "",
    val enviadoEm: String? = null,
    val motivoFalha: String? = null,
    val transporte: String = "",
    val simulado: Boolean = false,
    val confirmacaoFisica: Boolean = false,
    val mensagem: String = ""
)

@Serializable
data class PedidoDeComando(val visitaId: Long? = null)

/** Campos que o síndico pode alterar. Os três são regravados: envie também o que não mudou. */
@Serializable
data class ConfiguracaoDoDispositivo(val nome: String, val localizacao: String? = null, val areaComumId: Long? = null)

/** Ativação pelo síndico. O código é conferido no servidor e nunca é devolvido. */
@Serializable
data class AtivacaoDeDispositivo(
    val identificadorExterno: String,
    val codigoAtivacao: String,
    val nome: String? = null,
    val localizacao: String? = null
)

/** Registro de um equipamento pela plataforma. */
@Serializable
data class RegistroDeDispositivo(
    val identificadorExterno: String,
    val numeroSerie: String,
    val codigoAtivacao: String,
    val nome: String? = null
)

@Serializable
data class LiberacaoDeDispositivo(val codigoAtivacao: String)

@Serializable
data class RecebimentoMqtt(
    val habilitado: Boolean = false,
    val conectado: Boolean = false,
    val broker: String = "",
    val topico: String = "",
    val inscrito: Boolean = false,
    val mensagensRecebidas: Long = 0,
    val mensagensRecusadas: Long = 0,
    val ultimaRecusa: String? = null,
    val ultimaRecusaEm: String? = null
)

@Serializable
data class EnvioDeComandos(val transporte: String = "", val disponivel: Boolean = false, val bloqueio: String? = null)

@Serializable
data class DiagnosticoIot(val recebimento: RecebimentoMqtt = RecebimentoMqtt(), val envio: EnvioDeComandos = EnvioDeComandos())

@Serializable
data class Paginado<T>(val content: List<T> = emptyList(), val total: Long = 0)
