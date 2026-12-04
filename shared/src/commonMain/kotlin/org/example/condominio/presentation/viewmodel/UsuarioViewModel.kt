package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.camposRecusados
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoUsuario
import org.example.condominio.domain.model.NovaPessoa
import org.example.condominio.domain.model.Usuario
import org.example.condominio.util.cpfValido
import org.example.condominio.util.nomeDePessoaValido

/** O síndico cadastra moradores e porteiros do condomínio em uso; cada pessoa altera os próprios dados. */
class UsuarioViewModel(
    private val repositorio: RepositorioRemotoUsuario,
    private val condominio: () -> Long?
) : CrudViewModel<Usuario>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var nome by mutableStateOf("")
    var cpf by mutableStateOf("")
    var email by mutableStateOf("")
    var senha by mutableStateOf("")
    var confirmarSenha by mutableStateOf("")
    var telefone by mutableStateOf("")
    var papel by mutableStateOf("MORADOR")
    var apartamentoId by mutableStateOf("")
    /** Referência antiga de foto: o formulário não a edita, apenas a devolve ao servidor. */
    private var fotoAtual: String? = null
    private var cpfGravado = ""

    var erros by mutableStateOf<Map<String, String>>(emptyMap())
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
        idEmEdicao = null
        fotoAtual = null
        cpfGravado = ""
        limparCampos()
    }

    fun editar(item: Usuario) {
        limparCampos()
        idEmEdicao = item.id
        fotoAtual = item.foto
        nome = item.nome
        cpf = item.cpf.filter(Char::isDigit)
        cpfGravado = cpf
        telefone = item.telefone.orEmpty().filter(Char::isDigit)
    }

    fun limparCampos() {
        nome = ""
        cpf = ""
        email = ""
        senha = ""
        confirmarSenha = ""
        telefone = ""
        papel = "MORADOR"
        apartamentoId = ""
        erros = emptyMap()
    }

    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        erros = validar()
        if (erros.isNotEmpty()) {
            mensagem = "Confira os campos destacados."
            return
        }
        viewModelScope.launch {
            carregando = true
            try {
                val id = idEmEdicao
                if (id == null) {
                    repositorio.cadastrarNoCondominio(
                        condominio(),
                        NovaPessoa(
                            nome = nome.trim(), cpf = cpf, email = email.trim(), senha = senha, papel = papel,
                            telefone = telefone.ifEmpty { null },
                            apartamentoId = if (papel == "MORADOR") apartamentoId.toLongOrNull() else null
                        )
                    )
                } else {
                    repositorio.atualizar(
                        id, Usuario(id = id, nome = nome.trim(), cpf = cpf, telefone = telefone.ifEmpty { null }, foto = fotoAtual)
                    )
                }
                novo()
                carregando = false
                aoConcluir()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                erros = e.camposRecusados()
                mensagem = e.mensagemAmigavel()
            } finally {
                carregando = false
            }
        }
    }

    private fun validar(): Map<String, String> = buildMap {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isEmpty()) put("nome", "Informe o nome.")
        else if (nomeLimpo.length !in 3..100) put("nome", "O nome precisa ter entre 3 e 100 caracteres.")
        else if (!editando && !nomeDePessoaValido(nomeLimpo)) put("nome", "Use somente letras no nome.")
        // Opcional. Um CPF já gravado não impede a pessoa de corrigir o restante.
        if (cpf.isNotEmpty() && cpf != cpfGravado) {
            if (cpf.length != 11) put("cpf", "O CPF tem 11 dígitos.")
            else if (!cpfValido(cpf)) put("cpf", "CPF inválido: confira os dígitos.")
        }
        // Um telefone antigo, gravado com outro tamanho, não impede a pessoa de corrigir o nome.
        val tamanhos = if (editando) 8..13 else 10..11
        if (telefone.isNotEmpty() && telefone.length !in tamanhos) put("telefone", "Informe o DDD e o número, com 10 ou 11 dígitos.")
        if (!editando) {
            if (email.isBlank()) put("email", "Informe o e-mail.")
            else if (!emailValido(email.trim())) put("email", "Informe um e-mail válido, como nome@exemplo.com.")
            if (senha.length !in 6..50) put("senha", "A senha precisa ter entre 6 e 50 caracteres.")
            if (confirmarSenha != senha) put("confirmacao", "As senhas informadas não coincidem.")
            if (papel == "MORADOR" && apartamentoId.toLongOrNull() == null) put("apartamentoId", "Selecione uma unidade.")
        }
    }
}
