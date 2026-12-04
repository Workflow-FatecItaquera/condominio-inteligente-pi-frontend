package org.example.condominio.presentation.screens.usuario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoSelecao
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.CampoVinculo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.CorVermelho
import org.example.condominio.presentation.components.MascaraCpf
import org.example.condominio.presentation.components.MascaraTelefone
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.components.apenasDigitos
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.viewmodel.UsuarioViewModel
import org.example.condominio.presentation.components.CampoNomeDePessoa
import org.example.condominio.presentation.components.CampoCpf
import org.example.condominio.presentation.components.CampoEmail
import org.example.condominio.presentation.components.CampoTelefone

@Composable
fun UsuarioFormularioScreen(viewModel: UsuarioViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar meus dados" else "Cadastrar pessoa",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!edicao) Text(
                "Crie o acesso de um morador ou porteiro deste condomínio. A pessoa entra com o e-mail e a senha " +
                    "informados e pode trocar a senha em Meu perfil.",
                color = CorTextoSecundario, fontSize = 14.sp
            )
            CampoNomeDePessoa("Nome", viewModel.nome, { viewModel.nome = it }, erro = viewModel.erros["nome"])
            CampoCpf("CPF (opcional)", viewModel.cpf, { viewModel.cpf = it }, erro = viewModel.erros["cpf"])
            if (!edicao) {
                CampoEmail("E-mail", viewModel.email, { viewModel.email = it }, erro = viewModel.erros["email"])
                CampoTexto("Senha provisória", viewModel.senha, { viewModel.senha = it }, "De 6 a 50 caracteres",
                    senha = true, erro = viewModel.erros["senha"])
                CampoTexto("Confirmar senha", viewModel.confirmarSenha, { viewModel.confirmarSenha = it },
                    senha = true, erro = viewModel.erros["confirmacao"])
            }
            CampoTelefone("Telefone (opcional)", viewModel.telefone, { viewModel.telefone = it }, erro = viewModel.erros["telefone"])
            if (!edicao) {
                CampoSelecao("Perfil", viewModel.papel, listOf("MORADOR" to "Morador", "PORTARIA" to "Porteiro"),
                    { viewModel.papel = it }, "Selecione")
                if (viewModel.papel == "MORADOR") {
                    CampoVinculo("Unidade", Servico.APARTAMENTOS, viewModel.apartamentoId) { viewModel.apartamentoId = it }
                    viewModel.erros["apartamentoId"]?.let { Text(it, color = CorVermelho, fontSize = 13.sp) }
                }
            }
            AcoesDoFormulario(viewModel.carregando, { viewModel.gravar(aoConcluir = aoGravar) }, viewModel::limparCampos, aoVoltar)
        }
    }

    viewModel.mensagem?.let { texto ->
        MensagemDialogo(
            titulo = "Aviso",
            mensagem = texto,
            aoFechar = viewModel::dispensarMensagem
        )
    }
}
