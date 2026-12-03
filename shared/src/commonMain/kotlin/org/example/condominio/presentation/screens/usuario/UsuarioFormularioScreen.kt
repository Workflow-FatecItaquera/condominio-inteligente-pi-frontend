package org.example.condominio.presentation.screens.usuario

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoSelecao
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.UsuarioViewModel

/** Tela de formulário (cadastro e edição) de usuário. */
@Composable
fun UsuarioFormularioScreen(viewModel: UsuarioViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar usuário" else "Cadastrar usuário",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it }, "")
            CampoTexto("CPF", viewModel.cpf, { viewModel.cpf = it.filter(Char::isDigit) }, "Somente 11 números")
            if (!edicao) {
                CampoTexto("E-mail", viewModel.email, { viewModel.email = it }, "nome@exemplo.com")
            }
            if (!edicao) {
                CampoTexto("Senha", viewModel.senha, { viewModel.senha = it }, "Informe uma senha", senha = true)
            }
            CampoTexto("Telefone", viewModel.telefone, { viewModel.telefone = it }, "Opcional")
            if (edicao) {
                CampoTexto("Foto (URL)", viewModel.foto, { viewModel.foto = it }, "Opcional")
            }
            if (edicao && org.example.condominio.presentation.config.LocalCatalogo.current.papel == org.example.condominio.data.session.Papel.ADMIN) {
                CampoSelecao(
                    "Papel",
                    viewModel.papeis,
                    listOf("MORADOR" to "MORADOR", "PORTARIA" to "PORTARIA", "SINDICO" to "SINDICO", "ADMIN" to "ADMIN"),
                    { viewModel.papeis = it },
                    "Selecione"
                )
            }
            if (edicao) {
                CampoTexto("Cadastrado em", viewModel.dataCadastro, { }, "", habilitado = false)
                Text("Campo apenas para visualização.", fontSize = 11.sp, color = CorTextoSecundario)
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
