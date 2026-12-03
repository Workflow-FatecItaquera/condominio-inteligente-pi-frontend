package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoPagamento
import org.example.condominio.domain.model.Pagamento
import org.example.condominio.util.paraDataOuNull
import org.example.condominio.util.paraDecimalOuNull

/**
 * ViewModel do CRUD de pagamento: guarda os campos do formulário e grava as alterações na API.
 */
class PagamentoViewModel(private val repositorio: RepositorioRemotoPagamento) : CrudViewModel<Pagamento>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var cobrancaId by mutableStateOf("")
    var valor by mutableStateOf("")
    var dataPagamento by mutableStateOf("")
    var formaPagamento by mutableStateOf("")
    var confirmadoPorId by mutableStateOf("")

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
    fun editar(item: Pagamento) {
        limparCampos()
        idEmEdicao = item.id
        cobrancaId = item.cobrancaId.toString()
        valor = item.valor.toString()
        dataPagamento = item.dataPagamento?.toString().orEmpty()
        formaPagamento = item.formaPagamento.orEmpty()
        confirmadoPorId = item.confirmadoPorId.toString()
    }

    fun limparCampos() {
        cobrancaId = ""
        valor = ""
        dataPagamento = ""
        formaPagamento = ""
        confirmadoPorId = ""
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
        if (cobrancaId.trim().toLongOrNull() == null) return "Informe um número válido em Cobrança."
        if (valor.paraDecimalOuNull() == null) return "Informe um valor numérico válido em Valor pago."
        if (dataPagamento.paraDataOuNull() == null) return "Informe Data de pagamento no formato AAAA-MM-DD."
        if (formaPagamento.isBlank()) return "Selecione Forma de pagamento."
        if (confirmadoPorId.trim().toLongOrNull() == null) return "Informe um número válido em Confirmado por."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Pagamento = Pagamento(
        id = idEmEdicao,
        cobrancaId = cobrancaId.trim().toLong(),
        valor = valor.paraDecimalOuNull()!!,
        dataPagamento = dataPagamento.paraDataOuNull(),
        formaPagamento = formaPagamento.trim(),
        confirmadoPorId = confirmadoPorId.trim().toLong()
    )
}
