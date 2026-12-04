package org.example.condominio.navigation

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.components.*
import org.example.condominio.presentation.config.LocalCatalogo
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.presentation.screens.apartamento.ApartamentoFormularioScreen
import org.example.condominio.presentation.screens.areacomum.AreaComumFormularioScreen
import org.example.condominio.presentation.screens.cobranca.CobrancaFormularioScreen
import org.example.condominio.presentation.screens.condominio.CondominioFormularioScreen
import org.example.condominio.presentation.screens.despesa.DespesaFormularioScreen
import org.example.condominio.presentation.screens.encomenda.EncomendaFormularioScreen
import org.example.condominio.presentation.screens.ocorrencia.OcorrenciaFormularioScreen
import org.example.condominio.presentation.screens.pagamento.PagamentoFormularioScreen
import org.example.condominio.presentation.screens.reserva.ReservaFormularioScreen
import org.example.condominio.presentation.screens.usuario.UsuarioFormularioScreen
import org.example.condominio.presentation.screens.visita.VisitaFormularioScreen
import org.example.condominio.presentation.screens.visitante.VisitanteFormularioScreen
import org.example.condominio.presentation.viewmodel.*

/** Segundo nível de navegação: o formulário de um CRUD, de onde se volta para a listagem. */
@Composable
fun FormularioModulo(d: Destino, ir: (Destino) -> Unit, voltar: () -> Unit, salvo: () -> Unit) {
    val cat = LocalCatalogo.current
    val s = d.servico ?: return
    val item = cat.item(s, d.id)
    if (d.id != null && item == null) {
        Pagina { Cabecalho(cat[s].erro ?: if (cat[s].carregando) "Carregando…" else "Registro indisponível"); BotaoSecundario("Voltar", voltar) }
        return
    }
    // Preenche os campos uma única vez: girar a tela não apaga o que foi digitado.
    var preparado by rememberSaveable(d.servicoId, d.id, d.areaId, d.inicio) { mutableStateOf(false) }
    val concluir = { cat.modelo<CrudViewModel<out Entidade>>(s).atualizarLista(); salvo() }
    @Composable
    fun preparar(acao: () -> Unit) {
        LaunchedEffect(d) { if (!preparado) { acao(); preparado = true } }
    }
    when (s) {
        AREAS -> {
            val vm = cat.modelo<AreaComumViewModel>(s)
            preparar { if (item is AreaComum) vm.editar(item) else { vm.novo(); vm.condominioId = cat.app.sessao.condominio?.toString().orEmpty() } }
            AreaComumFormularioScreen(vm, voltar, concluir)
        }
        RESERVAS -> {
            val vm = cat.modelo<ReservaViewModel>(s)
            preparar {
                if (item is Reserva) vm.editar(item) else {
                    vm.novo()
                    d.areaId?.let { vm.areaComumId = it.toString() }
                    vm.inicio = d.inicio.orEmpty().replace('T', ' ')
                    vm.fim = d.fim.orEmpty().replace('T', ' ')
                    vm.usuarioId = cat.euId?.toString().orEmpty()
                }
            }
            ReservaFormularioScreen(vm, voltar, concluir)
        }
        VISITANTES -> {
            val vm = cat.modelo<VisitanteViewModel>(s)
            preparar { if (item is Visitante) vm.editar(item) else vm.novo() }
            VisitanteFormularioScreen(vm, voltar, concluir)
        }
        VISITAS -> {
            val vm = cat.modelo<VisitaViewModel>(s)
            val unidadeUnica = cat.minhasUnidades.singleOrNull()
            preparar {
                vm.novo()
                d.areaId?.let { vm.visitanteId = it.toString() }
                if (cat.papel == Papel.MORADOR) vm.apartamentoId = unidadeUnica?.toString().orEmpty()
            }
            VisitaFormularioScreen(vm, voltar, concluir) { ir(Destino(PaginaLume.FORMULARIO, "visitantes")) }
        }
        ENCOMENDAS -> {
            val vm = cat.modelo<EncomendaViewModel>(s)
            preparar { if (item is Encomenda) vm.editar(item) else { vm.novo(); vm.status = "Na portaria"; vm.recebidaEm = agora().toString().take(16).replace('T', ' ') } }
            EncomendaFormularioScreen(vm, voltar, concluir)
        }
        OCORRENCIAS -> {
            val vm = cat.modelo<OcorrenciaViewModel>(s)
            preparar {
                if (item is Ocorrencia) vm.editar(item) else {
                    vm.novo()
                    vm.status = "Aberta"
                    vm.condominioId = cat.app.sessao.condominio?.toString().orEmpty()
                }
            }
            OcorrenciaFormularioScreen(vm, voltar, concluir)
        }
        COBRANCAS -> {
            val vm = cat.modelo<CobrancaViewModel>(s)
            preparar { if (item is Cobranca) vm.editar(item) else vm.novo() }
            CobrancaFormularioScreen(vm, voltar, concluir)
        }
        PAGAMENTOS -> {
            val vm = cat.modelo<PagamentoViewModel>(s)
            preparar {
                if (item is Pagamento) vm.editar(item) else {
                    vm.novo()
                    vm.confirmadoPorId = cat.euId?.toString().orEmpty()
                    d.areaId?.let { vm.cobrancaId = it.toString() }
                }
            }
            PagamentoFormularioScreen(vm, voltar, concluir)
        }
        DESPESAS -> {
            val vm = cat.modelo<DespesaViewModel>(s)
            preparar { if (item is Despesa) vm.editar(item) else { vm.novo(); vm.condominioId = cat.app.sessao.condominio?.toString().orEmpty() } }
            DespesaFormularioScreen(vm, voltar, concluir)
        }
        USUARIOS -> {
            val vm = cat.modelo<UsuarioViewModel>(s)
            preparar { if (item is Usuario) vm.editar(item) else vm.novo() }
            UsuarioFormularioScreen(vm, voltar, concluir)
        }
        APARTAMENTOS -> {
            val vm = cat.modelo<ApartamentoViewModel>(s)
            preparar { if (item is Apartamento) vm.editar(item) else { vm.novo(); vm.condominioId = cat.app.sessao.condominio?.toString().orEmpty() } }
            ApartamentoFormularioScreen(vm, voltar, concluir)
        }
        CONDOMINIOS -> {
            val vm = cat.modelo<CondominioViewModel>(s)
            preparar { if (item is Condominio) vm.editar(item) else vm.novo() }
            CondominioFormularioScreen(vm, voltar, concluir)
        }
    }
}
