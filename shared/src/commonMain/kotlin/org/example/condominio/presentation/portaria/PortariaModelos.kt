package org.example.condominio.presentation.portaria

import androidx.compose.runtime.Immutable
import kotlinx.datetime.LocalDateTime

/*
 * Modelos de ESTADO da central de portaria (base: entrega auxiliar 04, adaptada ao CONTRATO_IOT v3).
 * Não conhecem HTTP, repositório, sessão ou navegação: a conversão está em PortariaConversao.kt.
 */

/** Estado de carregamento de uma seção independente da tela. */
sealed interface Carga<out T> {
    data object Carregando : Carga<Nothing>
    data class Falha(val mensagem: String) : Carga<Nothing>
    data class Dados<T>(val valor: T) : Carga<T>
}

/** Valor carregado, ou nulo enquanto carrega/falha. */
val <T> Carga<T>.valorOuNull: T? get() = if (this is Carga.Dados<T>) valor else null

// ---------- Equipamentos ----------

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
    /** Hora que o equipamento informou (relógio dele); nula quando ele não tinha horário. */
    val noDispositivo: LocalDateTime?,
    /** Quando o servidor recebeu o evento, no fuso deste aparelho. */
    val recebidaEm: LocalDateTime?,
    val sensor: String,
    /** O LED da câmera foi acionado. Não significa que exista uma fotografia. */
    val cameraAcionada: Boolean
)

@Immutable
data class DispositivoPortaria(
    val id: Long,
    val deviceId: String,
    val nome: String,
    /** Nulo quando o síndico não informou. */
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

// ---------- Visitantes ----------

@Immutable
data class VisitanteEsperado(
    val id: Long,
    val nome: String,
    /** Referência recebida da API; exibida por `FotoDoVisitante`. */
    val foto: String?,
    val apartamento: String,
    val autorizadoPor: String,
    val inicio: LocalDateTime?,
    val fim: LocalDateTime?,
    /** Valor da API: AUTORIZADA, ENTRADA_REGISTRADA ou FINALIZADA. */
    val status: String,
    val situacao: String,
    val entrada: LocalDateTime?,
    val saida: LocalDateTime?
)

// ---------- Comando de abertura ----------

/**
 * Estado do pedido de abertura. Não há estado de "portão aberto": o equipamento não confirma a execução.
 */
sealed interface ComandoAbertura {
    val dispositivoId: Long?

    data object Ocioso : ComandoAbertura { override val dispositivoId: Long? = null }

    data class Enviando(override val dispositivoId: Long) : ComandoAbertura

    /** O servidor entregou o comando ao transporte (ou o registrou como simulado). */
    data class Enviado(override val dispositivoId: Long, val mensagem: String, val simulado: Boolean) : ComandoAbertura

    /** O servidor recusou ou não conseguiu enviar. */
    data class Falhou(override val dispositivoId: Long, val titulo: String, val detalhe: String) : ComandoAbertura

    /** Não houve resposta utilizável: não se sabe se o comando saiu. */
    data class SemResposta(override val dispositivoId: Long, val detalhe: String) : ComandoAbertura
}

/** Descarta o comando que pertence a outro equipamento, evitando exibir situação no lugar errado. */
fun ComandoAbertura.paraDispositivo(id: Long): ComandoAbertura =
    if (dispositivoId == id) this else ComandoAbertura.Ocioso

// ---------- Histórico ----------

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

/** Parte carregada de uma lista que pode ter mais itens no servidor. */
@Immutable
data class Historico(val itens: List<EventoPortaria>, val total: Long)

// ---------- Estado agregado e ações ----------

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
    /** Visita escolhida para acompanhar o próximo pedido de abertura (opcional). */
    val visitaDaAbertura: Long? = null,
    /** Visita cuja fotografia está em comparação visual com a câmera demonstrativa. Só existe na tela. */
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
}

/** Ações da central. Ação nula = o perfil não a tem e o controle correspondente não aparece. */
class AcoesCentralPortaria(
    val selecionar: (dispositivoId: Long) -> Unit,
    val atualizar: () -> Unit,
    val renomear: ((dispositivoId: Long, novoNome: String) -> Unit)? = null,
    /** Chamada somente depois que o operador confirma o diálogo. */
    val solicitarAbertura: ((dispositivoId: Long) -> Unit)? = null,
    val escolherVisitaDaAbertura: (visitaId: Long?) -> Unit = {},
    /** Escolhe o visitante da comparação visual; não envia nada ao servidor. */
    val conferir: (visitaId: Long?) -> Unit = {},
    val dispensarComando: () -> Unit = {},
    val carregarMais: (GrupoEvento) -> Unit = {},
    val validarCodigo: (codigo: String) -> Unit = {},
    val registrarEntrada: (visitaId: Long, codigo: String) -> Unit = { _, _ -> },
    val registrarSaida: (visitaId: Long) -> Unit = {},
    val recusar: (visitaId: Long, motivo: String) -> Unit = { _, _ -> },
    val dispensarAvisoDeVisita: () -> Unit = {},
    /** Abre a gestão de equipamentos (síndico). */
    val gerenciarEquipamentos: (() -> Unit)? = null
)
