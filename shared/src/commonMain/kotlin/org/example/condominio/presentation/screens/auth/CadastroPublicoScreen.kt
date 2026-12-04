package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.viewmodel.AuthViewModel

@Composable
fun CadastroPublicoScreen(
    viewModel: AuthViewModel, aoCadastrar: () -> Unit, aoEntrar: () -> Unit,
    aoCriarSemEntrar: () -> Unit, aoInicio: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.mudarDeTela() }
    val cadastrar = { viewModel.registrar(aoCadastrar, aoCriarSemEntrar) }
    AcessoLume("Crie sua conta", "Depois de criar a conta, você escolhe como deseja começar.", true, aoInicio = aoInicio) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CampoNomeDePessoa("Nome", viewModel.nome, { viewModel.nome = it; viewModel.editar("nome") },
                erro = viewModel.erros["nome"])
            CampoEmail("E-mail", viewModel.emailRegistro, { viewModel.emailRegistro = it; viewModel.editar("email") },
                erro = viewModel.erros["email"])
            CampoTexto("Senha", viewModel.senhaRegistro, { viewModel.senhaRegistro = it.take(50); viewModel.editar("senha") },
                "De 6 a 50 caracteres", senha = true, erro = viewModel.erros["senha"])
            val diferente = viewModel.confirmarSenha.isNotEmpty() && viewModel.confirmarSenha != viewModel.senhaRegistro
            CampoTexto("Confirmar senha", viewModel.confirmarSenha,
                { viewModel.confirmarSenha = it.take(50); viewModel.editar("confirmacao") }, "Repita a senha", senha = true,
                erro = viewModel.erros["confirmacao"] ?: if (diferente) "As senhas ainda não são iguais." else null,
                aoConcluir = cadastrar)
            viewModel.mensagem?.let { Aviso(it, TipoAviso.ERRO) }
            BotaoPrimario(if (viewModel.carregando) "Criando conta..." else "Criar conta", cadastrar, habilitado = !viewModel.carregando)
            LinkDeAcesso("Voltar ao login", aoEntrar)
            LinkDeAcesso("Limpar campos", viewModel::limparRegistro)
        }
    }
}
