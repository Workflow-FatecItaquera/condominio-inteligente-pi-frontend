package org.example.condominio.presentation.screens.encomenda

import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoVinculo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.components.CampoData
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
import org.example.condominio.presentation.components.CampoSelecao
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.EncomendaViewModel

/** Tela de formulário (cadastro e edição) de encomenda. */
@Composable
fun EncomendaFormularioScreen(viewModel: EncomendaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar encomenda" else "Cadastrar encomenda",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Apartamento", Servico.APARTAMENTOS, viewModel.apartamentoId, { viewModel.apartamentoId = it })
            CampoTexto("Código", viewModel.codigo, { viewModel.codigo = it }, "")
            CampoTexto("Descrição", viewModel.descricao, { viewModel.descricao = it }, "")
            CampoData("Recebida em", viewModel.recebidaEm, { viewModel.recebidaEm = it }, hora = true)
            CampoData("Retirada em", viewModel.retiradaEm, { viewModel.retiradaEm = it }, hora = true)
            CampoSelecao(
                "Status",
                viewModel.status,
                listOf("Pendente" to "Pendente", "Recebida" to "Recebida", "Retirada" to "Retirada"),
                { viewModel.status = it },
                "Selecione"
            )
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
