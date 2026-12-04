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

@Immutable
data class DisponibilidadeAbertura(
    val podeSolicitar: Boolean,
    val motivo: String?,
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
    val status: String,
    val situacao: String,
    val entrada: LocalDateTime?,
    val saida: LocalDateTime?
)

val VisitanteEsperado.emAberto: Boolean get() = status in STATUS_DE_VISITA_EM_ABERTO

val VisitanteEsperado.podeAcionar: Boolean get() = status == "LIBERADA_PELA_PORTARIA" || status == "ENTRADA_REGISTRADA"

sealed interface ComandoAbertura {
    val dispositivoId: Long?

    data object Ocioso : ComandoAbertura { override val dispositivoId: Long? = null }

    data class Enviando(override val dispositivoId: Long) : ComandoAbertura

    data class Enviado(override val dispositivoId: Long, val mensagem: String, val simulado: Boolean) : ComandoAbertura

    data class Falhou(override val dispositivoId: Long, val titulo: String, val detalhe: String) : ComandoAbertura

    data class SemResposta(override val dispositivoId: Long, val detalhe: String) : ComandoAbertura
}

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
    val disponibilidade: Carga<DisponibilidadeAbertura> = Carga.Carregando,
    val movimentacoes: Carga<Historico> = Carga.Carregando,
    val aberturas: Carga<Historico> = Carga.Carregando,
    val visitantes: Carga<List<VisitanteEsperado>> = Carga.Carregando,
    val comando: ComandoAbertura = ComandoAbertura.Ocioso,
    val visitaEmConferencia: Long? = null,
    val falhaDeAtualizacao: String? = null,
    val atualizadoEm: String? = null,
    val salvandoNome: Boolean = false,
    val erroNome: String? = null,
    val registrandoVisita: Boolean = false,
    val avisoDeVisita: String? = null
) {
    val selecionado: DispositivoPortaria? get() = dispositivos.valorOuNull?.firstOrNull { it.id == selecionadoId }
    val visitaSelecionada: VisitanteEsperado? get() = visitantes.valorOuNull?.firstOrNull { it.id == visitaEmConferencia }
    val visitaDaAbertura: Long? get() = visitaSelecionada?.takeIf { it.podeAcionar }?.id
}

class AcoesCentralPortaria(
    val selecionar: (dispositivoId: Long) -> Unit,
    val atualizar: () -> Unit,
    val renomear: ((dispositivoId: Long, novoNome: String) -> Unit)? = null,
    val solicitarAbertura: ((dispositivoId: Long) -> Unit)? = null,
    val conferir: (visitaId: Long?) -> Unit = {},
    val dispensarComando: () -> Unit = {},
    val carregarMais: (GrupoEvento) -> Unit = {},
    val registrarEntrada: (visitaId: Long) -> Unit = {},
    val registrarSaida: (visitaId: Long) -> Unit = {},
    val operaVisitas: Boolean = true,
    val autorizar: (visitaId: Long) -> Unit = {},
    val recusar: (visitaId: Long, motivo: String) -> Unit = { _, _ -> },
    val dispensarAvisoDeVisita: () -> Unit = {},
    val gerenciarEquipamentos: (() -> Unit)? = null,
    val abrirDispositivos: (() -> Unit)? = null
)
