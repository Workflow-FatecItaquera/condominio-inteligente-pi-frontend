package org.example.condominio.presentation.screens.areacomum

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
import org.example.condominio.presentation.viewmodel.AreaComumViewModel
import org.example.condominio.portal.FotoDoCadastro
import org.example.condominio.presentation.components.CampoNumero

@Composable
fun AreaComumFormularioScreen(viewModel: AreaComumViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar área comum" else "Cadastrar área comum",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoCondominioEmUso(viewModel.condominioId) { viewModel.condominioId = it }
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it.take(100) }, "Ex.: Salão de festas")
            CampoTexto("Tipo", viewModel.tipo, { viewModel.tipo = it.take(50) }, "Ex.: Lazer")
            CampoNumero("Capacidade", viewModel.capacidade, { viewModel.capacidade = it }, "Número de pessoas")
            val tinhaReferencia = remember(viewModel.idEmEdicao) { viewModel.foto.isNotBlank() }
            if (tinhaReferencia) CampoTexto("Referência antiga de foto (texto)", viewModel.foto, { viewModel.foto = it }, "Opcional")
            val id = viewModel.idEmEdicao
            if (id == null) Text("Grave o cadastro para depois adicionar a fotografia.", color = CorTextoSecundario)
            else FotoDoCadastro("/api/condominios/${viewModel.condominioDaFoto}/areascomuns/$id/foto", viewModel.fotoGravada, viewModel.nome, "Fotografia da área") { viewModel.atualizarLista() }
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
