package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoEncomenda
import org.example.condominio.domain.model.Encomenda
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

class EncomendaViewModel(private val repositorio: RepositorioRemotoEncomenda) : CrudViewModel<Encomenda>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var apartamentoId by mutableStateOf("")
    var codigo by mutableStateOf("")
    var descricao by mutableStateOf("")
    var recebidaEm by mutableStateOf("")
    var retiradaEm by mutableStateOf("")
    var status by mutableStateOf("")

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

    fun editar(item: Encomenda) {
        limparCampos()
        idEmEdicao = item.id
        apartamentoId = item.apartamentoId.toString()
        codigo = item.codigo.orEmpty()
        descricao = item.descricao.orEmpty()
        recebidaEm = item.recebidaEm?.paraTextoIso().orEmpty()
        retiradaEm = item.retiradaEm?.paraTextoIso().orEmpty()
        status = item.status.orEmpty()
    }

    fun limparCampos() {
        apartamentoId = ""
        codigo = ""
        descricao = ""
        recebidaEm = ""
        retiradaEm = ""
        status = ""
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
        if (apartamentoId.trim().toLongOrNull() == null) return "Informe um número válido em Apartamento."
        if (codigo.isBlank()) return "Informe Código."
        if (descricao.isBlank()) return "Informe Descrição."
        if (recebidaEm.paraDataHoraOuNull() == null) return "Informe o recebimento como DD/MM/AAAA HH:mm."
        if (retiradaEm.isNotBlank() && retiradaEm.paraDataHoraOuNull() == null) return "Informe a retirada como DD/MM/AAAA HH:mm."
        if (retiradaEm.paraDataHoraOuNull()?.let { it < recebidaEm.paraDataHoraOuNull()!! } == true) return "A retirada não pode ser anterior ao recebimento."
        if (status.isBlank()) return "Selecione Status."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Encomenda = Encomenda(
        id = idEmEdicao,
        apartamentoId = apartamentoId.trim().toLong(),
        codigo = codigo.trim(),
        descricao = descricao.trim(),
        recebidaEm = recebidaEm.paraDataHoraOuNull(),
        retiradaEm = retiradaEm.paraDataHoraOuNull(),
        status = status.trim()
    )
}
