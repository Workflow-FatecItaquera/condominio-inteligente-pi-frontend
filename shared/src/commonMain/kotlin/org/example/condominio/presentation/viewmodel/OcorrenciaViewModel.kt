package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoOcorrencia
import org.example.condominio.domain.model.Ocorrencia

class OcorrenciaViewModel(private val repositorio: RepositorioRemotoOcorrencia) : CrudViewModel<Ocorrencia>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var condominioId by mutableStateOf("")
    var categoria by mutableStateOf("")
    var descricao by mutableStateOf("")
    var status by mutableStateOf("")
    /** Em branco: restrita na criação; na edição, a atual é mantida. */
    var visibilidade by mutableStateOf("")

    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var idEmEdicao by mutableStateOf<Long?>(null)
        private set

    val editando: Boolean
        get() = idEmEdicao != null

    private var emEdicao by mutableStateOf<Ocorrencia?>(null)

    /** Só a administração muda o status; os demais reenviam o que está gravado. */
    val alteraStatus: Boolean
        get() = emEdicao?.podeGerenciar == true

    fun dispensarMensagem() {
        mensagem = null
    }

    fun novo() {
        limparCampos()
        idEmEdicao = null
        emEdicao = null
    }

    fun editar(item: Ocorrencia) {
        limparCampos()
        idEmEdicao = item.id
        emEdicao = item
        condominioId = item.condominioId.toString()
        categoria = item.categoria.orEmpty()
        descricao = item.descricao.orEmpty()
        status = item.status.orEmpty()
        visibilidade = item.visibilidade.orEmpty()
    }

    fun limparCampos() {
        condominioId = ""
        categoria = ""
        descricao = ""
        status = ""
        visibilidade = ""
    }

    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        val edicao = idEmEdicao != null
        if (!alteraStatus) status = emEdicao?.status ?: "Aberta"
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
                emEdicao = null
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
        if (categoria.isBlank()) return "Selecione Categoria."
        if (descricao.isBlank()) return "Informe Descrição."
        if (descricao.trim().length < 10) return "Descrição deve ter ao menos 10 caracteres."
        if (status.isBlank()) return "Selecione Status."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Ocorrencia = Ocorrencia(
        id = idEmEdicao,
        condominioId = condominioId.trim().toLong(),
        categoria = categoria.trim(),
        descricao = descricao.trim(),
        status = status.trim(),
        visibilidade = visibilidade.ifBlank { null }
    )
}
