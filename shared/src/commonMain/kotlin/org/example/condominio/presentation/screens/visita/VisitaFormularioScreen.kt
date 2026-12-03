package org.example.condominio.presentation.screens.visita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.Apartamento
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.viewmodel.VisitaViewModel

/** Autorização de visita: o morador escolhe apenas entre as próprias unidades. */
@Composable
fun VisitaFormularioScreen(viewModel: VisitaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val cat = LocalCatalogo.current
    val unidades = cat[Servico.APARTAMENTOS].itens.filterIsInstance<Apartamento>()
        .filter { it.condominioId == cat.app.sessao.condominio }
        .filter { cat.papel != Papel.MORADOR || it.id in cat.minhasUnidades }
    TelaBase("Autorizar visita", "Sem datas, a autorização vale a partir de agora por 24 horas.") {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Visitante", Servico.VISITANTES, viewModel.visitanteId, { viewModel.visitanteId = it })
            CampoSelecao("Unidade", viewModel.apartamentoId,
                unidades.map { it.id.toString() to "Bloco ${it.bloco} · Apto ${it.numero}" }, { viewModel.apartamentoId = it })
            if (unidades.isEmpty() && !cat[Servico.APARTAMENTOS].carregando)
                Text("Nenhuma unidade disponível para o seu perfil neste condomínio.", color = CorTextoSecundario)
            CampoData("Início (opcional)", viewModel.inicio, { viewModel.inicio = it }, hora = true)
            CampoData("Válida até (opcional)", viewModel.fim, { viewModel.fim = it }, hora = true)
            AcoesDoFormulario(viewModel.carregando, { viewModel.gravar(aoConcluir = aoGravar) }, viewModel::limparCampos, aoVoltar)
        }
    }
    viewModel.mensagem?.let { MensagemDialogo("Aviso", it, viewModel::dispensarMensagem) }
}
