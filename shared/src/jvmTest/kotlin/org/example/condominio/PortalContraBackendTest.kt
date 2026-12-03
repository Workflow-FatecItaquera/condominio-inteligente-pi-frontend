package org.example.condominio

import io.ktor.http.HttpMethod
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.jsonObject
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.RegistroRequest
import org.example.condominio.data.session.Papel
import org.example.condominio.di.AppContainer
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.lista
import org.example.condominio.portal.objetos
import org.example.condominio.portal.rota
import org.example.condominio.portal.texto

/**
 * Usa o cliente e o estado reais do aplicativo contra o backend de desenvolvimento (`bootTestRun`).
 * Só executa quando `LUMEN_E2E_URL` e `LUMEN_E2E_SENHA` estão definidas; sem elas, não faz nada.
 * Use exclusivamente com o H2 de desenvolvimento: o teste cria contas e decide pedidos.
 */
class PortalContraBackendTest {

    private val url = System.getenv("LUMEN_E2E_URL")
    private val senha = System.getenv("LUMEN_E2E_SENHA")

    private suspend fun entrar(email: String): Portal {
        val app = AppContainer()
        app.sessao.iniciar(app.autenticacao.login(email, senha!!))
        return Portal(app).also { it.estabilizar() }
    }

    /** A navegação recria o portal quando condomínio ou papel mudam; carregar de novo não pode alterá-los. */
    private suspend fun Portal.estabilizar() {
        carregar()
        val antes = app.sessao.condominio to app.sessao.papel
        carregar()
        assertEquals(antes, app.sessao.condominio to app.sessao.papel)
    }

    private fun Portal.modulos() = menu.map { it.texto("id") }.toSet()

    private suspend fun Portal.listar(recurso: String) =
        get(rota(recurso) + "?pagina=0&tamanho=100&q=&status=" + filtro("&")).jsonObject.lista("content")

    private fun Portal.idDoCondominio(nome: String) = condominios.first { it.texto("nome") == nome }.id()!!

    /** Toda lista que o menu oferece precisa abrir, e o primeiro item precisa ter detalhe. */
    private suspend fun Portal.percorrerMenu() {
        for (modulo in modulos()) {
            val primeiro = listar(modulo).firstOrNull() ?: continue
            val detalhe = get(rota(modulo) + "/" + primeiro.texto("id")).jsonObject
            assertTrue(detalhe.texto("tituloExibicao").isNotBlank(), modulo)
        }
        get("/api/indicadores" + filtro())
        get("/api/notificacoes?pagina=0")
        get("/api/aprovacoes" + filtro())
    }

    @Test
    fun cadastroLoginPedidoEAprovacao() = runBlocking {
        if (url == null || senha == null) return@runBlocking
        ApiConfig.baseUrl = url

        // Cadastro pela mesma rotina da tela, sem vínculo algum.
        val sufixo = Random.nextInt(100_000, 999_999)
        val email = "e2e.$sufixo@lumen.test"
        val app = AppContainer()
        app.sessao.iniciar(app.autenticacao.registrar(RegistroRequest("Pessoa Nova", "73000$sufixo", email, senha, null)), "Pessoa Nova")
        val nova = Portal(app).also { it.estabilizar() }
        assertEquals(Papel.MORADOR, app.sessao.papel)
        assertNull(app.sessao.condominio)
        assertEquals(setOf("condominios", "vinculos"), nova.modulos())
        nova.percorrerMenu()

        // Primeiro acesso: pesquisa, unidade e pedido.
        val aurora = nova.get("/api/primeiro-acesso/condominios?q=Aurora").objetos().single()
        val unidades = nova.get("/api/primeiro-acesso/condominios/${aurora.texto("id")}/apartamentos").objetos()
        val unidade = unidades.first { it.texto("nome").endsWith("201") }
        nova.enviar(HttpMethod.Post, "/api/vinculos", mapOf("apartamentoId" to unidade.texto("id")))
        nova.estabilizar()
        assertEquals("Aguardando", nova.me.lista("vinculos").single().texto("status"))

        // O síndico decide pela tela de aprovações.
        val sindico = entrar("sindico@lumen.test")
        sindico.usarCondominio(sindico.idDoCondominio("Residencial Aurora"))
        sindico.estabilizar()
        assertEquals(Papel.SINDICO, sindico.app.sessao.papel)
        assertTrue(sindico.modulos().containsAll(listOf("vinculos", "membros", "ocupacoes", "apartamentos")))
        sindico.percorrerMenu()
        val pendencia = sindico.get("/api/aprovacoes" + sindico.filtro()).objetos()
            .first { it.texto("tituloExibicao").startsWith("Pessoa Nova") }
        val detalhe = sindico.get(rota(pendencia.texto("recurso")) + "/" + pendencia.texto("id")).jsonObject
        assertEquals("Aguardando", detalhe.texto("status"))
        sindico.enviar(HttpMethod.Post, rota("vinculos") + "/" + pendencia.texto("id") + "/acoes/aprovar", mapOf("resposta" to ""))

        // O novo morador passa a enxergar apenas o condomínio aprovado.
        nova.estabilizar()
        assertEquals(Papel.MORADOR, app.sessao.papel)
        assertNotNull(app.sessao.condominio)
        assertEquals("Aprovado", nova.me.lista("vinculos").single().texto("status"))
        val minhas = nova.listar("apartamentos")
        assertTrue(minhas.any { it.texto("id") == unidade.texto("id") })
        nova.percorrerMenu()

        // A mesma conta de síndico é apenas moradora no Jardim.
        val noAurora = sindico.listar("membros").map { it.texto("id") }.toSet()
        sindico.usarCondominio(sindico.idDoCondominio("Residencial Jardim"))
        sindico.estabilizar()
        assertEquals(Papel.MORADOR, sindico.app.sessao.papel)
        assertTrue("ocupacoes" !in sindico.modulos() && "membros" !in sindico.modulos())
        assertTrue(sindico.get("/api/aprovacoes" + sindico.filtro()).objetos().isEmpty())

        // Isolamento: a síndica do Jardim não alcança nada do Aurora.
        val jardim = entrar("sindico.jardim@lumen.test")
        jardim.percorrerMenu()
        assertTrue(jardim.listar("membros").none { it.texto("id") in noAurora })
        assertTrue(jardim.listar("apartamentos").none { it.texto("id") == unidade.texto("id") })
        assertFails { jardim.get(rota("apartamentos") + "/" + unidade.texto("id")) }
        assertFails { jardim.get(rota("vinculos") + "/" + pendencia.texto("id")) }

        entrar("porteiro@lumen.test").also {
            assertEquals(Papel.PORTARIA, it.app.sessao.papel)
            it.percorrerMenu()
        }
        entrar("morador@lumen.test").percorrerMenu()
        val admin = entrar("admin@condominio.com")
        assertEquals(Papel.ADMIN, admin.app.sessao.papel)
        assertNull(admin.cond)
        admin.percorrerMenu()
        assertTrue(admin.get("/api/aprovacoes").objetos().any { it.texto("recurso") == "condominios" })
    }
}
