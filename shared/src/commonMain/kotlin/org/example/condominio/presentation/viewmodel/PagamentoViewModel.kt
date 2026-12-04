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
import org.example.condominio.util.quantiaDoCampo
import org.example.condominio.navigation.agora

class PagamentoViewModel(private val repositorio: RepositorioRemotoPagamento) : CrudViewModel<Pagamento>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var cobrancaId by mutableStateOf("")
    var valor by mutableStateOf("")
    var dataPagamento by mutableStateOf("")
    var formaPagamento by mutableStateOf("")
    var confirmadoPorId by mutableStateOf("")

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

    fun novo() {
        limparCampos()
        idEmEdicao = null
    }

    fun editar(item: Pagamento) {
        limparCampos()
        idEmEdicao = item.id
        cobrancaId = item.cobrancaId.toString()
        valor = quantiaDoCampo(item.valor)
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
        if ((valor.paraDecimalOuNull() ?: 0.0) <= 0.0) return "Informe um valor pago maior que zero."
        if (dataPagamento.paraDataOuNull() == null) return "Informe a data de pagamento como DD/MM/AAAA."
        if (dataPagamento.paraDataOuNull()!! > agora().date) return "A data de pagamento não pode estar no futuro."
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
