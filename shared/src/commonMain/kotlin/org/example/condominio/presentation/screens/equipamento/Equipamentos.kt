package org.example.condominio.presentation.screens.equipamento

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.domain.model.Dispositivo
import org.example.condominio.navigation.Destino
import org.example.condominio.navigation.PaginaLume
import org.example.condominio.portal.LocalPortal
import org.example.condominio.portal.SeletorCondominioAtivo
import org.example.condominio.portal.Situacao
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.EquipamentosViewModel

/** Gestão dos equipamentos do condomínio em uso pelo síndico. */
@Composable
fun EquipamentosTela(ir: (Destino) -> Unit) {
    val portal = LocalPortal.current
    val app = portal.app
    val condominio = app.sessao.condominio
    if (condominio == null || !portal.gerenciaEquipamentos) {
        Pagina {
            Cabecalho("Equipamentos", categoria = "Gestão")
            Text("Disponível para o síndico de um condomínio verificado.", color = CorTextoSecundario)
        }
        return
    }
    val vm = viewModel(key = "equipamentos-${app.sessao.token.hashCode()}-$condominio") {
        EquipamentosViewModel(
            RepositorioRemotoDispositivo(app.api) { condominio },
            { app.areasComuns.listar().filter { it.condominioId == condominio } }
        )
    }
    LaunchedEffect(vm, portal.versao) { vm.acompanhar() }
    Pagina {
        Cabecalho("Equipamentos", "Ative e configure o Lume Access deste condomínio.", "Gestão")
        SeletorCondominioAtivo()
        Text("O cadastro e o controle manual de visitantes são gratuitos e funcionam mesmo sem equipamentos.",
            color = CorTextoSecundario, fontSize = 13.sp)
        Linha("Central de portaria", "Acompanhar movimentações e visitantes", "gate") { ir(Destino(PaginaLume.CENTRAL_PORTARIA)) }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val principal: @Composable () -> Unit = { ListaDoCondominio(vm); Ativacao(vm); Catalogo(vm) }
            val detalhe: @Composable () -> Unit = { DetalheDoEquipamento(vm) }
            if (maxWidth >= 760.dp) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(.44f), verticalArrangement = Arrangement.spacedBy(14.dp)) { principal() }
                Column(Modifier.weight(.56f), verticalArrangement = Arrangement.spacedBy(14.dp)) { detalhe() }
            } else Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ListaDoCondominio(vm); DetalheDoEquipamento(vm); Ativacao(vm); Catalogo(vm)
            }
        }
    }
    vm.mensagem?.let { MensagemDialogo("Equipamentos", it, vm::dispensarMensagem) }
}

/** Linha selecionável ou apenas informativa de um equipamento. */
@Composable
internal fun ResumoDoEquipamento(d: Dispositivo, selecionado: Boolean, detalhes: List<String>, aoClicar: (() -> Unit)?) {
    val forma = RoundedCornerShape(14.dp)
    var modificador = Modifier.fillMaxWidth().clip(forma).background(CorCampo)
        .border(if (selecionado) 2.dp else 1.dp, if (selecionado) CorTerracota else CorBorda, forma)
    if (aoClicar != null) modificador = modificador.pointerHoverIcon(PointerIcon.Hand)
        .semantics { this.selected = selecionado }
        .mao().clickable(onClickLabel = "Selecionar equipamento ${d.nome}", onClick = aoClicar)
    Row(modificador.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icone("camera")
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(d.nome.ifBlank { d.deviceId }, color = CorTexto, fontWeight = FontWeight.SemiBold)
            Text(d.deviceId, color = CorTextoSecundario, fontSize = 12.sp)
            detalhes.forEach { Text(it, color = CorTextoSecundario, fontSize = 12.sp) }
        }
        Situacao(d.paraPortaria().situacao.rotulo)
    }
}

@Composable
private fun ListaDoCondominio(vm: EquipamentosViewModel) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Equipamentos do condomínio")
        ConteudoCarga(vm.dispositivos, vm::recarregar) { lista ->
            if (lista.isEmpty()) EstadoVazio("Nenhum equipamento vinculado. Ative abaixo um equipamento autorizado pela plataforma.")
            else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                lista.forEach { d ->
                    ResumoDoEquipamento(d, d.id == vm.selecionadoId, listOf(d.paraPortaria().localizacaoExibida)) { vm.selecionar(d.id) }
                }
            }
        }
    }
}

@Composable
private fun Ativacao(vm: EquipamentosViewModel) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Ativar equipamento")
        Text("Use o identificador e o código fornecidos pela plataforma. Um equipamento desativado volta com o mesmo código.",
            color = CorTextoSecundario, fontSize = 13.sp)
        CampoTexto("Identificador (deviceId)", vm.identificador, { vm.identificador = it }, "Ex.: condominio-esp32-01")
        CampoTexto("Código de ativação", vm.codigo, { vm.codigo = it }, senha = true)
        CampoTexto("Nome de exibição (opcional)", vm.novoNome, { vm.novoNome = it.take(100) })
        CampoTexto("Localização (opcional)", vm.novaLocalizacao, { vm.novaLocalizacao = it.take(150) })
        BotaoPrimario(if (vm.ocupado) "Aguarde…" else "Ativar equipamento", vm::ativar, !vm.ocupado)
    }
}

@Composable
private fun Catalogo(vm: EquipamentosViewModel) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Produtos IoT")
        ConteudoCarga(vm.produtos, null) { produtos ->
            if (produtos.isEmpty()) EstadoVazio("Nenhum produto no catálogo.")
            produtos.forEach { p ->
                Text(p.nome, color = CorTexto, fontWeight = FontWeight.SemiBold)
                Text(p.descricao, color = CorTextoSecundario, fontSize = 13.sp)
                Text(if (p.disponivelParaVenda) "Disponível para aquisição" else "Sem venda pelo aplicativo",
                    color = CorTextoSecundario, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DetalheDoEquipamento(vm: EquipamentosViewModel) {
    val d = vm.selecionado
    if (d == null) {
        Painel(Modifier.fillMaxWidth()) { EstadoVazio("Selecione um equipamento para configurar e acompanhar.") }
        return
    }
    var desativando by remember(d.id) { mutableStateOf(false) }
    Painel(Modifier.fillMaxWidth()) {
        Legenda("Configuração")
        Secao(d.nome.ifBlank { d.deviceId })
        SelectionContainer { Text("deviceId: ${d.deviceId} (não é alterado)", color = CorTextoSecundario, fontSize = 13.sp) }
        CampoTexto("Nome de exibição", vm.nome, { vm.nome = it.take(100) })
        CampoTexto("Localização", vm.localizacao, { vm.localizacao = it.take(150) }, "Ex.: Entrada principal")
        if (vm.areas.isNotEmpty()) CampoSelecao("Área comum (opcional)", vm.areaId,
            listOf("" to "Nenhuma") + vm.areas.mapNotNull { a -> a.id?.let { it.toString() to a.nome } },
            { vm.areaId = it }, "Nenhuma")
        // Depois de uma falha o que foi digitado continua nos campos; o aviso evita parecer que valeu.
        if (vm.nome.trim() != d.nome || vm.localizacao.trim() != d.localizacao.orEmpty() || vm.areaId != d.areaComumId?.toString().orEmpty())
            Text("Alterações ainda não gravadas.", color = CorVermelho, fontSize = 13.sp)
        BotaoPrimario(if (vm.ocupado) "Aguarde…" else "Salvar configuração", vm::salvar, !vm.ocupado)
        when (d.statusAtivacao) {
            "ATIVADO" -> BotaoSecundario("Desativar equipamento", { desativando = true })
            "DESATIVADO" -> {
                Text("Desativado: não aceita pedidos de abertura.", color = CorVermelho, fontSize = 13.sp)
                TextButton(onClick = { vm.identificador = d.deviceId }, modifier = Modifier.mao()) { Text("Preencher a ativação para reativar") }
            }
        }
    }
    Painel(Modifier.fillMaxWidth()) {
        Secao("Situação operacional")
        ConteudoCarga(vm.situacao, vm::recarregar) { s ->
            val dados = s.dispositivo.paraPortaria()
            Text("Ativação: ${dados.situacao.rotulo}", color = CorTexto, fontSize = 14.sp)
            Text("Transporte de comandos: ${nomeDoTransporte(s.modoTransporte)}", color = CorTexto, fontSize = 14.sp)
            Text("Abertura é pedida pela portaria; o equipamento não confirma a execução.", color = CorTextoSecundario, fontSize = 13.sp)
            dados.detalhes.forEach { Text("${it.rotulo}: ${it.valor}", color = CorTextoSecundario, fontSize = 13.sp) }
        }
    }
    Painel(Modifier.fillMaxWidth()) {
        Secao("Movimentações recebidas")
        ConteudoCarga(vm.eventos, vm::recarregar) { historico ->
            if (historico.itens.isEmpty()) EstadoVazio("Nenhuma movimentação registrada.")
            else {
                Text("Exibindo ${historico.itens.size} de ${historico.total}", color = CorTextoSecundario, fontSize = 12.sp)
                historico.itens.forEachIndexed { i, e ->
                    if (i > 0) Divisor()
                    Text(e.titulo, color = CorTexto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    e.detalhes.forEach { Text(it, color = CorTextoSecundario, fontSize = 13.sp) }
                }
                if (historico.total > historico.itens.size && historico.itens.size < 100)
                    BotaoSecundario("Carregar anteriores", vm::carregarMaisEventos)
            }
        }
    }
    if (vm.ocupado) LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorTerracota, trackColor = CorAreia)
    if (desativando) ConfirmarDialogo(
        titulo = "Desativar equipamento?",
        mensagem = "“${d.nome}” deixa de aceitar pedidos de abertura. Para reativar será preciso o código de ativação. " +
            "Visitantes e cadastros continuam funcionando.",
        aoCancelar = { desativando = false },
        aoConfirmar = { desativando = false; vm.desativar() },
        textoConfirmar = "Desativar",
        perigo = true
    )
}
