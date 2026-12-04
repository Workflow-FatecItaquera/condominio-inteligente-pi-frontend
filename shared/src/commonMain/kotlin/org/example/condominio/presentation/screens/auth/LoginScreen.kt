package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.Aviso
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.Expressao
import org.example.condominio.presentation.components.TipoAviso
import org.example.condominio.presentation.viewmodel.AuthViewModel
import org.example.condominio.presentation.components.CampoEmail

@Composable
fun LoginScreen(viewModel: AuthViewModel, aoEntrar: () -> Unit, aoCriarConta: () -> Unit, aoInicio: () -> Unit) {
    LaunchedEffect(Unit) { viewModel.mudarDeTela() }
    val entrar = { viewModel.entrar(aoEntrar) }
    AcessoLume("Faça login", null, false,
        reacao = when {
            viewModel.mensagem != null -> Expressao.TRISTE
            viewModel.carregando -> Expressao.DUVIDA
            else -> Expressao.NORMAL
        }, aoInicio = aoInicio) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            viewModel.aviso?.let { Aviso(it, TipoAviso.CONFIRMACAO) }
            CampoEmail("E-mail", viewModel.emailLogin, { viewModel.emailLogin = it; viewModel.editar("email") },
                erro = viewModel.erros["email"])
            CampoTexto("Senha", viewModel.senhaLogin, { viewModel.senhaLogin = it; viewModel.editar("senha") },
                "Sua senha", senha = true, erro = viewModel.erros["senha"], aoConcluir = entrar)
            viewModel.mensagem?.let { Aviso(it, TipoAviso.ERRO) }
            BotaoPrimario(if (viewModel.carregando) "Entrando..." else "Entrar", entrar, habilitado = !viewModel.carregando)
            BotaoSecundario("Criar conta", aoClicar = aoCriarConta)
        }
    }
}
