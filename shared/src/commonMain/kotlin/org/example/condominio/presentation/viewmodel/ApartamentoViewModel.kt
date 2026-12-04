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

class ApartamentoViewModel(private val repositorio: RepositorioRemotoApartamento) : CrudViewModel<Apartamento>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var condominioId by mutableStateOf("")
    var bloco by mutableStateOf("")
    var numero by mutableStateOf("")
    var andar by mutableStateOf("")
    var interfone by mutableStateOf("")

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
        if (condominioId.trim().toLongOrNull() == null) return "Escolha o condomínio em uso para cadastrar o apartamento."
        if (bloco.isBlank()) return "Informe o bloco."
        if (bloco.trim().length > 10) return "O bloco aceita até 10 caracteres."
        val n = numero.trim().toIntOrNull()
        if (n == null || n <= 0) return "Informe um número de apartamento maior que zero."
        if (andar.isBlank()) return "Informe o andar."
        if (andar.trim().length > 10) return "O andar aceita até 10 caracteres."
        if (interfone.trim().length > 10) return "O interfone aceita até 10 caracteres."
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
