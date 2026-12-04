package org.example.condominio.presentation.portaria

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.Destino
import org.example.condominio.navigation.PaginaLume
import org.example.condominio.portal.LocalPortal
import org.example.condominio.portal.Portal
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.viewmodel.PortariaViewModel

@Composable
private fun modeloDaPortaria(portal: Portal, condominio: Long): PortariaViewModel =
    viewModel(key = "portaria-${portal.app.sessao.token.hashCode()}-$condominio") {
        PortariaViewModel(
            RepositorioRemotoDispositivo(portal.app.api) { condominio },
            RepositorioRemotoVisita(portal.app.api) { condominio }
        )
    }

@Composable
private fun ComPortaria(titulo: String, conteudo: @Composable (Portal, Long) -> Unit) {
    val portal = LocalPortal.current
    val condominio = portal.app.sessao.condominio
    if (condominio == null || !portal.acessaPortaria) Pagina {
        Cabecalho(titulo)
        Text("Disponível para o porteiro e o síndico do condomínio.", color = CorTextoSecundario)
    } else conteudo(portal, condominio)
}

@Composable
fun CentralPortariaTela(ir: (Destino) -> Unit, dispositivoId: Long? = null) = ComPortaria("Controle de acesso") { portal, condominio ->
    val vm = modeloDaPortaria(portal, condominio)
    val papeis = portal.papeisEm(portal.condominioAtivo)
    LaunchedEffect(vm, dispositivoId) { dispositivoId?.let(vm::selecionar) }
    LaunchedEffect(vm, portal.versao) { vm.acompanhar() }
    CentralPortariaConteudo(
        vm.estado,
        AcoesCentralPortaria(
            selecionar = vm::selecionar,
            atualizar = vm::atualizar,
            renomear = if (Papel.SINDICO in papeis) vm::renomear else null,
            solicitarAbertura = if (Papel.PORTARIA in papeis) vm::solicitarAbertura else null,
            conferir = vm::conferir,
            dispensarComando = vm::dispensarComando,
            carregarMais = vm::carregarMais,
            registrarEntrada = vm::registrarEntrada,
            registrarSaida = vm::registrarSaida,
            recusar = vm::recusar,
            operaVisitas = Papel.PORTARIA in papeis,
            autorizar = vm::autorizar,
            dispensarAvisoDeVisita = vm::dispensarAvisoDeVisita,
            abrirDispositivos = { ir(Destino(PaginaLume.DISPOSITIVOS)) }
        )
    )
}

@Composable
fun DispositivosPortariaTela(ir: (Destino) -> Unit) = ComPortaria("Dispositivos") { portal, condominio ->
    val vm = modeloDaPortaria(portal, condominio)
    LaunchedEffect(vm, portal.versao) { vm.acompanhar() }
    Pagina {
        Cabecalho("Dispositivos", "Equipamentos Lume Access deste condomínio e a última movimentação recebida de cada um.")
        vm.estado.falhaDeAtualizacao?.let { Aviso("Falha ao atualizar: $it", TipoAviso.ERRO) }
        ListaDispositivosPortaria(vm.estado.dispositivos, { ir(Destino(PaginaLume.CENTRAL_PORTARIA, id = it)) }, vm::atualizar)
        BotaoSecundario("Atualizar", vm::atualizar, Modifier.widthIn(max = 360.dp))
        BotaoSecundario("Atender visitantes sem equipamento", { ir(Destino(PaginaLume.CENTRAL_PORTARIA)) }, Modifier.widthIn(max = 360.dp))
        if (portal.gerenciaEquipamentos) BotaoSecundario("Gerenciar equipamentos", { ir(Destino(PaginaLume.EQUIPAMENTOS)) }, Modifier.widthIn(max = 360.dp))
    }
}
