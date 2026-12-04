package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.domain.model.ConfiguracaoDoDispositivo
import org.example.condominio.presentation.portaria.*

/**
 * Central de portaria de UM condomínio: os repositórios recebidos devem estar presos a ele, e a tela
 * mantém uma instância por sessão e condomínio. A atualização periódica é a função [acompanhar], que
 * a tela executa enquanto está visível; cancelá-la interrompe as consultas.
 */
class PortariaViewModel(
    private val dispositivos: RepositorioRemotoDispositivo,
    private val visitas: RepositorioRemotoVisita,
    private val intervaloMs: Long = INTERVALO_MS
) : ViewModel() {

    var estado by mutableStateOf(EstadoCentralPortaria())
        private set

    private var paginas = mutableMapOf<GrupoEvento, Int>()

    private fun tamanho(grupo: GrupoEvento) = ((paginas[grupo] ?: 1) * PAGINA).coerceAtMost(MAXIMO)

    /** Consulta o servidor repetidamente até ser cancelada. Os visitantes mudam menos e são lidos a cada poucos ciclos. */
    suspend fun acompanhar() {
        var ciclo = 0
        while (true) {
            atualizarTudo(incluirVisitantes = ciclo % CICLOS_POR_VISITANTES == 0)
            ciclo++
            delay(intervaloMs)
        }
    }

    suspend fun atualizarTudo(incluirVisitantes: Boolean = true) {
        var falha = atualizarEquipamentos()
        falha = atualizarSelecionado() ?: falha
        if (incluirVisitantes) falha = atualizarVisitantes() ?: falha
        estado = estado.copy(falhaDeAtualizacao = falha, atualizadoEm = if (falha == null) agora() else estado.atualizadoEm)
    }

    fun atualizar() {
        viewModelScope.launch { atualizarTudo() }
    }

    fun selecionar(id: Long) {
        if (id == estado.selecionadoId) return
        trocarSelecao(id)
        viewModelScope.launch { atualizarSelecionado() }
    }

    private fun trocarSelecao(id: Long?) {
        paginas = mutableMapOf()
        estado = estado.copy(
            selecionadoId = id, disponibilidade = Carga.Carregando, movimentacoes = Carga.Carregando,
            aberturas = Carga.Carregando, visitaDaAbertura = null, erroNome = null
        )
    }

    private suspend fun atualizarEquipamentos(): String? = consultar({ dispositivos.listar() }, { lista ->
        val convertidos = lista.map { it.paraPortaria() }
        estado = estado.copy(dispositivos = Carga.Dados(convertidos))
        if (convertidos.none { it.id == estado.selecionadoId }) {
            val inicial = convertidos.firstOrNull { it.situacao == SituacaoDispositivo.ATIVADO } ?: convertidos.firstOrNull()
            if (inicial?.id != estado.selecionadoId) trocarSelecao(inicial?.id)
        }
    }, { mensagem -> if (estado.dispositivos !is Carga.Dados) estado = estado.copy(dispositivos = Carga.Falha(mensagem)) })

    /** Respostas que chegam depois de uma troca de seleção são descartadas. */
    private suspend fun atualizarSelecionado(): String? {
        val id = estado.selecionadoId ?: return null
        fun atual() = estado.selecionadoId == id
        var falha = consultar({ dispositivos.situacao(id) }, {
            if (atual()) estado = estado.copy(disponibilidade = Carga.Dados(it.paraDisponibilidade()))
        }, {
            // Sem a situação atual não se oferece a abertura.
            if (atual()) estado = estado.copy(disponibilidade = Carga.Falha(it))
        })
        falha = consultar({ dispositivos.eventos(id, tamanho(GrupoEvento.MOVIMENTACAO)) }, { pagina ->
            if (atual()) estado = estado.copy(movimentacoes = Carga.Dados(Historico(pagina.content.map { it.paraHistorico() }, pagina.total)))
        }, { if (atual() && estado.movimentacoes !is Carga.Dados) estado = estado.copy(movimentacoes = Carga.Falha(it)) }) ?: falha
        falha = consultar({ dispositivos.comandos(id, tamanho(GrupoEvento.ABERTURAS)) }, { pagina ->
            if (atual()) estado = estado.copy(aberturas = Carga.Dados(Historico(pagina.content.map { it.paraHistorico() }, pagina.total)))
        }, { if (atual() && estado.aberturas !is Carga.Dados) estado = estado.copy(aberturas = Carga.Falha(it)) }) ?: falha
        return falha
    }

    private suspend fun atualizarVisitantes(): String? = consultar({ visitas.esperadas("") }, { lista ->
        val convertidos = lista.map { it.paraPortaria() }
        estado = estado.copy(
            visitantes = Carga.Dados(convertidos),
            // O servidor recusa o pedido ligado a uma visita recusada, cancelada ou encerrada.
            visitaDaAbertura = estado.visitaDaAbertura?.takeIf { escolhida ->
                convertidos.any { it.id == escolhida && it.status in setOf("AUTORIZADA", "ENTRADA_REGISTRADA") }
            },
            autorizadasPeloPorteiro = estado.autorizadasPeloPorteiro.filter { id -> convertidos.any { it.id == id && it.status == "AUTORIZADA" } }.toSet(),
            visitaEmConferencia = estado.visitaEmConferencia?.takeIf { escolhida ->
                convertidos.any { it.id == escolhida && it.status != "FINALIZADA" }
            }
        )
    }, { mensagem -> if (estado.visitantes !is Carga.Dados) estado = estado.copy(visitantes = Carga.Falha(mensagem)) })

    private suspend fun <T> consultar(pedido: suspend () -> T, sucesso: (T) -> Unit, erro: (String) -> Unit): String? = try {
        sucesso(pedido())
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        e.mensagemAmigavel().also(erro)
    }

    fun carregarMais(grupo: GrupoEvento) {
        if (tamanho(grupo) >= MAXIMO) return
        paginas[grupo] = (paginas[grupo] ?: 1) + 1
        viewModelScope.launch { atualizarSelecionado() }
    }

    /** Escolhe a visita da comparação. Ela só acompanha o pedido de abertura se o porteiro já a autorizou. */
    fun conferir(visitaId: Long?) {
        estado = estado.copy(visitaEmConferencia = visitaId, visitaDaAbertura = visitaId?.takeIf { it in estado.autorizadasPeloPorteiro })
    }

    /** Decisão do porteiro; só prepara os próximos passos e não envia nada ao servidor. */
    fun autorizar(visitaId: Long) {
        estado = estado.copy(
            autorizadasPeloPorteiro = estado.autorizadasPeloPorteiro + visitaId,
            visitaEmConferencia = visitaId, visitaDaAbertura = visitaId
        )
    }

    fun escolherVisitaDaAbertura(id: Long?) {
        estado = estado.copy(visitaDaAbertura = id)
    }

    fun dispensarComando() {
        if (estado.comando !is ComandoAbertura.Enviando) estado = estado.copy(comando = ComandoAbertura.Ocioso)
    }

    /** Só deve ser chamada após a confirmação do operador. Um pedido por vez. */
    fun solicitarAbertura(dispositivoId: Long) {
        if (estado.comando is ComandoAbertura.Enviando) return
        val visita = estado.visitaDaAbertura
        estado = estado.copy(comando = ComandoAbertura.Enviando(dispositivoId))
        viewModelScope.launch {
            val resultado = try {
                dispositivos.solicitarAbertura(dispositivoId, visita).paraEstado(dispositivoId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estadoDaFalha(dispositivoId, e)
            }
            estado = estado.copy(comando = resultado, visitaDaAbertura = null)
            atualizarSelecionado()
        }
    }

    /** Altera somente o nome: localização e área são reenviadas como estão; o deviceId não é editável. */
    fun renomear(dispositivoId: Long, novoNome: String) {
        val atual = estado.dispositivos.valorOuNull?.firstOrNull { it.id == dispositivoId } ?: return
        if (estado.salvandoNome) return
        estado = estado.copy(salvandoNome = true, erroNome = null)
        viewModelScope.launch {
            try {
                dispositivos.configurar(dispositivoId, ConfiguracaoDoDispositivo(novoNome, atual.localizacao, atual.areaComumId))
                atualizarEquipamentos()
                estado = estado.copy(salvandoNome = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                estado = estado.copy(salvandoNome = false, erroNome = e.mensagemAmigavel())
            }
        }
    }

    fun registrarEntrada(visitaId: Long) = registrar { v -> "Entrada registrada: ${v.registrarEntrada(visitaId).nome}." }

    fun registrarSaida(visitaId: Long) = registrar { v -> "Saída registrada: ${v.registrarSaida(visitaId).nome}." }

    fun recusar(visitaId: Long, motivo: String) {
        estado = estado.copy(
            autorizadasPeloPorteiro = estado.autorizadasPeloPorteiro - visitaId,
            visitaDaAbertura = estado.visitaDaAbertura?.takeIf { it != visitaId }
        )
        registrar { v -> "Entrada recusada: ${v.recusar(visitaId, motivo.trim()).nome}." }
    }

    fun dispensarAvisoDeVisita() {
        estado = estado.copy(avisoDeVisita = null)
    }

    private fun registrar(acao: suspend (RepositorioRemotoVisita) -> String) {
        if (estado.registrandoVisita) return
        estado = estado.copy(registrandoVisita = true)
        viewModelScope.launch {
            val aviso = try {
                acao(visitas)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.mensagemAmigavel()
            }
            atualizarVisitantes()
            estado = estado.copy(registrandoVisita = false, avisoDeVisita = aviso)
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun agora(): String =
        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).comSegundos().takeLast(8)

    companion object {
        const val INTERVALO_MS = 5_000L
        private const val CICLOS_POR_VISITANTES = 4
        private const val PAGINA = 20
        private const val MAXIMO = 100
    }
}
