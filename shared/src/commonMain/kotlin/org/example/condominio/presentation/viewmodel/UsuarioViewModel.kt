package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoUsuario
import org.example.condominio.domain.model.Usuario
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

/**
 * ViewModel do CRUD de usuário: guarda os campos do formulário e grava as alterações na API.
 */
class UsuarioViewModel(private val repositorio: RepositorioRemotoUsuario) : CrudViewModel<Usuario>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var nome by mutableStateOf("")
    var cpf by mutableStateOf("")
    var email by mutableStateOf("")
    var senha by mutableStateOf("")
    var telefone by mutableStateOf("")
    var foto by mutableStateOf("")
    var papeis by mutableStateOf("")
    private var papelOriginal = ""
    var dataCadastro by mutableStateOf("")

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
    fun editar(item: Usuario) {
        limparCampos()
        idEmEdicao = item.id
        nome = item.nome.orEmpty()
        cpf = item.cpf.orEmpty()
        telefone = item.telefone.orEmpty()
        foto = item.foto.orEmpty()
        papeis = item.papelGlobal ?: "USUARIO"
        papelOriginal = papeis
        dataCadastro = item.dataCadastro?.paraTextoIso().orEmpty()
    }

    fun limparCampos() {
        nome = ""
        cpf = ""
        email = ""
        senha = ""
        telefone = ""
        foto = ""
        papeis = ""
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
                if (id == null) {
                    repositorio.criar(entidade)
                } else {
                    repositorio.atualizar(id, entidade)
                    if (papeis != papelOriginal) {
                        try {
                            repositorio.alterarPapel(id, papeis)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            mensagem = "Perfil salvo. Falha ao alterar papel: ${e.mensagemAmigavel()}"
                            return@launch
                        }
                    }
                }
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
        if (cpf.isBlank()) return "Informe CPF."
        if (cpf.isNotBlank() && cpf.trim().length != 11) return "CPF deve ter 11 números."
        if (!edicao) {
            if (email.isBlank()) return "Informe E-mail."
        }
        if (!edicao) {
            if (senha.isBlank()) return "Informe Senha."
        }
        if (edicao) {
            if (papeis.isBlank()) return "Selecione Papel."
        }
        return null
    }

    private fun montarEntidade(edicao: Boolean): Usuario = Usuario(
        id = idEmEdicao,
        nome = nome.trim(),
        cpf = cpf.trim(),
        email = if (!edicao) email.trim() else null,
        senha = if (!edicao) senha else null,
        telefone = telefone.trim().ifBlank { null },
        foto = if (edicao) foto.trim().ifBlank { null } else null,
        papeis = if (edicao) papeis.trim() else null
    )
}
