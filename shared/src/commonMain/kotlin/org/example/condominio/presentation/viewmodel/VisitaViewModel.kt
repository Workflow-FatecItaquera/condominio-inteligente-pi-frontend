package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.domain.model.NovaVisita
import org.example.condominio.domain.model.STATUS_DE_VISITA_EM_ABERTO
import org.example.condominio.domain.model.Visita
import org.example.condominio.domain.model.VisitaEsperada
import org.example.condominio.util.paraDataOuNull
import org.example.condominio.util.paraInstanteUtcOuNull
import kotlin.time.Clock

/**
 * Visitas: o morador autoriza e cancela; a portaria consulta os esperados e registra entrada,
 * saída ou recusa. Visitas não são editadas nem excluídas: o histórico é preservado.
 */
class VisitaViewModel(private val repositorio: RepositorioRemotoVisita) : CrudViewModel<Visita>() {

    /** Visitas em andamento primeiro, da mais próxima para a mais distante; depois o histórico, da mais recente. */
    override suspend fun buscar(): List<Visita> {
        val (vigentes, encerradas) = repositorio.listar().partition { it.status in STATUS_DE_VISITA_EM_ABERTO }
        return vigentes.sortedBy { it.inicioPrevisto } + encerradas.sortedByDescending { it.inicioPrevisto }
    }

    override suspend fun remover(id: Long) = error("O histórico de visitas não é excluído.")

    var visitanteId by mutableStateOf("")
    var apartamentoId by mutableStateOf("")
    var inicio by mutableStateOf("")
    var fim by mutableStateOf("")

    var dataEsperadas by mutableStateOf("")
    var esperadas by mutableStateOf<List<VisitaEsperada>>(emptyList())
        private set
    var carregandoEsperadas by mutableStateOf(false)
        private set
    var erroEsperadas by mutableStateOf<String?>(null)
        private set

    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    fun dispensarMensagem() {
        mensagem = null
    }

    fun novo() = limparCampos()

    fun limparCampos() {
        visitanteId = ""
        apartamentoId = ""
        inicio = ""
        fim = ""
    }

    suspend fun carregarEsperadas() {
        if (dataEsperadas.isNotBlank() && dataEsperadas.paraDataOuNull() == null) {
            erroEsperadas = "Informe o dia como DD/MM/AAAA, ou deixe vazio para ver o de hoje."
            return
        }
        carregandoEsperadas = true
        erroEsperadas = null
        try {
            esperadas = repositorio.esperadas(dataEsperadas)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            esperadas = emptyList()
            erroEsperadas = e.mensagemAmigavel()
        } finally {
            carregandoEsperadas = false
        }
    }

    fun consultarEsperadas() {
        viewModelScope.launch { carregarEsperadas() }
    }

    /** Sem datas, a autorização vale por 24 horas a partir de agora. */
    @OptIn(kotlin.time.ExperimentalTime::class)
    fun gravar(aoConcluir: () -> Unit) {
        val visitante = visitanteId.toLongOrNull()
        val apartamento = apartamentoId.toLongOrNull()
        val de = inicio.paraInstanteUtcOuNull()
        val ate = fim.paraInstanteUtcOuNull()
        val deInstante = de?.paraInstanteOuNull()
        val ateInstante = ate?.paraInstanteOuNull()
        val erro = when {
            visitante == null -> "Escolha o visitante."
            apartamento == null -> "Escolha a unidade."
            inicio.isNotBlank() && de == null -> "Informe o início como DD/MM/AAAA HH:mm."
            fim.isNotBlank() && ate == null -> "Informe a validade como DD/MM/AAAA HH:mm."
            ateInstante != null && ateInstante <= Clock.System.now() -> "A validade precisa estar no futuro."
            deInstante != null && ateInstante != null && ateInstante <= deInstante -> "A validade precisa ser depois do início."
            else -> null
        }
        if (erro != null) {
            mensagem = erro
            return
        }
        executar(aoConcluir) {
            repositorio.autorizar(NovaVisita(visitante!!, apartamento!!, de, ate))
            limparCampos()
        }
    }

    fun liberar(id: Long) = executar { repositorio.liberar(id); recarregar() }

    fun registrarEntrada(id: Long) = executar { repositorio.registrarEntrada(id); recarregar() }

    fun registrarSaida(id: Long) = executar { repositorio.registrarSaida(id); recarregar() }

    fun cancelar(id: Long, motivo: String) = executar { repositorio.cancelar(id, motivo.trim().ifBlank { null }); recarregar() }

    fun recusar(id: Long, motivo: String) {
        if (motivo.isBlank()) {
            mensagem = "Informe o motivo da recusa."
            return
        }
        executar { repositorio.recusar(id, motivo.trim()); recarregar() }
    }

    @OptIn(kotlin.time.ExperimentalTime::class)
    private fun String.paraInstanteOuNull() = runCatching { kotlin.time.Instant.parse(this) }.getOrNull()

    private fun executar(aoConcluir: () -> Unit = {}, acao: suspend () -> Unit) {
        if (carregando) return
        carregando = true
        viewModelScope.launch {
            try {
                acao()
                aoConcluir()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem = e.mensagemAmigavel()
            } finally {
                carregando = false
            }
        }
    }
}
