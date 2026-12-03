package org.example.condominio.presentation.screens.cobranca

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
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.CobrancaViewModel

/** Tela de formulário (cadastro e edição) de cobrança. */
@Composable
fun CobrancaFormularioScreen(viewModel: CobrancaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    var confirmarCancelar by remember { mutableStateOf(false) }
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar cobrança" else "Cadastrar cobrança",
        "Confira os dados antes de salvar."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Apartamento", Servico.APARTAMENTOS, viewModel.apartamentoId, { viewModel.apartamentoId = it })
            CampoTexto("Competência", viewModel.competencia, { viewModel.competencia = it }, "AAAA-MM")
            CampoTexto("Valor", viewModel.valor, { viewModel.valor = it }, "Ex.: 150,00")
            CampoTexto("Descrição", viewModel.descricao, { viewModel.descricao = it }, "")
            CampoData("Data de vencimento", viewModel.vencimento, { viewModel.vencimento = it })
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
