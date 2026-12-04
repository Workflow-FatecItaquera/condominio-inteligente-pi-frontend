package org.example.condominio.presentation.screens.apartamento

import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoCondominioEmUso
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
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.ApartamentoViewModel
import org.example.condominio.presentation.components.CampoNumero

@Composable
fun ApartamentoFormularioScreen(viewModel: ApartamentoViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar apartamento" else "Cadastrar apartamento",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoCondominioEmUso(viewModel.condominioId) { viewModel.condominioId = it }
            CampoTexto("Bloco", viewModel.bloco, { viewModel.bloco = it.take(10) }, "Ex.: A")
            CampoNumero("Número", viewModel.numero, { viewModel.numero = it }, "Ex.: 101")
            CampoTexto("Andar", viewModel.andar, { viewModel.andar = it.take(10) }, "Ex.: 1")
            CampoTexto("Interfone", viewModel.interfone, { viewModel.interfone = it.take(10) }, "Opcional")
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
