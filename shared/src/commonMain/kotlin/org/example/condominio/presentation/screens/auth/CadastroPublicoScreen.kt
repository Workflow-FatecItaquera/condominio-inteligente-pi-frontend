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
    viewModel: AuthViewModel, aoCadastrar: () -> Unit, aoEntrar: () -> Unit, jornada: Jornada?,
    aoTrocar: () -> Unit, aoCriarSemEntrar: () -> Unit, aoInicio: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.mudarDeTela() }
    val orientacao = when (jornada) {
        Jornada.MORADOR -> "Em seguida você encontra o seu condomínio e pede acesso como morador."
        Jornada.PORTEIRO -> "Em seguida você encontra o condomínio e pede acesso à portaria."
        Jornada.SINDICO -> "Em seguida você cadastra o condomínio e passa a ser o síndico dele."
        null -> "Depois você cadastra ou encontra o seu condomínio."
    }
    val cadastrar = { viewModel.registrar(aoCadastrar, aoCriarSemEntrar) }
    AcessoLume("Crie sua conta", orientacao, true, aoInicio = aoInicio) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it.take(100); viewModel.editar("nome") },
                "Nome completo", erro = viewModel.erros["nome"])
            CampoTexto("CPF", viewModel.cpf, { viewModel.cpf = apenasDigitos(it, 11); viewModel.editar("cpf") },
                "000.000.000-00", erro = viewModel.erros["cpf"], mascara = MascaraCpf)
            CampoTexto("E-mail", viewModel.emailRegistro, { viewModel.emailRegistro = it.take(200); viewModel.editar("email") },
                "nome@exemplo.com", erro = viewModel.erros["email"])
            CampoTexto("Senha", viewModel.senhaRegistro, { viewModel.senhaRegistro = it.take(50); viewModel.editar("senha") },
                "De 6 a 50 caracteres", senha = true, erro = viewModel.erros["senha"])
            val diferente = viewModel.confirmarSenha.isNotEmpty() && viewModel.confirmarSenha != viewModel.senhaRegistro
            CampoTexto("Confirmar senha", viewModel.confirmarSenha,
                { viewModel.confirmarSenha = it.take(50); viewModel.editar("confirmacao") }, "Repita a senha", senha = true,
                erro = viewModel.erros["confirmacao"] ?: if (diferente) "As senhas ainda não são iguais." else null)
            CampoTexto("Telefone (opcional)", viewModel.telefone,
                { viewModel.telefone = apenasDigitos(it, 11); viewModel.editar("telefone") },
                "(00) 00000-0000", erro = viewModel.erros["telefone"], mascara = MascaraTelefone, aoConcluir = cadastrar)
            viewModel.mensagem?.let { Aviso(it, TipoAviso.ERRO) }
            BotaoPrimario(if (viewModel.carregando) "Criando conta..." else "Criar conta", cadastrar, habilitado = !viewModel.carregando)
            LinkDeAcesso("Já tenho conta: entrar", aoEntrar)
            LinkDeAcesso("Mudar minha escolha", aoTrocar)
            LinkDeAcesso("Limpar campos", viewModel::limparRegistro)
        }
    }
}
