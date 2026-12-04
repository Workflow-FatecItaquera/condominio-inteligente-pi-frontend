package org.example.condominio

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.di.AppContainer
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.PortariaViewModel

class PortariaViewModelTest {

    private lateinit var servidor: HttpServer
    private val pedidos = CopyOnWriteArrayList<String>()
    private var enderecoAnterior = ""

    @Volatile private var fora = false
    @Volatile private var respostaDoComando = 201
    @Volatile private var esperadas = "[]"

    private val dispositivo =
        """{"id":1,"deviceId":"condominio-esp32-01","nome":"Portão","statusAtivacao":"ATIVADO","conectividade":"DESCONHECIDA"}"""

    private fun responder(caminho: String, metodo: String): Pair<Int, String> = when {
        fora -> 500 to "{}"
        caminho.endsWith("/dispositivos") -> 200 to "[$dispositivo]"
        caminho.endsWith("/status") ->
            200 to """{"dispositivo":$dispositivo,"modoTransporte":"MQTT","podeSolicitarAbertura":true}"""
        caminho.endsWith("/eventos") -> 200 to """{"content":[],"total":0}"""
        caminho.endsWith("/comandos") && metodo == "POST" ->
            if (respostaDoComando == 201) 201 to """{"id":9,"status":"ENVIADO","simulado":false,"mensagem":"Entregue ao broker."}"""
            else respostaDoComando to """{"id":9,"status":"FALHOU","mensagem":"Motivo informado pelo servidor."}"""
        caminho.endsWith("/comandos") -> 200 to """{"content":[],"total":0}"""
        caminho.endsWith("/visitas/esperadas") -> 200 to esperadas
        caminho.endsWith("/visitas/7/autorizar") -> {
            esperadas = esperadas.replace("AUTORIZADA", "LIBERADA_PELA_PORTARIA")
            200 to """{"id":7,"nome":"Ana","status":"LIBERADA_PELA_PORTARIA"}"""
        }
        else -> 404 to "{}"
    }

    @BeforeTest
    fun subir() {
        servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/") { troca ->
            val caminho = troca.requestURI.path
            pedidos.add(troca.requestMethod + " " + caminho)
            val (codigo, corpo) = responder(caminho, troca.requestMethod)
            val bytes = corpo.encodeToByteArray()
            troca.responseHeaders.add("Content-Type", "application/json")
            troca.sendResponseHeaders(codigo, bytes.size.toLong())
            troca.responseBody.use { it.write(bytes) }
        }
        servidor.start()
        enderecoAnterior = ApiConfig.baseUrl
        ApiConfig.baseUrl = "http://127.0.0.1:${servidor.address.port}"
    }

    @AfterTest
    fun parar() {
        servidor.stop(0)
        ApiConfig.baseUrl = enderecoAnterior
    }

    private fun modelo(condominio: Long = 1, intervalo: Long = 40): PortariaViewModel {
        val app = AppContainer()
        return PortariaViewModel(
            RepositorioRemotoDispositivo(app.api) { condominio },
            RepositorioRemotoVisita(app.api) { condominio },
            intervalo
        )
    }

    private suspend fun esperar(condicao: () -> Boolean) = withTimeout(10_000) { while (!condicao()) delay(20) }

    @Test
    fun atualizacaoPeriodicaParaQuandoCanceladaEFicaNoProprioCondominio() = runBlocking<Unit> {
        val vm = modelo(condominio = 42)
        val acompanhamento = launch { vm.acompanhar() }
        esperar { pedidos.count { it.endsWith("/condominios/42/dispositivos") } >= 3 }
        acompanhamento.cancel()
        acompanhamento.join()
        delay(150)
        val total = pedidos.size
        delay(300)
        assertEquals(total, pedidos.size)
        assertTrue(pedidos.all { "/api/condominios/42/" in it }, pedidos.toString())
        assertEquals(1L, vm.estado.selecionadoId)
    }

    @Test
    fun falhaDeAtualizacaoMantemOsDadosEAvisa() = runBlocking<Unit> {
        val vm = modelo()
        vm.atualizarTudo()
        assertNull(vm.estado.falhaDeAtualizacao)
        fora = true
        vm.atualizarTudo()
        assertNotNull(vm.estado.falhaDeAtualizacao)
        assertEquals(1, vm.estado.dispositivos.valorOuNull?.size)
        assertIs<Carga.Falha>(vm.estado.disponibilidade)
    }

    @Test
    fun semServidorAPrimeiraCargaMostraFalha() = runBlocking<Unit> {
        fora = true
        val vm = modelo()
        vm.atualizarTudo()
        assertIs<Carga.Falha>(vm.estado.dispositivos)
        assertIs<Carga.Falha>(vm.estado.visitantes)
    }

    @Test
    fun comparacaoVisualSoEscolheOQueAparecaESaiQuandoAVisitaTermina() = runBlocking<Unit> {
        fun visita(status: String) =
            """[{"id":7,"nome":"Ana","unidade":"A 101","autorizadoPor":"Morador","inicioPrevisto":"2026-12-03T17:00:00Z","fimPrevisto":"2026-12-04T17:00:00Z","status":"$status"}]"""
        esperadas = visita("AUTORIZADA")
        val vm = modelo()
        vm.atualizarTudo()
        assertNull(vm.estado.visitaEmConferencia)
        vm.conferir(7)
        vm.atualizarTudo()
        assertEquals(7L, vm.estado.visitaEmConferencia)
        assertNull(vm.estado.visitaDaAbertura)
        assertEquals(ComandoAbertura.Ocioso, vm.estado.comando)
        assertTrue(pedidos.all { it.startsWith("GET ") }, pedidos.toString())
        esperadas = visita("FINALIZADA")
        vm.atualizarTudo()
        assertNull(vm.estado.visitaEmConferencia)
    }

    @Test
    fun autorizacaoDoPorteiroEGravadaNoServidorAntesDeAcompanharOAcionamento() = runBlocking<Unit> {
        esperadas = """[{"id":7,"nome":"Ana","unidade":"A 101","status":"AUTORIZADA"}]"""
        val vm = modelo()
        vm.atualizarTudo()
        vm.autorizar(7)
        esperar { !vm.estado.registrandoVisita }
        assertTrue("POST /api/condominios/1/visitas/7/autorizar" in pedidos, pedidos.toString())
        assertEquals("LIBERADA_PELA_PORTARIA", vm.estado.visitantes.valorOuNull?.single()?.status)
        assertEquals(7L, vm.estado.visitaDaAbertura)
    }

    @Test
    fun resultadoDoComandoSegueARespostaDoServidor() = runBlocking<Unit> {
        val vm = modelo()
        vm.atualizarTudo()
        suspend fun pedir(): ComandoAbertura {
            vm.solicitarAbertura(1)
            esperar { vm.estado.comando !is ComandoAbertura.Enviando }
            return vm.estado.comando
        }
        assertIs<ComandoAbertura.Enviado>(pedir())
        respostaDoComando = 502
        assertEquals("Motivo informado pelo servidor.", assertIs<ComandoAbertura.Falhou>(pedir()).detalhe)
        respostaDoComando = 503
        assertEquals("Envio de comandos indisponível", assertIs<ComandoAbertura.Falhou>(pedir()).titulo)
        servidor.stop(0)
        assertIs<ComandoAbertura.SemResposta>(pedir())
    }
}
