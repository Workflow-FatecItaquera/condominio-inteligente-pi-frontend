package org.example.condominio.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.viewmodel.*
import org.example.condominio.presentation.screens.areacomum.AreaComumFormularioScreen
import org.example.condominio.presentation.screens.reserva.ReservaFormularioScreen
import org.example.condominio.presentation.screens.visitante.VisitanteFormularioScreen
import org.example.condominio.presentation.screens.encomenda.EncomendaFormularioScreen
import org.example.condominio.presentation.screens.ocorrencia.OcorrenciaFormularioScreen
import org.example.condominio.presentation.screens.cobranca.CobrancaFormularioScreen
import org.example.condominio.presentation.screens.pagamento.PagamentoFormularioScreen
import org.example.condominio.presentation.screens.despesa.DespesaFormularioScreen
import org.example.condominio.presentation.screens.usuario.UsuarioFormularioScreen
import org.example.condominio.presentation.screens.apartamento.ApartamentoFormularioScreen
import org.example.condominio.presentation.screens.condominio.CondominioFormularioScreen

@Composable
fun FormularioModulo(d: Destino, voltar: () -> Unit, salvo: () -> Unit) {
    val cat = LocalCatalogo.current
    val s = d.servico ?: return
    val item = cat.item(s,d.id)
    if (d.id != null && item == null) {
        Pagina { Cabecalho(cat[s].erro ?: if (cat[s].carregando) "Carregando…" else "Registro indisponível"); BotaoSecundario("Voltar", voltar) }
        return
    }
    when (s) {
        AREAS -> {
            val vm = viewModel { AreaComumViewModel(cat.app.areasComuns).apply {
                if (item is AreaComum) editar(item) else {
                    novo()
                }
            } }
            AreaComumFormularioScreen(vm, voltar, salvo)
        }
        RESERVAS -> {
            val vm = viewModel { ReservaViewModel(cat.app.reservas).apply {
                if (item is Reserva) editar(item) else {
                    novo()
                    d.areaId?.let { areaComumId = it.toString() }
                    inicio = d.inicio.orEmpty()
                    fim = d.fim.orEmpty()
                    usuarioId = cat.eu?.id?.toString().orEmpty()
                }
            } }
            ReservaFormularioScreen(vm, voltar, salvo)
        }
        VISITANTES -> {
            val vm = viewModel { VisitanteViewModel(cat.app.visitantes).apply {
                if (item is Visitante) editar(item) else {
                    novo()
                }
            } }
            VisitanteFormularioScreen(vm, voltar, salvo)
        }
        ENCOMENDAS -> {
            val vm = viewModel { EncomendaViewModel(cat.app.encomendas).apply {
                if (item is Encomenda) editar(item) else {
                    novo()
                    status = "Recebida"
                    recebidaEm = agora().toString()
                }
            } }
            EncomendaFormularioScreen(vm, voltar, salvo)
        }
        OCORRENCIAS -> {
            val vm = viewModel { OcorrenciaViewModel(cat.app.ocorrencias).apply {
                if (item is Ocorrencia) editar(item) else {
                    novo()
                    status = "Aberta"
                }
            } }
            OcorrenciaFormularioScreen(vm, voltar, salvo)
        }
        COBRANCAS -> {
            val vm = viewModel { CobrancaViewModel(cat.app.cobrancas).apply {
                if (item is Cobranca) editar(item) else {
                    novo()
                }
            } }
            CobrancaFormularioScreen(vm, voltar, salvo)
        }
        PAGAMENTOS -> {
            val vm = viewModel { PagamentoViewModel(cat.app.pagamentos).apply {
                if (item is Pagamento) editar(item) else {
                    novo()
                    confirmadoPorId = cat.eu?.id?.toString().orEmpty()
                }
            } }
            PagamentoFormularioScreen(vm, voltar, salvo)
        }
        DESPESAS -> {
            val vm = viewModel { DespesaViewModel(cat.app.despesas).apply {
                if (item is Despesa) editar(item) else {
                    novo()
                }
            } }
            DespesaFormularioScreen(vm, voltar, salvo)
        }
        USUARIOS -> {
            val vm = viewModel { UsuarioViewModel(cat.app.usuarios).apply {
                if (item is Usuario) editar(item) else {
                    novo()
                }
            } }
            UsuarioFormularioScreen(vm, voltar, salvo)
        }
        APARTAMENTOS -> {
            val vm = viewModel { ApartamentoViewModel(cat.app.apartamentos).apply {
                if (item is Apartamento) editar(item) else {
                    novo()
                }
            } }
            ApartamentoFormularioScreen(vm, voltar, salvo)
        }
        CONDOMINIOS -> {
            val vm = viewModel { CondominioViewModel(cat.app.condominios).apply {
                if (item is Condominio) editar(item) else {
                    novo()
                }
            } }
            CondominioFormularioScreen(vm, voltar, salvo)
        }
    }
}
