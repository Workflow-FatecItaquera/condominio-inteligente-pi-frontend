package org.example.condominio.presentation.screens.equipamento

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.data.repository.RepositorioRemotoPlataformaIot
import org.example.condominio.domain.model.DiagnosticoIot
import org.example.condominio.domain.model.Dispositivo
import org.example.condominio.portal.LocalPortal
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.PlataformaIotViewModel
import org.example.condominio.util.instanteFormatado

private val FILTROS = listOf(
    "" to "Todos", "PENDENTE" to "Pendentes", "DISPONIVEL" to "Disponíveis",
    "ATIVADO" to "Ativados", "DESATIVADO" to "Desativados"
)

/**
 * Registro, liberação e diagnóstico pelo administrador global. Não mostra movimentações nem abre portões:
 * a operação pertence a cada condomínio.
 */
@Composable
fun PlataformaIotTela() {
    val portal = LocalPortal.current
    val app = portal.app
    if (!portal.administraPlataforma) {
        Pagina {
            Cabecalho("Equipamentos da plataforma", categoria = "Administração")
            Text("Exclusivo do administrador da plataforma.", color = CorTextoSecundario)
        }
        return
    }
    val vm = viewModel(key = "plataforma-iot-${app.sessao.token.hashCode()}") {
        PlataformaIotViewModel(RepositorioRemotoPlataformaIot(app.api))
    }
    LaunchedEffect(vm, portal.versao) { vm.atualizar() }
    var liberando by remember { mutableStateOf<Dispositivo?>(null) }
    Pagina {
        Cabecalho("Equipamentos da plataforma", "Autorize, libere e diagnostique equipamentos.", "Administração")
        BotaoSecundario("Atualizar", vm::recarregar)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val formulario: @Composable () -> Unit = { Diagnostico(vm); Registro(vm) }
            val lista: @Composable () -> Unit = { Estoque(vm) { liberando = it } }
            if (maxWidth >= 760.dp) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(.55f), verticalArrangement = Arrangement.spacedBy(14.dp)) { lista() }
                Column(Modifier.weight(.45f), verticalArrangement = Arrangement.spacedBy(14.dp)) { formulario() }
            } else Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { lista(); formulario() }
        }
    }
    liberando?.let { d ->
        var codigo by remember(d.id) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { liberando = null },
            title = { Text("Liberar equipamento?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${d.deviceId} sai do condomínio atual, perde nome e localização e volta ao estoque.")
                    CampoTexto("Novo código de ativação", codigo, { codigo = it }, "De 8 a 72 caracteres", senha = true)
                }
            },
            confirmButton = {
                TextButton(enabled = codigo.trim().length >= 8, onClick = { vm.liberar(d.id, codigo); liberando = null }, modifier = Modifier.mao(codigo.trim().length >= 8)) { Text("Liberar") }
            },
            dismissButton = { TextButton(onClick = { liberando = null }, modifier = Modifier.mao()) { Text("Voltar") } }
        )
    }
    vm.mensagem?.let { MensagemDialogo("Equipamentos", it, vm::dispensarMensagem) }
}

@Composable
private fun Estoque(vm: PlataformaIotViewModel, aoLiberar: (Dispositivo) -> Unit) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Equipamentos conhecidos")
        CampoSelecao("Situação", vm.filtro, FILTROS, vm::filtrar, "Todos")
        ConteudoCarga(vm.dispositivos, vm::recarregar) { lista ->
            if (lista.isEmpty()) EstadoVazio("Nenhum equipamento nesta situação.")
            else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                lista.forEach { d ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ResumoDoEquipamento(
                            d, false, listOfNotNull(
                                d.numeroSerie?.let { "Série $it" },
                                d.condominioId?.let { "Condomínio nº $it" } ?: "Sem condomínio",
                                d.ultimoContatoEm?.let { "Último contato ${it.instanteFormatado()}" }
                            ), null
                        )
                        if (d.statusAtivacao == "PENDENTE") {
                            Text("Visto apenas no MQTT: ninguém pode ativá-lo antes do registro.", color = CorTextoSecundario, fontSize = 12.sp)
                            BotaoSecundario("Registrar este identificador", { vm.identificador = d.deviceId })
                        } else BotaoSecundario("Liberar para nova ativação", { aoLiberar(d) })
                    }
                }
            }
        }
    }
}

@Composable
private fun Registro(vm: PlataformaIotViewModel) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Registrar equipamento")
        CampoTexto("Identificador (deviceId)", vm.identificador, { vm.identificador = it }, "Igual ao gravado no equipamento")
        CampoTexto("Número de série", vm.numeroSerie, { vm.numeroSerie = it.take(60) })
        CampoTexto("Código de ativação", vm.codigo, { vm.codigo = it }, "De 8 a 72 caracteres", senha = true)
        CampoTexto("Nome inicial (opcional)", vm.nome, { vm.nome = it.take(100) })
        BotaoPrimario(if (vm.ocupado) "Aguarde…" else "Registrar", vm::registrar, !vm.ocupado)
    }
}

@Composable
private fun Diagnostico(vm: PlataformaIotViewModel) {
    Painel(Modifier.fillMaxWidth()) {
        Secao("Diagnóstico")
        ConteudoCarga(vm.diagnostico, vm::recarregar) { d -> linhas(d).forEach { Text(it, color = CorTexto, fontSize = 13.sp) } }
    }
}

private fun linhas(d: DiagnosticoIot): List<String> {
    val r = d.recebimento
    fun simNao(v: Boolean) = if (v) "sim" else "não"
    return listOfNotNull(
        "Recebimento MQTT: ${if (r.habilitado) "habilitado" else "desligado"}",
        "Conectado: ${simNao(r.conectado)} · inscrito: ${simNao(r.inscrito)}",
        "Broker: ${r.broker.ifBlank { "—" }}",
        "Tópico: ${r.topico.ifBlank { "—" }}",
        "Mensagens aceitas: ${r.mensagensRecebidas} · recusadas: ${r.mensagensRecusadas}",
        r.ultimaRecusa?.let { "Última recusa: $it (${r.ultimaRecusaEm.instanteFormatado()})" },
        "Envio de comandos: ${nomeDoTransporte(d.envio.transporte)} · ${if (d.envio.disponivel) "disponível" else "indisponível"}",
        d.envio.bloqueio?.let { "Bloqueio: $it" }
    )
}
