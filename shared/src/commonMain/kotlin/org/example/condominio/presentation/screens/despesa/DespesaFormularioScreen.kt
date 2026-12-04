package org.example.condominio.presentation.screens.despesa

import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoCondominioEmUso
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
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.DespesaViewModel
import org.example.condominio.presentation.components.CampoDinheiro

@Composable
fun DespesaFormularioScreen(viewModel: DespesaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar despesa" else "Cadastrar despesa",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoCondominioEmUso(viewModel.condominioId) { viewModel.condominioId = it }
            CampoTexto("Descrição", viewModel.descricao, { viewModel.descricao = it }, "Ex.: Manutenção do elevador", limite = 255)
            CampoTexto("Categoria", viewModel.categoria, { viewModel.categoria = it }, "Ex.: Manutenção", limite = 50)
            CampoDinheiro("Valor", viewModel.valor, { viewModel.valor = it })
            CampoData("Vencimento", viewModel.vencimento, { viewModel.vencimento = it })
            CampoData("Data do pagamento (opcional)", viewModel.dataPagamento, { viewModel.dataPagamento = it })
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
