package org.example.condominio.presentation.config

import androidx.compose.runtime.*
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.session.Papel
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.config.Servico.*

data class Colecao(val itens: List<Entidade> = emptyList(), val carregando: Boolean = true, val erro: String? = null)

class Catalogo(val app: AppContainer, val papel: Papel) {
    val servicos = Servico.entries.filter { it.acesso(papel).consultar }
    private val colecoes = mutableStateMapOf<Servico, Colecao>()
    private val versoes = mutableMapOf<Servico, Int>()

    operator fun get(s: Servico) = colecoes[s] ?: Colecao()
    fun item(s: Servico, id: Long?) = this[s].itens.firstOrNull { it.id == id }
    val eu get() = this[USUARIOS].itens.filterIsInstance<Usuario>().firstOrNull {
        it.email.equals(app.sessao.conta?.email, ignoreCase = true)
    }

    suspend fun carregarTudo() = coroutineScope { servicos.forEach { launch { carregar(it) } } }

    suspend fun carregar(s: Servico) {
        if (s !in servicos) return
        val versao = (versoes[s] ?: 0) + 1
        versoes[s] = versao
        colecoes[s] = this[s].copy(carregando = true, erro = null)
        val resultado = try {
            val itens = when (s) {
                AREAS -> app.areasComuns.listar()
                RESERVAS -> app.reservas.listar()
                VISITANTES -> app.visitantes.listar()
                ENCOMENDAS -> app.encomendas.listar()
                OCORRENCIAS -> app.ocorrencias.listar()
                COBRANCAS -> app.cobrancas.listar()
                PAGAMENTOS -> app.pagamentos.listar()
                DESPESAS -> app.despesas.listar()
                USUARIOS -> app.usuarios.listar()
                APARTAMENTOS -> app.apartamentos.listar()
                CONDOMINIOS -> app.condominios.listar()
            }
            Colecao(itens, false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            this[s].copy(carregando = false, erro = e.mensagemAmigavel())
        }
        if (versoes[s] == versao) colecoes[s] = resultado
    }

    suspend fun excluir(s: Servico, id: Long) {
        require(s.acesso(papel).excluir)
        when (s) {
            AREAS -> app.areasComuns.excluir(id)
            RESERVAS -> app.reservas.excluir(id)
            VISITANTES -> app.visitantes.excluir(id)
            ENCOMENDAS -> app.encomendas.excluir(id)
            OCORRENCIAS -> app.ocorrencias.excluir(id)
            COBRANCAS -> app.cobrancas.excluir(id)
            PAGAMENTOS -> app.pagamentos.excluir(id)
            DESPESAS -> app.despesas.excluir(id)
            USUARIOS -> app.usuarios.excluir(id)
            APARTAMENTOS -> app.apartamentos.excluir(id)
            CONDOMINIOS -> app.condominios.excluir(id)
        }
        carregar(s)
    }
}

val LocalCatalogo = staticCompositionLocalOf<Catalogo> { error("Entre para acessar os serviços.") }
