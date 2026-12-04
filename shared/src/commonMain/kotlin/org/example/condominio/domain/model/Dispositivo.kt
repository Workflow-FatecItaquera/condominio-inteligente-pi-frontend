package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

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
    val timestamp: String? = null,
    val ocorridoEm: String? = null,
    val horarioDisponivel: Boolean = false,
    val receivedAt: String = "",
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

@Serializable
data class ConfiguracaoDoDispositivo(val nome: String, val localizacao: String? = null, val areaComumId: Long? = null)

@Serializable
data class AssociacaoDeDispositivo(val identificadorExterno: String, val nome: String? = null, val localizacao: String? = null)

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
