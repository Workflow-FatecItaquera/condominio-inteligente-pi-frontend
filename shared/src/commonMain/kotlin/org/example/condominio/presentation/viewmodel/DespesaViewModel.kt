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
import org.example.condominio.util.quantiaDoCampo
import org.example.condominio.navigation.agora

class DespesaViewModel(private val repositorio: RepositorioRemotoDespesa) : CrudViewModel<Despesa>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var condominioId by mutableStateOf("")
    var descricao by mutableStateOf("")
    var categoria by mutableStateOf("")
    var valor by mutableStateOf("")
    var vencimento by mutableStateOf("")
    var dataPagamento by mutableStateOf("")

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

    fun editar(item: Despesa) {
        limparCampos()
        idEmEdicao = item.id
        condominioId = item.condominioId.toString()
        descricao = item.descricao.orEmpty()
        categoria = item.categoria.orEmpty()
        valor = quantiaDoCampo(item.valor)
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
        if ((valor.paraDecimalOuNull() ?: 0.0) <= 0.0) return "Informe um valor maior que zero."
        if (vencimento.paraDataOuNull() == null) return "Informe o vencimento como DD/MM/AAAA."
        if (dataPagamento.isNotBlank() && dataPagamento.paraDataOuNull() == null) return "Informe a data do pagamento como DD/MM/AAAA."
        if (dataPagamento.paraDataOuNull()?.let { it > agora().date } == true) return "A data do pagamento não pode estar no futuro."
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
