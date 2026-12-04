package org.example.condominio.presentation.screens.visita

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.Apartamento
import org.example.condominio.domain.model.Visitante
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.viewmodel.VisitaViewModel

/** Agendamento de visita: o morador escolhe um visitante já cadastrado e apenas entre as próprias unidades. */
@Composable
fun VisitaFormularioScreen(
    viewModel: VisitaViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit, aoCadastrarVisitante: () -> Unit
) {
    val cat = LocalCatalogo.current
    val unidades = cat[Servico.APARTAMENTOS].itens.filterIsInstance<Apartamento>()
        .filter { it.condominioId == cat.app.sessao.condominio }
        .filter { cat.papel != Papel.MORADOR || it.id in cat.minhasUnidades }
    val visitantes = cat[Servico.VISITANTES]
    val escolhido = visitantes.itens.filterIsInstance<Visitante>().firstOrNull { it.id?.toString() == viewModel.visitanteId }
    TelaBase(
        "Agendar visita",
        "Sem datas, a visita vale a partir de agora por 24 horas. A portaria confere a foto na chegada."
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoVinculo("Visitante", Servico.VISITANTES, viewModel.visitanteId, { viewModel.visitanteId = it })
            if (visitantes.itens.isEmpty() && !visitantes.carregando && visitantes.erro == null)
                Text("Nenhum visitante cadastrado ainda. Cadastre a pessoa, com a fotografia, para agendar.", color = CorTextoSecundario)
            escolhido?.let {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FotoDoVisitante(it.referenciaDaFoto ?: it.foto, it.nome, Modifier.size(56.dp))
                    Column {
                        Text(it.nome, fontWeight = FontWeight.Bold, color = CorTexto)
                        Text(if (it.temFoto || !it.foto.isNullOrBlank()) it.documento else "${it.documento} · sem fotografia", color = CorTextoSecundario)
                    }
                }
            }
            BotaoSecundario("Cadastrar novo visitante", aoCadastrarVisitante)
            CampoSelecao("Unidade de destino", viewModel.apartamentoId,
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
