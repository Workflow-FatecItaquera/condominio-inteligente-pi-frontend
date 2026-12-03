package org.example.condominio.presentation.screens.condominio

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
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.CondominioViewModel

/** Tela de formulário (cadastro e edição) de condomínio. */
@Composable
fun CondominioFormularioScreen(viewModel: CondominioViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    var confirmarCancelar by remember { mutableStateOf(false) }
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar condomínio" else "Cadastrar condomínio",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it }, "")
            CampoTexto("Rua", viewModel.rua, { viewModel.rua = it }, "")
            CampoTexto("Número", viewModel.numero, { viewModel.numero = it.filter(Char::isDigit) }, "Informe o número")
            CampoTexto("Bairro", viewModel.bairro, { viewModel.bairro = it }, "")
            CampoTexto("Cidade", viewModel.cidade, { viewModel.cidade = it }, "")
            CampoTexto("CNPJ", viewModel.cnpj, { viewModel.cnpj = it.filter(Char::isDigit) }, "14 números")
            CampoTexto("Foto (URL)", viewModel.foto, { viewModel.foto = it }, "Opcional")
            BotaoPrimario(
                if (viewModel.carregando) "Salvando…" else "Salvar",
                aoClicar = { viewModel.gravar(aoConcluir = aoGravar) },
                habilitado = !viewModel.carregando
            )
            Text(
                "← Voltar",
                fontSize = 13.sp,
                color = CorTextoSecundario,
                modifier = Modifier.clickable { confirmarCancelar = true }.padding(vertical = 6.dp)
            )
        }
    }

    if (confirmarCancelar) {
        ConfirmarDialogo(
            titulo = "Descartar preenchimento?",
            mensagem = "Os campos preenchidos nesta tela serão descartados.",
            aoCancelar = { confirmarCancelar = false },
            aoConfirmar = {
                confirmarCancelar = false
                aoVoltar()
            },
            textoConfirmar = "Descartar",
            perigo = true
        )
    }

    viewModel.mensagem?.let { texto ->
        MensagemDialogo(
            titulo = "Aviso",
            mensagem = texto,
            aoFechar = viewModel::dispensarMensagem
        )
    }
}
