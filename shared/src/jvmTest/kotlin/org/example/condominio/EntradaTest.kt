package org.example.condominio

import androidx.compose.ui.text.AnnotatedString
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.di.AppContainer
import org.example.condominio.presentation.components.MascaraCpf
import org.example.condominio.presentation.components.MascaraTelefone
import org.example.condominio.presentation.viewmodel.AuthViewModel

class EntradaTest {

    private lateinit var servidor: HttpServer
    private lateinit var app: AppContainer
    private lateinit var vm: AuthViewModel
    private val pedidos = CopyOnWriteArrayList<String>()
    private val autorizacoes = CopyOnWriteArrayList<String?>()
    private var enderecoAnterior = ""

    @Volatile private var cadastro: Pair<Int, String> = 201 to "Usuário cadastrado com sucesso"
    @Volatile private var login: Pair<Int, String> = 200 to token("pessoa@example.test")

    private fun token(email: String): String {
        val corpo = """{"sub":"$email","email":"$email","roles":["ROLE_MORADOR"]}"""
        return "cabecalho." + Base64.getUrlEncoder().withoutPadding().encodeToString(corpo.encodeToByteArray()) + ".assinatura"
    }

    @BeforeTest
    fun subir() {
        servidor = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        servidor.createContext("/") { troca ->
            val caminho = troca.requestURI.path
            pedidos.add(caminho)
            autorizacoes.add(troca.requestHeaders.getFirst("Authorization"))
            val (codigo, corpo) = if (caminho == "/auth/register") cadastro else login
            val bytes = corpo.encodeToByteArray()
            troca.responseHeaders.add("Content-Type", if (corpo.startsWith("{")) "application/json" else "text/plain")
            troca.sendResponseHeaders(codigo, bytes.size.toLong())
            troca.responseBody.use { it.write(bytes) }
        }
        servidor.start()
        enderecoAnterior = ApiConfig.baseUrl
        ApiConfig.baseUrl = "http://127.0.0.1:${servidor.address.port}"
        app = AppContainer()
        vm = AuthViewModel(app.autenticacao, app.sessao)
    }

    @AfterTest
    fun descer() {
        ApiConfig.baseUrl = enderecoAnterior
        servidor.stop(0)
    }

    private fun esperar(condicao: () -> Boolean) = runBlocking { withTimeout(10_000) { while (!condicao()) delay(20) } }

    private fun preencher() {
        vm.nome = "Pessoa de Exemplo"
        vm.cpf = "00000000000"
        vm.emailRegistro = "pessoa@example.test"
        vm.senhaRegistro = "segredo-1"
        vm.confirmarSenha = "segredo-1"
    }

    @Test
    fun cadastroApontaCadaCampoSemChamarOServidor() {
        vm.emailRegistro = "sem-arroba"
        vm.senhaRegistro = "123"
        vm.confirmarSenha = "456"
        vm.telefone = "119"
        vm.registrar({})
        assertEquals(setOf("nome", "cpf", "email", "senha", "confirmacao", "telefone"), vm.erros.keys)
        assertEquals("As senhas informadas não coincidem.", vm.erros["confirmacao"])
        assertTrue(pedidos.isEmpty())
    }

    @Test
    fun emailRepetidoApareceNoCampo() {
        cadastro = 409 to """{"mensagem":"O e-mail informado já está cadastrado."}"""
        preencher()
        vm.registrar({})
        esperar { !vm.carregando && vm.mensagem != null }
        assertEquals("O e-mail informado já está cadastrado.", vm.erros["email"])
        assertFalse(app.sessao.autenticado)
    }

    @Test
    fun contaCriadaComFalhaNaEntradaLevaAoLogin() {
        login = 503 to """{"mensagem":"Não foi possível acessar o banco de dados. Tente novamente em instantes."}"""
        preencher()
        var levouAoLogin = false
        vm.registrar({}, { levouAoLogin = true })
        esperar { levouAoLogin }
        assertTrue(vm.aviso.orEmpty().startsWith("Conta criada."), vm.aviso)
        assertTrue(vm.aviso.orEmpty().contains("banco de dados"), vm.aviso)
        assertEquals("pessoa@example.test", vm.emailLogin)
        assertFalse(app.sessao.autenticado)
    }

    @Test
    fun respostaPadraoDoServidorNaoVaiParaATela() {
        login = 400 to """{"timestamp":"2026-12-03T00:00:00Z","status":400,"error":"Bad Request","path":"/auth/login"}"""
        vm.emailLogin = "pessoa@example.test"
        vm.senhaLogin = "x"
        vm.entrar {}
        esperar { vm.mensagem != null }
        assertEquals("Dados inválidos. Revise os campos informados.", vm.mensagem)
    }

    @Test
    fun entradaNaoEnviaTokenAnteriorENaoFalaEmSessaoExpirada() {
        app.sessao.iniciar(token("anterior@example.test"))
        login = 401 to ""
        vm.emailLogin = "pessoa@example.test"
        vm.senhaLogin = "errada"
        vm.entrar {}
        esperar { vm.mensagem != null }
        assertNull(autorizacoes.single())
        assertEquals("E-mail ou senha incorretos.", vm.mensagem)
        assertTrue(app.sessao.autenticado, "uma recusa de login não encerra a sessão atual")
    }

    @Test
    fun mascarasMantemOCursorNoLugar() {
        for ((mascara, digitos, esperado) in listOf(
            Triple(MascaraCpf, "12345678901", "123.456.789-01"),
            Triple(MascaraTelefone, "11988887777", "(11) 98888-7777"),
            Triple(MascaraTelefone, "1133334444", "(11) 3333-4444")
        )) {
            val resultado = mascara.filter(AnnotatedString(digitos))
            assertEquals(esperado, resultado.text.text)
            for (posicao in 0..digitos.length) {
                val na = resultado.offsetMapping.originalToTransformed(posicao)
                assertTrue(na in 0..esperado.length)
                assertEquals(posicao, resultado.offsetMapping.transformedToOriginal(na), "$esperado em $posicao")
            }
            for (posicao in 0..esperado.length) {
                assertTrue(resultado.offsetMapping.transformedToOriginal(posicao) in 0..digitos.length)
            }
        }
    }
}
