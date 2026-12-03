package org.example.condominio.presentation.config

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import org.example.condominio.data.session.Papel
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.*
import org.example.condominio.portal.*
import org.example.condominio.presentation.config.Servico.*
import org.example.condominio.presentation.viewmodel.*

data class Colecao(val itens: List<Entidade> = emptyList(), val carregando: Boolean = true, val erro: String? = null)

/**
 * Cadastros que a sessão alcança no condomínio em uso. O menu enviado pelo servidor decide o que
 * aparece e quais ícones são desenhados; cada operação continua autorizada pela API.
 */
class Catalogo(
    val app: AppContainer,
    val papel: Papel,
    private val modelos: Map<Servico, CrudViewModel<out Entidade>>,
    private val portal: Portal
) {
    private fun modulo(s: Servico): JsonObject? = portal.modulo(s.id)

    val servicos get() = Servico.entries.filter { modulo(it) != null }

    fun acesso(s: Servico): Acesso {
        val m = modulo(s) ?: return Acesso(false, false, false, false)
        return Acesso(true, m.texto("criar") == "true", m.texto("editar") == "true", m.texto("excluir") == "true")
    }

    operator fun get(s: Servico): Colecao {
        val vm = modelos.getValue(s)
        return Colecao(vm.itens, vm.carregandoLista, vm.erroLista)
    }

    /** O único ViewModel do CRUD: guarda a listagem e os campos do formulário. */
    @Suppress("UNCHECKED_CAST")
    fun <V : CrudViewModel<out Entidade>> modelo(s: Servico) = modelos.getValue(s) as V

    fun item(s: Servico, id: Long?) = this[s].itens.firstOrNull { it.id == id }

    val euId: Long? get() = portal.me.id()

    val eu get() = this[USUARIOS].itens.filterIsInstance<Usuario>().firstOrNull {
        it.email.equals(app.sessao.conta?.email, ignoreCase = true)
    }

    /** Unidades do condomínio em uso às quais a própria pessoa está vinculada. */
    val minhasUnidades: Set<Long>
        get() = portal.me.lista("vinculos")
            .filter { it.texto("status") == "Aprovado" && it.id("condominioId") == app.sessao.condominio }
            .mapNotNull { it.id("apartamentoId") }.toSet()

    fun podeEditar(s: Servico, item: Entidade) = acesso(s).editar && alteravel(item)

    fun podeExcluir(s: Servico, item: Entidade) = acesso(s).excluir && alteravel(item)

    private fun alteravel(item: Entidade) = when (item) {
        is Visitante -> item.podeEditar
        is Ocorrencia -> item.podeEditar
        is Reserva -> papel != Papel.MORADOR || item.usuarioId == euId
        is Usuario -> papel == Papel.ADMIN || item.id == euId
        else -> true
    }

    suspend fun carregar(s: Servico) {
        if (modulo(s) != null) modelos.getValue(s).recarregar()
    }

    suspend fun carregarCom(s: Servico) = coroutineScope { (listOf(s) + s.dependencias).forEach { launch { carregar(it) } } }

    suspend fun carregarTudo() = coroutineScope { servicos.forEach { launch { carregar(it) } } }

    suspend fun excluir(s: Servico, id: Long) = modelos.getValue(s).excluir(id)
}

private fun criarModelo(s: Servico, app: AppContainer): CrudViewModel<out Entidade> = when (s) {
    AREAS -> AreaComumViewModel(app.areasComuns)
    RESERVAS -> ReservaViewModel(app.reservas)
    VISITANTES -> VisitanteViewModel(app.visitantes, app.imagens)
    VISITAS -> VisitaViewModel(app.visitas)
    ENCOMENDAS -> EncomendaViewModel(app.encomendas)
    OCORRENCIAS -> OcorrenciaViewModel(app.ocorrencias)
    COBRANCAS -> CobrancaViewModel(app.cobrancas)
    PAGAMENTOS -> PagamentoViewModel(app.pagamentos)
    DESPESAS -> DespesaViewModel(app.despesas)
    USUARIOS -> UsuarioViewModel(app.usuarios)
    APARTAMENTOS -> ApartamentoViewModel(app.apartamentos)
    CONDOMINIOS -> CondominioViewModel(app.condominios)
}

/** Os ViewModels são separados por sessão, condomínio e perfil: nada de um contexto aparece em outro. */
@Composable
fun lembrarCatalogo(app: AppContainer, portal: Portal): Catalogo {
    val sessao = app.sessao
    val contexto = "${sessao.token.hashCode()}-${sessao.condominio}-${sessao.papel}"
    val modelos = Servico.entries.associateWith { s ->
        key(s) { viewModel<CrudViewModel<out Entidade>>(key = "$contexto-${s.id}") { criarModelo(s, app) } }
    }
    return remember(contexto) { Catalogo(app, sessao.papel ?: Papel.MORADOR, modelos, portal) }
}

val LocalCatalogo = staticCompositionLocalOf<Catalogo> { error("Entre para acessar os serviços.") }
