package org.example.condominio.presentation.screens.condominio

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
import org.example.condominio.presentation.components.AcoesDoFormulario
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.ConfirmarDialogo
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase
import org.example.condominio.presentation.viewmodel.CondominioViewModel
import org.example.condominio.portal.FotoDoCadastro
import org.example.condominio.presentation.components.CampoCnpj
import org.example.condominio.presentation.components.CampoCep
import org.example.condominio.presentation.components.CampoNumero

@Composable
fun CondominioFormularioScreen(viewModel: CondominioViewModel, aoVoltar: () -> Unit, aoGravar: () -> Unit) {
    val edicao = viewModel.editando

    TelaBase(
        if (edicao) "Editar condomínio" else "Cadastrar condomínio",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CampoTexto("Nome", viewModel.nome, { viewModel.nome = it }, "Ex.: Residencial das Flores", limite = 100)
            CampoCnpj("CNPJ", viewModel.cnpj, { viewModel.cnpj = it })
            CampoCep("CEP (opcional)", viewModel.cep, { viewModel.cep = it })
            CampoTexto("Rua", viewModel.rua, { viewModel.rua = it }, limite = 80)
            CampoNumero("Número", viewModel.numero, { viewModel.numero = it }, "Ex.: 250")
            CampoTexto("Bairro", viewModel.bairro, { viewModel.bairro = it }, limite = 80)
            CampoTexto("Cidade", viewModel.cidade, { viewModel.cidade = it }, limite = 80)
            CampoTexto("UF (opcional)", viewModel.uf, { viewModel.uf = it.filter(Char::isLetter).take(2).uppercase() }, "Ex.: SP")
            CampoTexto("Descrição (opcional)", viewModel.descricao, { viewModel.descricao = it }, limite = 500)
            val tinhaReferencia = remember(viewModel.idEmEdicao) { viewModel.foto.isNotBlank() }
            if (tinhaReferencia) CampoTexto("Referência antiga de foto (texto)", viewModel.foto, { viewModel.foto = it }, "Opcional")
            val id = viewModel.idEmEdicao
            if (id == null) Text("Grave o cadastro para depois adicionar a fotografia.", color = CorTextoSecundario)
            else FotoDoCadastro("/api/condominios/$id/foto", viewModel.fotoGravada, viewModel.nome, "Fotografia do condomínio") { viewModel.atualizarLista() }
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
