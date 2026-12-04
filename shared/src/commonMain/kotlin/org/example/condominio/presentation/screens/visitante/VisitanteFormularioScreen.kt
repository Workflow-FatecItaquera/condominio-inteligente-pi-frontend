package org.example.condominio.presentation.screens.visitante

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.CampoFotografia
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.VisitanteViewModel
import org.example.condominio.presentation.components.CampoNomeDePessoa
import org.example.condominio.presentation.components.CampoTelefone
import org.example.condominio.presentation.components.CampoEmail

@Composable
fun VisitanteFormularioScreen(viewModel: VisitanteViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    TelaBase(
        if (viewModel.editando) "Editar visitante" else "Cadastrar visitante",
        "A autorização de entrada é feita depois, em Visitas."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoNomeDePessoa("Nome", viewModel.nome, { viewModel.nome = it })
            CampoTexto("Documento", viewModel.documento, { viewModel.documento = it }, "RG, CPF ou outro documento", limite = 20)
            CampoTelefone("Telefone (opcional)", viewModel.telefone, { viewModel.telefone = it })
            CampoEmail("E-mail (opcional)", viewModel.email, { viewModel.email = it }, maximo = 100)
            CampoFotografia(viewModel.fotografia, viewModel.nome, !viewModel.carregando)
            val tinhaReferencia = remember(viewModel.idEmEdicao) { viewModel.foto.isNotBlank() }
            if (tinhaReferencia) CampoTexto("Referência antiga de foto (texto)", viewModel.foto, { viewModel.foto = it }, "Opcional")
            AcoesDoFormulario(viewModel.carregando, { viewModel.gravar(aoConcluir = aoGravar) }, viewModel::limparCampos, aoVoltar)
        }
    }
    viewModel.mensagem?.let { MensagemDialogo("Aviso", it, viewModel::dispensarMensagem) }
}
