package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.RegistroRequest
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoAutenticacao
import org.example.condominio.data.session.SessaoAuth
import kotlin.coroutines.cancellation.CancellationException

/**
 * ViewModel das telas de Login e Registro.
 * Em caso de sucesso, o token JWT recebido é guardado na [SessaoAuth] compartilhada.
 */
class AuthViewModel(
    private val repositorio: RepositorioRemotoAutenticacao,
    private val sessao: SessaoAuth
) : ViewModel() {

    // Login
    var emailLogin by mutableStateOf("")
    var senhaLogin by mutableStateOf("")

    // Registro
    var nome by mutableStateOf("")
    var cpf by mutableStateOf("")
    var emailRegistro by mutableStateOf("")
    var senhaRegistro by mutableStateOf("")
    var confirmarSenha by mutableStateOf("")
    var telefone by mutableStateOf("")

    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set

    fun dispensarMensagem() {
        mensagem = null
    }

    fun limparLogin() {
        emailLogin = ""
        senhaLogin = ""
    }

    fun limparRegistro() {
        nome = ""
        cpf = ""
        emailRegistro = ""
        senhaRegistro = ""
        confirmarSenha = ""
        telefone = ""
    }

    fun entrar(aoSucesso: () -> Unit) {
        if (emailLogin.isBlank() || senhaLogin.isBlank()) {
            mensagem = "Informe o e-mail e a senha."
            return
        }
        val email = emailLogin.trim()
        val senha = senhaLogin
        executar(aoSucesso) {
            sessao.iniciar(repositorio.login(email, senha))
            limparLogin()
        }
    }

    fun registrar(aoSucesso: () -> Unit) {
        val erro = when {
            nome.isBlank() -> "Informe o nome."
            cpf.trim().length != 11 -> "O CPF deve ter 11 números."
            emailRegistro.isBlank() -> "Informe o e-mail."
            senhaRegistro.isBlank() -> "Informe a senha."
            confirmarSenha.isBlank() -> "Confirme a senha."
            senhaRegistro != confirmarSenha -> "A senha e a confirmação não coincidem."
            else -> null
        }
        if (erro != null) {
            mensagem = erro
            return
        }
        val dados = RegistroRequest(
            nome = nome.trim(),
            cpf = cpf.trim(),
            email = emailRegistro.trim(),
            senha = senhaRegistro,
            telefone = telefone.trim().ifBlank { null }
        )
        executar(aoSucesso) {
            sessao.iniciar(repositorio.registrar(dados), dados.nome)
            limparRegistro()
        }
    }

    private fun executar(aoSucesso: () -> Unit, acao: suspend () -> Unit) {
        viewModelScope.launch {
            carregando = true
            try {
                acao()
                carregando = false
                aoSucesso()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem = e.mensagemAmigavel()
            } finally {
                carregando = false
            }
        }
    }
}
