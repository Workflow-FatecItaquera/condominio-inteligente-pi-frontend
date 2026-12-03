package org.example.condominio.presentation.screens.pagamento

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
import org.example.condominio.presentation.viewmodel.PagamentoViewModel

/** Tela de formulário (cadastro e edição) de pagamento. */
@Composable
fun PagamentoFormularioScreen(viewModel: PagamentoViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar pagamento" else "Cadastrar pagamento",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Cobrança", Servico.COBRANCAS, viewModel.cobrancaId, { viewModel.cobrancaId = it })
            CampoTexto("Valor pago", viewModel.valor, { viewModel.valor = it }, "Ex.: 150,00")
            CampoData("Data de pagamento", viewModel.dataPagamento, { viewModel.dataPagamento = it })
            CampoSelecao(
                "Forma de pagamento",
                viewModel.formaPagamento,
                listOf("PIX" to "PIX", "Dinheiro" to "Dinheiro", "Cartão" to "Cartão", "Transferência" to "Transferência", "Boleto" to "Boleto", "Outro" to "Outro"),
                { viewModel.formaPagamento = it },
                "Selecione"
            )
            CampoVinculo("Confirmado por", Servico.USUARIOS, viewModel.confirmadoPorId, { viewModel.confirmadoPorId = it })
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
