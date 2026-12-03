package org.example.condominio.presentation.screens.visita

import org.example.condominio.presentation.components.mao
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.Visita
import org.example.condominio.domain.model.statusDaVisita
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico
import org.example.condominio.presentation.viewmodel.VisitaViewModel
import org.example.condominio.util.instanteFormatado

private val Papel.operaPortaria get() = this == Papel.PORTARIA || this == Papel.SINDICO

/** Validação de código e lista de visitantes esperados no dia, para portaria e síndico. */
@Composable
fun PainelDaPortaria(abrirVisita: (Long) -> Unit) {
    val cat = LocalCatalogo.current
    if (!cat.papel.operaPortaria) return
    val vm = cat.modelo<VisitaViewModel>(Servico.VISITAS)
    LaunchedEffect(vm) { vm.carregarEsperadas() }
    Painel(Modifier.fillMaxWidth()) {
        Secao("Registrar entrada")
        CampoTexto("Código apresentado pelo visitante", vm.codigo, { vm.codigo = it })
        BotaoPrimario(if (vm.carregando) "Validando…" else "Validar e registrar entrada", vm::validarCodigo, !vm.carregando)
    }
    Painel(Modifier.fillMaxWidth()) {
        Secao("Visitantes esperados")
        CampoData("Dia (vazio mostra hoje)", vm.dataEsperadas, { vm.dataEsperadas = it })
        TextButton(onClick = vm::consultarEsperadas, enabled = !vm.carregandoEsperadas, modifier = Modifier.mao(!vm.carregandoEsperadas)) { Text("Consultar") }
        if (vm.carregandoEsperadas) LinearProgressIndicator(Modifier.fillMaxWidth())
        vm.erroEsperadas?.let { Text(it, color = CorVermelho) }
        if (!vm.carregandoEsperadas && vm.erroEsperadas == null && vm.esperadas.isEmpty())
            Text("Ninguém é esperado neste dia.", color = CorTextoSecundario)
        vm.esperadas.forEach { v ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FotoDoVisitante(v.referenciaDaFoto ?: v.foto, v.nome, Modifier.size(52.dp))
                Box(Modifier.weight(1f)) {
                    Linha(v.nome, "Unidade ${v.unidade} · ${statusDaVisita(v.status)} · até ${v.fimPrevisto.instanteFormatado()} · autorizado por ${v.autorizadoPor}", "pass") {
                        abrirVisita(v.id)
                    }
                }
            }
        }
    }
}

/** Ações disponíveis no detalhe de uma visita. O servidor confere vínculo, unidade e situação. */
@Composable
fun AcoesDaVisita(visita: Visita) {
    val cat = LocalCatalogo.current
    val vm = cat.modelo<VisitaViewModel>(Servico.VISITAS)
    val id = visita.id ?: return
    var acao by remember(id) { mutableStateOf<String?>(null) }
    var texto by remember(acao) { mutableStateOf("") }
    val portaria = cat.papel.operaPortaria
    if (visita.status == "AUTORIZADA") {
        if (portaria) {
            BotaoPrimario("Registrar entrada", { acao = "Registrar entrada" }, !vm.carregando)
            BotaoSecundario("Recusar entrada", { acao = "Recusar entrada" })
        }
        if (cat.papel != Papel.PORTARIA) BotaoSecundario("Cancelar autorização", { acao = "Cancelar autorização" })
    }
    if (visita.status == "ENTRADA_REGISTRADA" && portaria) BotaoPrimario("Registrar saída", { acao = "Registrar saída" }, !vm.carregando)
    acao?.let { operacao ->
        AlertDialog(
            onDismissRequest = { acao = null },
            title = { Text(operacao) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${visita.nome} · unidade ${visita.unidade}")
                    when (operacao) {
                        "Registrar entrada" -> CampoTexto("Código apresentado pelo visitante", texto, { texto = it })
                        "Recusar entrada" -> CampoTexto("Motivo", texto, { texto = it }, "Obrigatório")
                        "Cancelar autorização" -> CampoTexto("Motivo", texto, { texto = it }, "Opcional")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = texto.isNotBlank() || operacao == "Registrar saída" || operacao == "Cancelar autorização",
                    onClick = {
                        when (operacao) {
                            "Registrar entrada" -> vm.registrarEntrada(id, texto)
                            "Recusar entrada" -> vm.recusar(id, texto)
                            "Cancelar autorização" -> vm.cancelar(id, texto)
                            else -> vm.registrarSaida(id)
                        }
                        acao = null
                    }, modifier = Modifier.mao(texto.isNotBlank() || operacao == "Registrar saída" || operacao == "Cancelar autorização")) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { acao = null }, modifier = Modifier.mao()) { Text("Voltar") } }
        )
    }
    vm.mensagem?.let { MensagemDialogo("Aviso", it, vm::dispensarMensagem) }
}
