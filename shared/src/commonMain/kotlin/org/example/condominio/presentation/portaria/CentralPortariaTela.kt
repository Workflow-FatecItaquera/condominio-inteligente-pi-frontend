package org.example.condominio.presentation.portaria

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.data.session.Papel
import org.example.condominio.navigation.Destino
import org.example.condominio.navigation.PaginaLume
import org.example.condominio.portal.LocalPortal
import org.example.condominio.portal.SeletorCondominioAtivo
import org.example.condominio.portal.texto
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.viewmodel.PortariaViewModel

/** Liga a central ao condomínio em uso. A atualização periódica só existe enquanto esta tela está visível. */
@Composable
fun CentralPortariaTela(ir: (Destino) -> Unit) {
    val portal = LocalPortal.current
    val app = portal.app
    val condominio = app.sessao.condominio
    if (condominio == null || !portal.acessaPortaria) {
        Pagina {
            Cabecalho("Central de portaria", categoria = "Portaria")
            Text("Disponível para a portaria e o síndico de um condomínio verificado.", color = CorTextoSecundario)
        }
        return
    }
    val papeis = portal.papeisEm(portal.condominioAtivo)
    // Um ViewModel por sessão e condomínio, com repositórios presos a ele: nada atravessa a troca.
    val vm = viewModel(key = "portaria-${app.sessao.token.hashCode()}-$condominio") {
        PortariaViewModel(
            RepositorioRemotoDispositivo(app.api) { condominio },
            RepositorioRemotoVisita(app.api) { condominio }
        )
    }
    LaunchedEffect(vm, portal.versao) { vm.acompanhar() }
    CentralPortariaConteudo(
        vm.estado,
        AcoesCentralPortaria(
            selecionar = vm::selecionar,
            atualizar = vm::atualizar,
            renomear = if (Papel.SINDICO in papeis) vm::renomear else null,
            solicitarAbertura = if (Papel.PORTARIA in papeis) vm::solicitarAbertura else null,
            escolherVisitaDaAbertura = vm::escolherVisitaDaAbertura,
            conferir = vm::conferir,
            dispensarComando = vm::dispensarComando,
            carregarMais = vm::carregarMais,
            validarCodigo = vm::validarCodigo,
            registrarEntrada = vm::registrarEntrada,
            registrarSaida = vm::registrarSaida,
            recusar = vm::recusar,
            dispensarAvisoDeVisita = vm::dispensarAvisoDeVisita,
            gerenciarEquipamentos = if (portal.gerenciaEquipamentos) ({ ir(Destino(PaginaLume.EQUIPAMENTOS)) }) else null
        ),
        condominio = portal.condominioAtivo?.texto("nome").orEmpty().takeIf { portal.condominios.size == 1 }.orEmpty(),
        contexto = { if (portal.condominios.size > 1) SeletorCondominioAtivo() }
    )
}
