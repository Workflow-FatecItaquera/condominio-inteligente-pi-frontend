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
import org.example.condominio.domain.model.*
import org.example.condominio.navigation.agora
import kotlinx.datetime.*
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

    private fun Portal.cadastro(modulo: String): (suspend () -> Any)? = when (modulo) {
        "usuarios" -> ({ app.usuarios.listar() })
        "condominios" -> ({ app.condominios.listar() })
        "apartamentos" -> ({ app.apartamentos.listar() })
        "areascomuns" -> ({ app.areasComuns.listar() })
        "reservas" -> ({ app.reservas.listar() })
        "visitantes" -> ({ app.visitantes.listar() })
        "visitas" -> ({ app.visitas.listar() })
        "encomendas" -> ({ app.encomendas.listar() })
        "ocorrencias" -> ({ app.ocorrencias.listar() })
        "cobrancas" -> ({ app.cobrancas.listar() })
        "pagamentos" -> ({ app.pagamentos.listar() })
        "despesas" -> ({ app.despesas.listar() })
        else -> null
    }

    /** Toda lista que o menu oferece precisa abrir, e o primeiro item precisa ter detalhe. */
    private suspend fun Portal.percorrerMenu() {
        for (modulo in modulos()) {
            // Cadastros com telas próprias usam o repositório de cada entidade.
            val repositorio = cadastro(modulo)
            if (repositorio != null) { repositorio(); continue }
            val primeiro = listar(modulo).firstOrNull() ?: continue
            val detalhe = get(rota(modulo) + "/" + primeiro.texto("id")).jsonObject
            assertTrue(detalhe.texto("tituloExibicao").isNotBlank(), modulo)
        }
        get("/api/indicadores" + filtro())
        get("/api/notificacoes?pagina=0")
        get("/api/aprovacoes" + filtro())
    }

    @Test
    fun moradorAutorizaVisitaEPortariaRegistraEntradaESaida() = runBlocking {
        if (url == null || senha == null) return@runBlocking
        ApiConfig.baseUrl = url
        val morador = entrar("morador@lumen.test")
        assertTrue(morador.modulos().containsAll(listOf("visitantes", "visitas")))
        val unidade = morador.me.lista("vinculos")
            .first { it.texto("status") == "Aprovado" && it.id("condominioId") == morador.app.sessao.condominio }
            .id("apartamentoId")!!

        val documento = "E2E${Random.nextInt(100_000, 999_999)}"
        morador.app.visitantes.criar(VisitanteDados("Visita de teste", documento))
        val visitante = morador.app.visitantes.listar().single { it.documento == documento }
        assertTrue(visitante.podeEditar)
        val id = visitante.id!!
        morador.app.visitantes.atualizar(id, VisitanteDados("Visita atualizada", documento, "11999990000"))
        assertEquals("Visita atualizada", morador.app.visitantes.buscarPorId(id).nome)
        val visita = morador.app.visitas.autorizar(NovaVisita(id, unidade))
        val codigo = assertNotNull(visita.codigo)

        val porteiro = entrar("porteiro@lumen.test")
        assertEquals(morador.app.sessao.condominio, porteiro.app.sessao.condominio)
        assertTrue(porteiro.app.visitas.esperadas("").any { it.id == visita.id })
        assertNull(porteiro.app.visitas.listar().first { it.id == visita.id }.codigo)
        assertEquals("ENTRADA_REGISTRADA", porteiro.app.visitas.validarCodigo(codigo).status)
        assertEquals("FINALIZADA", porteiro.app.visitas.registrarSaida(visita.id!!).status)

        val segunda = morador.app.visitas.autorizar(NovaVisita(id, unidade))
        assertEquals("CANCELADA", morador.app.visitas.cancelar(segunda.id!!, "Reagendada").status)
        morador.app.visitantes.excluir(id)
        assertTrue(morador.app.visitantes.listar().none { it.id == id })

        assertTrue(entrar("admin@condominio.com").modulos().none { it == "visitantes" || it == "visitas" })
    }

    /** Cria pelo repositório, confere a listagem, altera e exclui: o mesmo caminho dos ViewModels. */
    private suspend fun <T : Entidade> ciclo(
        nome: String, listar: suspend () -> List<T>, criar: suspend () -> Unit,
        alterar: suspend (T) -> Unit, excluir: suspend (Long) -> Unit, excluirPor: suspend () -> Unit = {}
    ) {
        val antes = listar().map { it.id }.toSet()
        criar()
        val novo = listar().single { it.id !in antes }
        alterar(novo)
        assertTrue(listar().any { it.id == novo.id }, nome)
        excluirPor()
        excluir(novo.id!!)
        assertTrue(listar().none { it.id == novo.id }, nome)
    }

    @Test
    fun sindicoPortariaEAdministradorOperamOsCadastrosPeloAplicativo() = runBlocking {
        if (url == null || senha == null) return@runBlocking
        ApiConfig.baseUrl = url
        val sindico = entrar("sindico@lumen.test")
        sindico.usarCondominio(sindico.idDoCondominio("Residencial Aurora"))
        sindico.estabilizar()
        val app = sindico.app
        val cid = app.sessao.condominio!!
        val sufixo = Random.nextInt(1000, 9000)
        val hoje = agora().date

        ciclo("apartamentos", app.apartamentos::listar,
            { app.apartamentos.criar(Apartamento(condominioId = cid, bloco = "Z", numero = sufixo, andar = "9", interfone = "9")) },
            { app.apartamentos.atualizar(it.id!!, it.copy(andar = "10")) }, app.apartamentos::excluir)
        ciclo("areas", app.areasComuns::listar,
            { app.areasComuns.criar(AreaComum(condominioId = cid, nome = "Quadra $sufixo", tipo = "Esporte", capacidade = 10)) },
            { app.areasComuns.atualizar(it.id!!, it.copy(capacidade = 12)) }, app.areasComuns::excluir)
        val area = app.areasComuns.listar().first()
        val inicio = LocalDateTime(hoje.plus(Random.nextInt(60, 900), DateTimeUnit.DAY), LocalTime(10, 0))
        val fim = LocalDateTime(inicio.date, LocalTime(12, 0))
        ciclo("reservas", app.reservas::listar,
            { app.reservas.criar(Reserva(usuarioId = sindico.me.id()!!, areaComumId = area.id!!, inicio = inicio, fim = fim, motivo = "Reunião")) },
            { app.reservas.atualizar(it.id!!, it.copy(motivo = "Assembleia")) }, app.reservas::excluir)
        ciclo("ocorrencias", app.ocorrencias::listar,
            { app.ocorrencias.criar(Ocorrencia(condominioId = cid, categoria = "Limpeza", descricao = "Corredor precisa de limpeza", status = "Aberta")) },
            { app.ocorrencias.atualizar(it.id!!, it.copy(status = "Em andamento")) }, app.ocorrencias::excluir)
        val unidade = app.apartamentos.listar().first()
        ciclo("cobrancas", app.cobrancas::listar,
            { app.cobrancas.criar(Cobranca(apartamentoId = unidade.id!!, competencia = "2026-12", descricao = "Taxa", valor = 100.0, vencimento = hoje)) },
            { app.cobrancas.atualizar(it.id!!, it.copy(valor = 110.0)) }, app.cobrancas::excluir)
        app.cobrancas.criar(Cobranca(apartamentoId = unidade.id!!, competencia = "2026-12", descricao = "Origem", valor = 50.0, vencimento = hoje))
        val cobranca = app.cobrancas.listar().maxBy { it.id!! }
        ciclo("pagamentos", app.pagamentos::listar,
            { app.pagamentos.criar(Pagamento(cobrancaId = cobranca.id!!, valor = 50.0, dataPagamento = hoje, formaPagamento = "PIX", confirmadoPorId = sindico.me.id()!!)) },
            { app.pagamentos.atualizar(it.id!!, it.copy(formaPagamento = "Boleto")) }, app.pagamentos::excluir)
        ciclo("despesas", app.despesas::listar,
            { app.despesas.criar(Despesa(condominioId = cid, descricao = "Material", categoria = "Limpeza", valor = 30.0, vencimento = hoje)) },
            { app.despesas.atualizar(it.id!!, it.copy(valor = 35.0)) }, app.despesas::excluir)
        assertTrue(app.apartamentos.listar().all { it.condominioId == cid })

        val porteiro = entrar("porteiro@lumen.test")
        val admin = entrar("admin@condominio.com")
        val recebida = LocalDateTime(hoje.minus(1, DateTimeUnit.DAY), LocalTime(9, 0))
        // A portaria registra e corrige; a exclusão é da plataforma.
        val antes = porteiro.app.encomendas.listar().map { it.id }.toSet()
        porteiro.app.encomendas.criar(Encomenda(apartamentoId = porteiro.app.apartamentos.listar().first().id!!, codigo = "E$sufixo", descricao = "Caixa", recebidaEm = recebida, status = "Na portaria"))
        val encomenda = porteiro.app.encomendas.listar().single { it.id !in antes }
        porteiro.app.encomendas.atualizar(encomenda.id!!, encomenda.copy(descricao = "Caixa grande"))
        admin.app.encomendas.excluir(encomenda.id!!)
        assertTrue(porteiro.app.encomendas.listar().none { it.id == encomenda.id })

        val novoCondominio = Condominio(nome = "E2E $sufixo", rua = "Rua", numero = 1, bairro = "Centro", cidade = "SP", cnpj = "9900000000$sufixo", uf = "SP")
        ciclo("condominios", admin.app.condominios::listar, { admin.app.condominios.criar(novoCondominio) },
            { admin.app.condominios.atualizar(it.id!!, it.copy(nome = "E2E editado $sufixo")) }, admin.app.condominios::excluir)
        ciclo("usuarios", admin.app.usuarios::listar,
            { admin.app.usuarios.criar(Usuario(nome = "Conta E2E", cpf = "6100000$sufixo", email = "crud.$sufixo@lumen.test", senha = senha)) },
            { admin.app.usuarios.atualizar(it.id!!, it.copy(nome = "Conta E2E editada")) }, admin.app.usuarios::excluir)
    }

    @Test
    fun pedidoDePorteiroNaoConcedeNadaAntesDaAprovacao() = runBlocking {
        if (url == null || senha == null) return@runBlocking
        ApiConfig.baseUrl = url

        val sufixo = Random.nextInt(100_000, 999_999)
        val app = AppContainer()
        app.sessao.iniciar(app.autenticacao.registrar(RegistroRequest("Porteiro Novo $sufixo", "74000$sufixo", "e2e.portaria.$sufixo@lumen.test", senha, null)), "Porteiro Novo")
        val conta = Portal(app).also { it.estabilizar() }
        val aurora = conta.get("/api/primeiro-acesso/condominios?q=Aurora").objetos().single()
        conta.enviar(HttpMethod.Post, "/api/vinculos", mapOf("condominioId" to aurora.texto("id"), "papel" to "PORTARIA"))
        conta.estabilizar()

        // Pedido pendente é só intenção: sem condomínio, sem portaria e sem decidir o próprio pedido.
        assertEquals("Aguardando", conta.me.lista("vinculos").single().texto("status"))
        assertTrue(conta.condominios.isEmpty() && !conta.acessaPortaria)
        assertEquals(setOf("condominios", "vinculos"), conta.modulos())
        assertTrue(conta.get("/api/aprovacoes").objetos().isEmpty())
        val meu = conta.listar("vinculos").single()
        assertFails { conta.enviar(HttpMethod.Post, rota("vinculos") + "/" + meu.texto("id") + "/acoes/aprovar", mapOf("resposta" to "")) }
        assertFails { conta.get("/api/condominios/${aurora.texto("id")}/visitantes") }

        val sindico = entrar("sindico@lumen.test")
        sindico.usarCondominio(sindico.idDoCondominio("Residencial Aurora"))
        sindico.estabilizar()
        sindico.enviar(HttpMethod.Post, rota("vinculos") + "/" + meu.texto("id") + "/acoes/aprovar", mapOf("resposta" to ""))

        conta.estabilizar()
        assertEquals(Papel.PORTARIA, app.sessao.papel)
        assertEquals("Aprovado", conta.me.lista("vinculos").single().texto("status"))
        assertTrue(conta.acessaPortaria)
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
