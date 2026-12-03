package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoCondominio
import org.example.condominio.domain.model.Condominio

/**
 * ViewModel do CRUD de condomínio: guarda os campos do formulário e grava as alterações na API.
 */
class CondominioViewModel(private val repositorio: RepositorioRemotoCondominio) : CrudViewModel<Condominio>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var nome by mutableStateOf("")
    var rua by mutableStateOf("")
    var numero by mutableStateOf("")
    var bairro by mutableStateOf("")
    var cidade by mutableStateOf("")
    var cnpj by mutableStateOf("")
    var foto by mutableStateOf("")
    /** Fotografia gravada do registro em edição; é enviada à parte. */
    var fotoGravada by mutableStateOf<String?>(null)
        private set
    var cep by mutableStateOf("")
    var uf by mutableStateOf("")
    var descricao by mutableStateOf("")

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
    fun editar(item: Condominio) {
        limparCampos()
        idEmEdicao = item.id
        nome = item.nome.orEmpty()
        rua = item.rua.orEmpty()
        numero = item.numero.toString()
        bairro = item.bairro.orEmpty()
        cidade = item.cidade.orEmpty()
        cnpj = item.cnpj.orEmpty()
        foto = item.foto.orEmpty()
        fotoGravada = item.referenciaDaFoto
        cep = item.cep.orEmpty()
        uf = item.uf.orEmpty()
        descricao = item.descricao.orEmpty()
    }

    fun limparCampos() {
        nome = ""
        rua = ""
        numero = ""
        bairro = ""
        cidade = ""
        cnpj = ""
        foto = ""
        cep = ""
        uf = ""
        descricao = ""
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
        if (nome.isBlank()) return "Informe Nome."
        if (rua.isBlank()) return "Informe Rua."
        if (numero.trim().toIntOrNull() == null) return "Informe um número inteiro válido em Número."
        if (bairro.isBlank()) return "Informe Bairro."
        if (cidade.isBlank()) return "Informe Cidade."
        if (cnpj.isBlank()) return "Informe CNPJ."
        if (cnpj.isNotBlank() && cnpj.trim().length != 14) return "CNPJ deve ter 14 números."
        if (cep.isNotBlank() && cep.trim().length != 8) return "CEP deve ter 8 números."
        if (uf.isNotBlank() && uf.trim().length != 2) return "UF deve ter 2 letras."
        if (descricao.trim().length > 500) return "Descrição aceita até 500 caracteres."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Condominio = Condominio(
        id = idEmEdicao,
        nome = nome.trim(),
        rua = rua.trim(),
        numero = numero.trim().toInt(),
        bairro = bairro.trim(),
        cidade = cidade.trim(),
        cnpj = cnpj.trim(),
        foto = foto.trim().ifBlank { null },
        cep = cep.trim().ifBlank { null },
        uf = uf.trim().uppercase().ifBlank { null },
        descricao = descricao.trim().ifBlank { null }
    )
}
