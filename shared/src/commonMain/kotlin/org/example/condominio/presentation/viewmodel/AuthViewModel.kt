package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.remote.RegistroRequest
import org.example.condominio.data.remote.camposRecusados
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoAutenticacao
import org.example.condominio.data.session.SessaoAuth

class AuthViewModel(
    private val repositorio: RepositorioRemotoAutenticacao,
    private val sessao: SessaoAuth
) : ViewModel() {

    var emailLogin by mutableStateOf("")
    var senhaLogin by mutableStateOf("")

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
    /** Confirmação exibida na entrada, por exemplo depois de criar a conta. */
    var aviso by mutableStateOf<String?>(null)
        private set
    /** Problemas por campo: "nome", "cpf", "email", "senha", "confirmacao", "telefone". */
    var erros by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    fun editar(campo: String) {
        erros = erros - campo
        mensagem = null
    }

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
        erros = emptyMap()
        mensagem = null
    }

    fun mudarDeTela() {
        erros = emptyMap()
        mensagem = null
    }

    fun entrar(aoSucesso: () -> Unit) {
        if (carregando) return
        val email = emailLogin.trim()
        val senha = senhaLogin
        mensagem = null
        aviso = null
        erros = buildMap {
            if (email.isEmpty()) put("email", "Informe o e-mail.")
            if (senha.isEmpty()) put("senha", "Informe a senha.")
        }
        if (erros.isNotEmpty()) return
        executar(aoSucesso) {
            sessao.iniciar(repositorio.login(email, senha))
            limparLogin()
        }
    }

    /** Cria a conta e entra. Se só a entrada falhar, [aoCriarSemEntrar] leva ao login com o e-mail preenchido. */
    fun registrar(aoSucesso: () -> Unit, aoCriarSemEntrar: () -> Unit = {}) {
        if (carregando) return
        aviso = null
        erros = validarCadastro()
        mensagem = if (erros.isEmpty()) null else "Confira os campos destacados."
        if (erros.isNotEmpty()) return
        val dados = RegistroRequest(
            nome = nome.trim(),
            cpf = cpf,
            email = emailRegistro.trim(),
            senha = senhaRegistro,
            telefone = telefone.ifEmpty { null }
        )
        var criada = false
        executar(aoSucesso, aoFalhar = {
            if (criada) {
                emailLogin = dados.email
                senhaLogin = ""
                limparRegistro()
                aviso = "Conta criada. Não foi possível entrar automaticamente: ${it.mensagemAmigavel()}"
                aoCriarSemEntrar()
            } else {
                mensagem = it.mensagemAmigavel()
                erros = it.camposRecusados()
            }
        }) {
            repositorio.criarConta(dados)
            criada = true
            sessao.iniciar(repositorio.login(dados.email, dados.senha), dados.nome)
            limparRegistro()
        }
    }

    private fun validarCadastro(): Map<String, String> = buildMap {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isEmpty()) put("nome", "Informe o seu nome.")
        else if (nomeLimpo.length !in 3..100) put("nome", "O nome precisa ter entre 3 e 100 caracteres.")
        if (cpf.isEmpty()) put("cpf", "Informe o CPF.")
        else if (cpf.length != 11) put("cpf", "O CPF precisa ter 11 dígitos.")
        val email = emailRegistro.trim()
        if (email.isEmpty()) put("email", "Informe o e-mail.")
        else if (!emailValido(email)) put("email", "Informe um e-mail válido, como nome@exemplo.com.")
        if (senhaRegistro.length !in 6..50) put("senha", "A senha precisa ter entre 6 e 50 caracteres.")
        if (confirmarSenha.isEmpty()) put("confirmacao", "Confirme a senha.")
        else if (confirmarSenha != senhaRegistro) put("confirmacao", "As senhas informadas não coincidem.")
        if (telefone.isNotEmpty() && telefone.length !in 10..11) put("telefone", "Informe o DDD e o número, com 10 ou 11 dígitos.")
    }

    private fun executar(aoSucesso: () -> Unit, aoFalhar: (Exception) -> Unit = { mensagem = it.mensagemAmigavel() }, acao: suspend () -> Unit) {
        carregando = true
        viewModelScope.launch {
            try {
                acao()
                carregando = false
                aoSucesso()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                aoFalhar(e)
            } finally {
                carregando = false
            }
        }
    }
}
