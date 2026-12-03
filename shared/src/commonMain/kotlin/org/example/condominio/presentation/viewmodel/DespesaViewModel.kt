package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoDespesa
import org.example.condominio.domain.model.Despesa
import org.example.condominio.util.paraDataOuNull
import org.example.condominio.util.paraDecimalOuNull

/**
 * ViewModel do CRUD de despesa: guarda os campos do formulário e grava as alterações na API.
 */
class DespesaViewModel(private val repositorio: RepositorioRemotoDespesa) : CrudViewModel<Despesa>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var condominioId by mutableStateOf("")
    var descricao by mutableStateOf("")
    var categoria by mutableStateOf("")
    var valor by mutableStateOf("")
    var vencimento by mutableStateOf("")
    var dataPagamento by mutableStateOf("")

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
    fun editar(item: Despesa) {
        limparCampos()
        idEmEdicao = item.id
        condominioId = item.condominioId.toString()
        descricao = item.descricao.orEmpty()
        categoria = item.categoria.orEmpty()
        valor = item.valor.toString()
        vencimento = item.vencimento?.toString().orEmpty()
        dataPagamento = item.dataPagamento?.toString().orEmpty()
    }

    fun limparCampos() {
        condominioId = ""
        descricao = ""
        categoria = ""
        valor = ""
        vencimento = ""
        dataPagamento = ""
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
        if (condominioId.trim().toLongOrNull() == null) return "Informe um número válido em Condomínio."
        if (descricao.isBlank()) return "Informe Descrição."
        if (categoria.isBlank()) return "Informe Categoria."
        if (valor.paraDecimalOuNull() == null) return "Informe um valor numérico válido em Valor."
        if (vencimento.paraDataOuNull() == null) return "Informe Vencimento no formato AAAA-MM-DD."
        if (dataPagamento.isNotBlank() && dataPagamento.paraDataOuNull() == null) return "Informe Data do pagamento no formato AAAA-MM-DD."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Despesa = Despesa(
        id = idEmEdicao,
        condominioId = condominioId.trim().toLong(),
        descricao = descricao.trim(),
        categoria = categoria.trim(),
        valor = valor.paraDecimalOuNull()!!,
        vencimento = vencimento.paraDataOuNull(),
        dataPagamento = dataPagamento.paraDataOuNull()
    )
}
