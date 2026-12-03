package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoCobranca
import org.example.condominio.domain.model.Cobranca
import org.example.condominio.util.paraDataOuNull
import org.example.condominio.util.paraDecimalOuNull

/**
 * ViewModel do CRUD de cobrança: guarda os campos do formulário e grava as alterações na API.
 */
class CobrancaViewModel(private val repositorio: RepositorioRemotoCobranca) : CrudViewModel<Cobranca>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var apartamentoId by mutableStateOf("")
    var competencia by mutableStateOf("")
    var valor by mutableStateOf("")
    var descricao by mutableStateOf("")
    var vencimento by mutableStateOf("")

    // ----- Estado do formulário -----
    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var idEmEdicao by mutableStateOf<Long?>(null)
        private set

    val editando: Boolean
        get() = idEmEdicao != null

    fun dispensarMensagem() {
        mensagem = null
    }

    /** Prepara o formulário para um novo cadastro. */
    fun novo() {
        limparCampos()
        idEmEdicao = null
    }

    /** Preenche o formulário com os dados do item escolhido na listagem. */
    fun editar(item: Cobranca) {
        limparCampos()
        idEmEdicao = item.id
        apartamentoId = item.apartamentoId.toString()
        competencia = item.competencia.orEmpty()
        valor = item.valor.toString()
        descricao = item.descricao.orEmpty()
        vencimento = item.vencimento?.toString().orEmpty()
    }

    fun limparCampos() {
        apartamentoId = ""
        competencia = ""
        valor = ""
        descricao = ""
        vencimento = ""
    }

    /** POST (novo) ou PUT (edição). */
    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        val edicao = idEmEdicao != null
        val erro = validar(edicao)
        if (erro != null) {
            mensagem = erro
            return
        }
        val entidade = montarEntidade(edicao)
        viewModelScope.launch {
            carregando = true
            try {
                val id = idEmEdicao
                if (id == null) repositorio.criar(entidade) else repositorio.atualizar(id, entidade)
                limparCampos()
                idEmEdicao = null
                carregando = false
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

    private fun validar(edicao: Boolean): String? {
        if (apartamentoId.trim().toLongOrNull() == null) return "Informe um número válido em Apartamento."
        if (competencia.isBlank()) return "Informe Competência."
        if (valor.paraDecimalOuNull() == null) return "Informe um valor numérico válido em Valor."
        if (descricao.isBlank()) return "Informe Descrição."
        if (vencimento.paraDataOuNull() == null) return "Informe Data de vencimento no formato AAAA-MM-DD."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Cobranca = Cobranca(
        id = idEmEdicao,
        apartamentoId = apartamentoId.trim().toLong(),
        competencia = competencia.trim(),
        valor = valor.paraDecimalOuNull()!!,
        descricao = descricao.trim(),
        vencimento = vencimento.paraDataOuNull()
    )
}
