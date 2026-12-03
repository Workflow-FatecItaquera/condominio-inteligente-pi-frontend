package org.example.condominio

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.session.Papel
import org.example.condominio.di.AppContainer
import org.example.condominio.presentation.imagem.ImagemSelecionada
import org.example.condominio.presentation.imagem.ResultadoSelecao
import org.example.condominio.presentation.viewmodel.VisitanteViewModel

/** Cliente das fotografias diante de um servidor falso em 127.0.0.1. */
class FotografiasTest {

    private class Pedido(val linha: String, val autorizacao: String?, val tipo: String?, val corpo: String)

    private lateinit var servidor: HttpServer
    private val pedidos = CopyOnWriteArrayList<Pedido>()
    private var enderecoAnterior = ""
    private val bytes = byteArrayOf(1, 2, 3, 4)

    @Volatile private var envioFalha = false

    private val token = "a.eyJzdWIiOiJ4QHkuY29tIiwicm9sZXMiOlsiUk9MRV9QT1JUQVJJQSJdfQ.c"
    private val visitante = """{"id":5,"nome":"Pessoa","documento":"12345","podeEditar":true}"""

    @BeforeTest
    fun subir() {
        servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/") { troca ->
            val metodo = troca.requestMethod
            val caminho = troca.requestURI.path
            pedidos.add(Pedido("$metodo $caminho", troca.requestHeaders.getFirst("Authorization"),
                troca.requestHeaders.getFirst("Content-Type"), troca.requestBody.readBytes().decodeToString()))
            var tipo = "application/json"
            val (codigo, corpo) = when {
                caminho.endsWith("/foto") && metodo == "GET" -> { tipo = "image/png"; 200 to bytes }
                caminho.endsWith("/foto") && envioFalha -> 500 to """{"mensagem":"Falha simulada."}""".encodeToByteArray()
                caminho.endsWith("/foto") -> 201 to "{}".encodeToByteArray()
                metodo == "POST" -> 201 to visitante.encodeToByteArray()
                else -> 200 to visitante.encodeToByteArray()
            }
            troca.responseHeaders.add("Content-Type", tipo)
            troca.sendResponseHeaders(codigo, corpo.size.toLong())
            troca.responseBody.use { it.write(corpo) }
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

    private fun aplicativo() = AppContainer().apply {
        sessao.iniciar(token)
        sessao.usarCondominio(1, listOf(Papel.PORTARIA))
    }

    @Test
    fun downloadLevaOTokenEAMemoriaNaoSobreviveATrocaDeContexto() = runBlocking<Unit> {
        val app = aplicativo()
        val referencia = "/api/condominios/1/visitantes/5/foto#v1"
        assertContentEquals(bytes, app.imagens.baixar(referencia))
        app.imagens.baixar(referencia)
        assertEquals(1, pedidos.size)
        assertEquals("Bearer $token", pedidos.single().autorizacao)
        assertEquals("GET /api/condominios/1/visitantes/5/foto", pedidos.single().linha)
        // Versão nova: outra busca.
        app.imagens.baixar("/api/condominios/1/visitantes/5/foto#v2")
        assertEquals(2, pedidos.size)

        app.sessao.usarCondominio(2, listOf(Papel.PORTARIA))
        app.imagens.conferirContexto()
        assertEquals(0, app.imagens.quantidadeGuardada)
        app.imagens.baixar(referencia)
        assertEquals(3, pedidos.size)

        app.sessao.encerrar()
        app.imagens.conferirContexto()
        assertEquals(0, app.imagens.quantidadeGuardada)
    }

    @Test
    fun enderecoDeForaDaApiNaoRecebeOToken() = runBlocking<Unit> {
        val app = aplicativo()
        assertFailsWith<ApiException> { app.imagens.baixar("https://exemplo.invalid/foto.jpg") }
        assertTrue(pedidos.isEmpty())
    }

    @Test
    fun falhaSoNaFotografiaMantemOCadastroEPermiteRepetir() = runBlocking<Unit> {
        val app = aplicativo()
        val vm = VisitanteViewModel(app.visitantes, app.imagens)
        var concluido = 0
        vm.novo()
        vm.nome = "Pessoa"
        vm.documento = "12345"
        vm.fotografia.escolher(ResultadoSelecao.Selecionada(ImagemSelecionada("rosto.png", "image/png", "PNG-ficticio".encodeToByteArray())))
        envioFalha = true
        suspend fun gravar() {
            vm.dispensarMensagem()
            val antes = concluido
            vm.gravar { concluido++ }
            // A gravação roda em outra thread: espera o sucesso ou a mensagem de falha.
            withTimeout(10_000) { while (vm.carregando || (concluido == antes && vm.mensagem == null)) delay(20) }
        }
        gravar()
        assertEquals(0, concluido)
        assertEquals(5L, vm.idEmEdicao)
        val aviso = assertNotNull(vm.mensagem)
        assertTrue("cadastrado, mas a fotografia não foi gravada" in aviso, aviso)
        assertNotNull(vm.fotografia.selecionada)

        envioFalha = false
        gravar()
        assertEquals(1, concluido)
        assertNull(vm.fotografia.selecionada)
        val caminho = "/api/condominios/1/visitantes"
        assertEquals(1, pedidos.count { it.linha == "POST $caminho" })
        assertEquals(1, pedidos.count { it.linha == "PUT $caminho/5" })
        val envio = pedidos.last { it.linha == "POST $caminho/5/foto" }
        assertTrue(envio.tipo.orEmpty().startsWith("multipart/form-data"))
        assertTrue("name=arquivo" in envio.corpo.replace("\"", ""), envio.corpo)
    }
}
