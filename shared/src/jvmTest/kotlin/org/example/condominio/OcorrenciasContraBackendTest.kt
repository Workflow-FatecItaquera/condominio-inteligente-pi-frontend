package org.example.condominio

import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import kotlin.test.Test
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
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.Ocorrencia
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.texto
import org.example.condominio.presentation.viewmodel.OcorrenciaViewModel

/**
 * Ocorrências pelo formulário do aplicativo contra o backend de desenvolvimento. Só executa quando
 * `LUMEN_E2E_URL` e `LUMEN_E2E_SENHA` existem.
 */
class OcorrenciasContraBackendTest {

    private val url = System.getenv("LUMEN_E2E_URL")
    private val senha = System.getenv("LUMEN_E2E_SENHA")

    private suspend fun entrar(email: String, condominio: String? = null): Portal {
        ApiConfig.baseUrl = url
        val app = AppContainer()
        app.sessao.iniciar(app.autenticacao.login(email, senha!!))
        val portal = Portal(app)
        portal.carregar()
        if (condominio != null) {
            portal.usarCondominio(portal.condominios.first { it.texto("nome") == condominio }.id()!!)
            portal.carregar()
        }
        return portal
    }

    /** A gravação roda em outra thread: espera o retorno de sucesso ou a mensagem de falha. */
    private suspend fun OcorrenciaViewModel.gravarEEsperar(): Boolean {
        val concluido = AtomicBoolean()
        gravar { concluido.set(true) }
        withTimeout(15_000) { while (!concluido.get() && (mensagem == null || carregando)) delay(50) }
        return concluido.get()
    }

    @Test
    fun relatoNasceRestritoEOsBotoesSeguemOQueOServidorPermite() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val morador = entrar("morador@lumen.test", "Residencial Aurora")
        val porteiro = entrar("porteiro@lumen.test")
        val sindico = entrar("sindico@lumen.test", "Residencial Aurora")
        val texto = "Vazamento na garagem ${Random.nextInt(100_000, 999_999)}"
        suspend fun visto(quem: Portal): Ocorrencia? = quem.app.ocorrencias.listar().singleOrNull { it.descricao == texto }

        val vm = OcorrenciaViewModel(morador.app.ocorrencias)
        vm.novo()
        vm.limparCampos()
        vm.condominioId = morador.app.sessao.condominio.toString()
        vm.categoria = "Manutenção"
        vm.descricao = texto
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())

        val criada = assertNotNull(visto(morador))
        assertEquals("RESTRITA" to "Aberta", criada.visibilidade to criada.status)
        assertTrue(criada.podeEditar && criada.podeExcluir && !criada.podeGerenciar)
        assertNull(visto(porteiro))
        assertTrue(assertNotNull(visto(sindico)).podeGerenciar)
        assertEquals("true", morador.modulo("ocorrencias")?.texto("editar"))

        vm.editar(criada)
        vm.visibilidade = "PORTARIA"
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())
        val naPortaria = assertNotNull(visto(porteiro))
        assertTrue(!naPortaria.podeEditar && !naPortaria.podeExcluir)

        // "Limpar campos" na edição e gravar sem escolher: status e visibilidade continuam os gravados.
        vm.editar(assertNotNull(visto(morador)))
        vm.limparCampos()
        vm.condominioId = morador.app.sessao.condominio.toString()
        vm.categoria = "Limpeza"
        vm.descricao = texto
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())
        assertEquals("PORTARIA" to "Aberta", assertNotNull(visto(morador)).let { it.visibilidade to it.status })

        val id = criada.id!!
        assertEquals(403, assertFailsWith<ApiException> { porteiro.app.ocorrencias.atualizar(id, naPortaria) }.status)
        assertEquals(403, assertFailsWith<ApiException> { porteiro.app.ocorrencias.excluir(id) }.status)

        // O administrador global, sem vínculo, não vê nem tem o serviço no menu.
        val administrador = entrar("admin@condominio.com")
        assertTrue(administrador.app.ocorrencias.listar().isEmpty())
        assertNull(administrador.modulo("ocorrencias"))

        val daGestao = OcorrenciaViewModel(sindico.app.ocorrencias)
        daGestao.editar(assertNotNull(visto(sindico)))
        daGestao.status = "Em andamento"
        assertTrue(daGestao.gravarEEsperar(), daGestao.mensagem.orEmpty())
        val atendida = assertNotNull(visto(morador))
        assertTrue(!atendida.podeEditar && !atendida.podeExcluir)
        assertEquals(403, assertFailsWith<ApiException> { morador.app.ocorrencias.excluir(id) }.status)
        sindico.app.ocorrencias.excluir(id)
        assertNull(visto(morador))
    }
}
