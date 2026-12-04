package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoAreaComum
import org.example.condominio.domain.model.AreaComum

class AreaComumViewModel(private val repositorio: RepositorioRemotoAreaComum) : CrudViewModel<AreaComum>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var condominioId by mutableStateOf("")
    var nome by mutableStateOf("")
    var tipo by mutableStateOf("")
    var capacidade by mutableStateOf("")
    var foto by mutableStateOf("")
    /** Fotografia gravada do registro em edição; é enviada à parte. */
    var fotoGravada by mutableStateOf<String?>(null)
        private set

    /** Condomínio da área gravada: não muda enquanto o campo é editado. */
    var condominioDaFoto by mutableStateOf<Long?>(null)
        private set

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

    fun editar(item: AreaComum) {
        limparCampos()
        idEmEdicao = item.id
        condominioId = item.condominioId.toString()
        nome = item.nome.orEmpty()
        tipo = item.tipo.orEmpty()
        capacidade = item.capacidade.toString()
        foto = item.foto.orEmpty()
        fotoGravada = item.referenciaDaFoto
        condominioDaFoto = item.condominioId
    }

    fun limparCampos() {
        condominioId = ""
        nome = ""
        tipo = ""
        capacidade = ""
        foto = ""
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
        if (condominioId.trim().toLongOrNull() == null) return "Escolha o condomínio em uso para cadastrar a área comum."
        if (nome.trim().length < 3) return "O nome precisa ter pelo menos 3 caracteres."
        if (nome.trim().length > 100) return "O nome aceita até 100 caracteres."
        if (tipo.isBlank()) return "Informe o tipo da área."
        if (tipo.trim().length > 50) return "O tipo aceita até 50 caracteres."
        val c = capacidade.trim().toIntOrNull()
        if (c == null || c <= 0) return "Informe uma capacidade maior que zero."
        if (foto.trim().length > 255) return "A referência antiga de foto aceita até 255 caracteres."
        return null
    }

    private fun montarEntidade(edicao: Boolean): AreaComum = AreaComum(
        id = idEmEdicao,
        condominioId = condominioId.trim().toLong(),
        nome = nome.trim(),
        tipo = tipo.trim(),
        capacidade = capacidade.trim().toInt(),
        foto = foto.trim().ifBlank { null }
    )
}
