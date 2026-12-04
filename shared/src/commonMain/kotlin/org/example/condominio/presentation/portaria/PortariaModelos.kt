package org.example.condominio.presentation.portaria

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDateTime
import org.example.condominio.domain.model.STATUS_DE_VISITA_EM_ABERTO

sealed interface Carga<out T> {
    data object Carregando : Carga<Nothing>
    data class Falha(val mensagem: String) : Carga<Nothing>
    data class Dados<T>(val valor: T) : Carga<T>
}

val <T> Carga<T>.valorOuNull: T? get() = if (this is Carga.Dados<T>) valor else null

/** Situação de ativação. Não existe "online": o equipamento não envia sinal periódico. */
enum class SituacaoDispositivo(val rotulo: String) {
    ATIVADO("Ativado"),
    DESATIVADO("Desativado"),
    DISPONIVEL("Disponível"),
    PENDENTE("Pendente"),
    DESCONHECIDA("Sem informação")
}

@Immutable
data class DetalheDispositivo(val rotulo: String, val valor: String)

@Immutable
data class MovimentacaoDetectada(
    val noDispositivo: LocalDateTime?,
    val recebidaEm: LocalDateTime?,
    val sensor: String,
    /** O LED da câmera foi acionado. Não significa que exista uma fotografia. */
    val cameraAcionada: Boolean,
    val tipo: String = "Movimentação detectada"
)

@Immutable
data class DispositivoPortaria(
    val id: Long,
    val deviceId: String,
    val nome: String,
    val localizacao: String?,
    val areaComumId: Long?,
    val situacao: SituacaoDispositivo,
    val produto: String?,
    val ultimoContato: LocalDateTime?,
    val ultimaMovimentacao: MovimentacaoDetectada?,
    val detalhes: List<DetalheDispositivo>
) {
    val localizacaoExibida: String get() = localizacao?.takeIf { it.isNotBlank() } ?: "Localização não informada"
}

/** Resposta de `/status`: quem decide se a abertura pode ser pedida é o servidor. */
@Immutable
data class DisponibilidadeAbertura(
    val podeSolicitar: Boolean,
    val motivo: String?,
    /** "SIMULADO", "MQTT" ou "DESATIVADO". */
    val transporte: String
)

@Immutable
data class VisitanteEsperado(
    val id: Long,
    val nome: String,
    val foto: String?,
    val apartamento: String,
    val autorizadoPor: String,
    val inicio: LocalDateTime?,
    val fim: LocalDateTime?,
    /** Valor da API: AUTORIZADA, LIBERADA_PELA_PORTARIA, ENTRADA_REGISTRADA ou FINALIZADA. */
    val status: String,
    val situacao: String,
    val entrada: LocalDateTime?,
    val saida: LocalDateTime?
)

val VisitanteEsperado.emAberto: Boolean get() = status in STATUS_DE_VISITA_EM_ABERTO

/** Só uma visita liberada pela portaria, ou já com entrada registrada, acompanha o acionamento. */
val VisitanteEsperado.podeAcionar: Boolean get() = status == "LIBERADA_PELA_PORTARIA" || status == "ENTRADA_REGISTRADA"

/**
 * Estado do pedido de abertura. Não há estado de "portão aberto": o equipamento não confirma a execução.
 */
sealed interface ComandoAbertura {
    val dispositivoId: Long?

    data object Ocioso : ComandoAbertura { override val dispositivoId: Long? = null }

    data class Enviando(override val dispositivoId: Long) : ComandoAbertura

    data class Enviado(override val dispositivoId: Long, val mensagem: String, val simulado: Boolean) : ComandoAbertura

    data class Falhou(override val dispositivoId: Long, val titulo: String, val detalhe: String) : ComandoAbertura

    /** Não houve resposta utilizável: não se sabe se o comando saiu. */
    data class SemResposta(override val dispositivoId: Long, val detalhe: String) : ComandoAbertura
}

/** Descarta o comando que pertence a outro equipamento, evitando exibir situação no lugar errado. */
fun ComandoAbertura.paraDispositivo(id: Long): ComandoAbertura =
    if (dispositivoId == id) this else ComandoAbertura.Ocioso

enum class GrupoEvento(val rotulo: String) { MOVIMENTACAO("Movimentações"), ABERTURAS("Pedidos de abertura") }

enum class TipoEventoPortaria(val grupo: GrupoEvento) {
    MOVIMENTACAO(GrupoEvento.MOVIMENTACAO),
    ABERTURA_ENVIADA(GrupoEvento.ABERTURAS),
    ABERTURA_FALHOU(GrupoEvento.ABERTURAS),
    ABERTURA_PENDENTE(GrupoEvento.ABERTURAS)
}

@Immutable
data class EventoPortaria(
    val id: String,
    val tipo: TipoEventoPortaria,
    /** Movimentação: recebimento pelo servidor. Comando: momento do pedido. */
    val em: LocalDateTime?,
    val titulo: String,
    val detalhes: List<String> = emptyList()
)

@Immutable
data class Historico(val itens: List<EventoPortaria>, val total: Long)

@Immutable
data class EstadoCentralPortaria(
    val dispositivos: Carga<List<DispositivoPortaria>> = Carga.Carregando,
    val selecionadoId: Long? = null,
    /** Os três campos seguintes pertencem ao equipamento selecionado. */
    val disponibilidade: Carga<DisponibilidadeAbertura> = Carga.Carregando,
    val movimentacoes: Carga<Historico> = Carga.Carregando,
    val aberturas: Carga<Historico> = Carga.Carregando,
    val visitantes: Carga<List<VisitanteEsperado>> = Carga.Carregando,
    val comando: ComandoAbertura = ComandoAbertura.Ocioso,
    /** Visita selecionada pelo porteiro: é comparada com a câmera demonstrativa e recebe as ações. */
    val visitaEmConferencia: Long? = null,
    /** Falha da última atualização automática; os dados exibidos são os anteriores. */
    val falhaDeAtualizacao: String? = null,
    val atualizadoEm: String? = null,
    val salvandoNome: Boolean = false,
    val erroNome: String? = null,
    val registrandoVisita: Boolean = false,
    val avisoDeVisita: String? = null
) {
    val selecionado: DispositivoPortaria? get() = dispositivos.valorOuNull?.firstOrNull { it.id == selecionadoId }
    val visitaSelecionada: VisitanteEsperado? get() = visitantes.valorOuNull?.firstOrNull { it.id == visitaEmConferencia }
    /** Visita que acompanha o pedido de acionamento: a selecionada, se já estiver liberada. */
    val visitaDaAbertura: Long? get() = visitaSelecionada?.takeIf { it.podeAcionar }?.id
}

/** Ações da central. Ação nula = o perfil não a tem e o controle correspondente não aparece. */
class AcoesCentralPortaria(
    val selecionar: (dispositivoId: Long) -> Unit,
    val atualizar: () -> Unit,
    val renomear: ((dispositivoId: Long, novoNome: String) -> Unit)? = null,
    /** Chamada somente depois que o operador confirma o diálogo. */
    val solicitarAbertura: ((dispositivoId: Long) -> Unit)? = null,
    /** Escolhe o visitante; não envia nada ao servidor. */
    val conferir: (visitaId: Long?) -> Unit = {},
    val dispensarComando: () -> Unit = {},
    val carregarMais: (GrupoEvento) -> Unit = {},
    val registrarEntrada: (visitaId: Long) -> Unit = {},
    val registrarSaida: (visitaId: Long) -> Unit = {},
    /** Falso para quem apenas consulta: os botões de decisão, entrada e saída não aparecem. */
    val operaVisitas: Boolean = true,
    /** Decisão do porteiro de autorizar a visita; fica registrada no servidor. */
    val autorizar: (visitaId: Long) -> Unit = {},
    val recusar: (visitaId: Long, motivo: String) -> Unit = { _, _ -> },
    val dispensarAvisoDeVisita: () -> Unit = {},
    val gerenciarEquipamentos: (() -> Unit)? = null,
    val abrirDispositivos: (() -> Unit)? = null
)
