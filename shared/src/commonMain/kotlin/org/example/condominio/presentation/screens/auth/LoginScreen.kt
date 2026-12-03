package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.Expressao
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.Aviso
import org.example.condominio.presentation.components.TipoAviso
import org.example.condominio.presentation.viewmodel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel, aoEntrar: () -> Unit, aoCriarConta: () -> Unit, recuperar: () -> Unit) {
    AcessoLume("Faça login", "Entre com o e-mail e a senha da sua conta.", false,
        reacao = when {
            viewModel.mensagem != null -> Expressao.TRISTE
            viewModel.carregando -> Expressao.DUVIDA
            else -> Expressao.NORMAL
        }) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            CampoTexto("E-mail", viewModel.emailLogin, { viewModel.emailLogin = it; viewModel.dispensarMensagem() }, "Insira seu e-mail")
            CampoTexto("Senha", viewModel.senhaLogin, { viewModel.senhaLogin = it; viewModel.dispensarMensagem() }, "Insira sua senha", senha = true)
            viewModel.mensagem?.let { Aviso(it, TipoAviso.ERRO) }
            BotaoPrimario(
                if (viewModel.carregando) "Entrando..." else "Entrar",
                aoClicar = { viewModel.entrar(aoEntrar) },
                habilitado = !viewModel.carregando
            )
            BotaoSecundario("Criar conta", aoClicar = aoCriarConta)
            LinkDeAcesso("Esqueci minha senha", recuperar)
        }
    }
}
