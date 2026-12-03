package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoApartamento
import org.example.condominio.domain.model.Apartamento

/**
 * ViewModel do CRUD de apartamento: guarda os campos do formulário e grava as alterações na API.
 */
class ApartamentoViewModel(private val repositorio: RepositorioRemotoApartamento) : CrudViewModel<Apartamento>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var condominioId by mutableStateOf("")
    var bloco by mutableStateOf("")
    var numero by mutableStateOf("")
    var andar by mutableStateOf("")
    var interfone by mutableStateOf("")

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
    fun editar(item: Apartamento) {
        limparCampos()
        idEmEdicao = item.id
        condominioId = item.condominioId.toString()
        bloco = item.bloco.orEmpty()
        numero = item.numero.toString()
        andar = item.andar.orEmpty()
        interfone = item.interfone.orEmpty()
    }

    fun limparCampos() {
        condominioId = ""
        bloco = ""
        numero = ""
        andar = ""
        interfone = ""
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
        if (bloco.isBlank()) return "Informe Bloco."
        if (numero.trim().toIntOrNull() == null) return "Informe um número inteiro válido em Número."
        if (andar.isBlank()) return "Informe Andar."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Apartamento = Apartamento(
        id = idEmEdicao,
        condominioId = condominioId.trim().toLong(),
        bloco = bloco.trim(),
        numero = numero.trim().toInt(),
        andar = andar.trim(),
        interfone = interfone.trim().ifBlank { null }
    )
}
