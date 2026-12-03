package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.viewmodel.AuthViewModel

@Composable
fun CadastroPublicoScreen(viewModel: AuthViewModel, aoCadastrar: () -> Unit, aoVoltar: () -> Unit, paraCondominio: Boolean = false) {
    val orientacao = if (paraCondominio) "Primeiro, crie sua conta. Em seguida abrimos o cadastro do condomínio."
    else "Crie sua conta gratuita. Depois, cadastre ou encontre o seu condomínio."
    AcessoLume("Cadastre-se", orientacao, true) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it }, "Nome completo")
            CampoTexto("CPF", viewModel.cpf, { viewModel.cpf = it.filter(Char::isDigit) }, "11 números")
            CampoTexto("E-mail", viewModel.emailRegistro, { viewModel.emailRegistro = it }, "nome@exemplo.com")
            CampoTexto("Senha", viewModel.senhaRegistro, { viewModel.senhaRegistro = it }, "Sua senha", senha = true)
            CampoTexto(
                "Confirmar senha",
                viewModel.confirmarSenha,
                { viewModel.confirmarSenha = it },
                "Repita a senha",
                senha = true,
                erro = if (viewModel.confirmarSenha.isNotEmpty() && viewModel.confirmarSenha != viewModel.senhaRegistro) "As senhas ainda não são iguais." else null
            )
            CampoTexto("Telefone (opcional)", viewModel.telefone, { viewModel.telefone = it }, "Com DDD")
            BotaoPrimario(
                if (viewModel.carregando) "Cadastrando..." else "Cadastrar",
                aoClicar = { viewModel.registrar(aoCadastrar) },
                habilitado = !viewModel.carregando
            )
            LinkDeAcesso("Já tenho conta: voltar ao login", aoVoltar)
        }
    }

    viewModel.mensagem?.let { texto ->
        MensagemDialogo(
            titulo = "Não foi possível cadastrar",
            mensagem = texto,
            aoFechar = viewModel::dispensarMensagem
        )
    }
}
