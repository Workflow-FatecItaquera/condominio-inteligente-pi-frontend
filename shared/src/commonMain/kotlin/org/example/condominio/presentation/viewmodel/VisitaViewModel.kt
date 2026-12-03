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
import org.example.condominio.domain.model.Visita
import org.example.condominio.domain.model.VisitaEsperada
import org.example.condominio.util.paraInstanteUtcOuNull

/**
 * Visitas: o morador autoriza e cancela; a portaria consulta os esperados e registra entrada,
 * saída ou recusa. Visitas não são editadas nem excluídas: o histórico é preservado.
 */
class VisitaViewModel(private val repositorio: RepositorioRemotoVisita) : CrudViewModel<Visita>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = error("O histórico de visitas não é excluído.")

    // ----- Estado dos campos da autorização -----
    var visitanteId by mutableStateOf("")
    var apartamentoId by mutableStateOf("")
    var inicio by mutableStateOf("")
    var fim by mutableStateOf("")

    // ----- Estado da portaria -----
    var codigo by mutableStateOf("")
    var dataEsperadas by mutableStateOf("")
    var esperadas by mutableStateOf<List<VisitaEsperada>>(emptyList())
        private set
    var carregandoEsperadas by mutableStateOf(false)
        private set
    var erroEsperadas by mutableStateOf<String?>(null)
        private set

    // ----- Estado do formulário e das ações -----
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

    /** POST: autoriza a visita. Sem datas, vale a partir de agora por 24 horas. */
    fun gravar(aoConcluir: () -> Unit) {
        val visitante = visitanteId.toLongOrNull()
        val apartamento = apartamentoId.toLongOrNull()
        val de = inicio.paraInstanteUtcOuNull()
        val ate = fim.paraInstanteUtcOuNull()
        val erro = when {
            visitante == null -> "Escolha o visitante."
            apartamento == null -> "Escolha a unidade."
            inicio.isNotBlank() && de == null -> "Informe o início no formato AAAA-MM-DD HH:mm."
            fim.isNotBlank() && ate == null -> "Informe a validade no formato AAAA-MM-DD HH:mm."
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

    fun validarCodigo() {
        val informado = codigo.trim()
        if (informado.isEmpty()) {
            mensagem = "Informe o código apresentado pelo visitante."
            return
        }
        executar {
            val visita = repositorio.validarCodigo(informado)
            codigo = ""
            mensagem = "Entrada registrada: ${visita.nome}, unidade ${visita.unidade}."
            recarregar()
            carregarEsperadas()
        }
    }

    fun registrarEntrada(id: Long, informado: String) = executar { repositorio.registrarEntrada(id, informado.trim()); recarregar() }

    fun registrarSaida(id: Long) = executar { repositorio.registrarSaida(id); recarregar() }

    fun cancelar(id: Long, motivo: String) = executar { repositorio.cancelar(id, motivo.trim().ifBlank { null }); recarregar() }

    fun recusar(id: Long, motivo: String) {
        if (motivo.isBlank()) {
            mensagem = "Informe o motivo da recusa."
            return
        }
        executar { repositorio.recusar(id, motivo.trim()); recarregar() }
    }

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
