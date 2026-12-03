package org.example.condominio.presentation.screens.ocorrencia

import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoVinculo
import org.example.condominio.presentation.config.Servico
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
import org.example.condominio.presentation.viewmodel.OcorrenciaViewModel
import org.example.condominio.domain.model.VISIBILIDADES
import org.example.condominio.domain.model.rotuloDaVisibilidade

/** Tela de formulário (cadastro e edição) de ocorrência. */
@Composable
fun OcorrenciaFormularioScreen(viewModel: OcorrenciaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar ocorrência" else "Cadastrar ocorrência",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Condomínio", Servico.CONDOMINIOS, viewModel.condominioId, { viewModel.condominioId = it })
            CampoSelecao(
                "Categoria",
                viewModel.categoria,
                listOf("Manutenção" to "Manutenção", "Segurança" to "Segurança", "Barulho" to "Barulho", "Cobrança indevida" to "Cobrança indevida", "Limpeza" to "Limpeza", "Outro" to "Outro"),
                { viewModel.categoria = it },
                "Selecione"
            )
            CampoTexto("Descrição", viewModel.descricao, { viewModel.descricao = it }, "Descreva com pelo menos 10 caracteres")
            CampoSelecao(
                "Quem pode ver",
                viewModel.visibilidade,
                VISIBILIDADES,
                { viewModel.visibilidade = it },
                if (edicao) "Manter a atual" else rotuloDaVisibilidade("RESTRITA")
            )
            if (edicao && viewModel.alteraStatus) CampoSelecao(
                "Status",
                viewModel.status,
                listOf("Aberta" to "Aberta", "Em andamento" to "Em andamento", "Resolvida" to "Resolvida"),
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
