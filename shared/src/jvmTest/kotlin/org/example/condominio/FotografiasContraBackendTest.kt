package org.example.condominio

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.ApiException
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.NovaVisita
import org.example.condominio.domain.model.referenciaDeFoto
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.lista
import org.example.condominio.portal.texto
import org.example.condominio.presentation.imagem.ImagemSelecionada
import org.example.condominio.presentation.imagem.ResultadoSelecao
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.PortariaViewModel
import org.example.condominio.presentation.viewmodel.VisitanteViewModel
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita

/**
 * Fluxo principal das fotografias contra o backend de desenvolvimento com `LUMEN_DEV_MQTT=local`
 * (equipamentos imitados por software). Só executa quando `LUMEN_E2E_URL` e `LUMEN_E2E_SENHA` existem.
 */
class FotografiasContraBackendTest {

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

    private fun imagem(formato: String, cor: Int): ImagemSelecionada {
        val desenho = BufferedImage(48, 64, BufferedImage.TYPE_INT_RGB)
        for (x in 0 until 48) for (y in 0 until 64) desenho.setRGB(x, y, cor)
        val saida = ByteArrayOutputStream()
        ImageIO.write(desenho, formato, saida)
        return ImagemSelecionada("rosto.$formato", "image/$formato", saida.toByteArray())
    }

    /** A gravação roda em outra thread: espera o retorno de sucesso ou a mensagem de falha. */
    private suspend fun VisitanteViewModel.gravarEEsperar(): Boolean {
        val concluido = AtomicBoolean()
        gravar { concluido.set(true) }
        withTimeout(15_000) { while (!concluido.get() && (mensagem == null || carregando)) delay(50) }
        return concluido.get()
    }

    @Test
    fun perfilCondominioEAreaUsamAMesmaGaleriaComAPermissaoDeCadaCadastro() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val morador = entrar("morador@lumen.test", "Residencial Aurora")
        val perfil = imagem("png", 0x336699)
        morador.app.imagens.enviar("/api/usuarios/me/foto", perfil)
        morador.carregar()
        val referencia = assertNotNull(referenciaDeFoto(morador.me.texto("fotoUrl"), morador.me.texto("fotoVersao")))
        assertContentEquals(perfil.bytes, morador.app.imagens.baixar(referencia))

        val sindico = entrar("sindico@lumen.test", "Residencial Aurora")
        val doMorador = sindico.app.usuarios.listar().single { it.email == "morador@lumen.test" }
        assertContentEquals(perfil.bytes, sindico.app.imagens.baixar(assertNotNull(doMorador.referenciaDaFoto)))

        val cid = sindico.app.sessao.condominio!!
        val area = sindico.app.areasComuns.listar().first { it.condominioId == cid }
        val foto = imagem("jpeg", 0x669933)
        val rota = "/api/condominios/$cid/areascomuns/${area.id}/foto"
        assertEquals(403, assertFailsWith<ApiException> { morador.app.imagens.enviar(rota, foto) }.status)
        sindico.app.imagens.enviar(rota, foto)
        sindico.app.imagens.enviar("/api/condominios/$cid/foto", foto)
        val naLista = morador.app.areasComuns.listar().single { it.id == area.id }
        assertContentEquals(foto.bytes, morador.app.imagens.baixar(assertNotNull(naLista.referenciaDaFoto)))
        val condominio = morador.app.condominios.listar().single { it.id == cid }
        assertContentEquals(foto.bytes, morador.app.imagens.baixar(assertNotNull(condominio.referenciaDaFoto)))
        val deFora = entrar("sindico.jardim@lumen.test")
        assertEquals(403, assertFailsWith<ApiException> { deFora.app.imagens.baixar(rota) }.status)

        sindico.app.imagens.remover(rota)
        sindico.app.imagens.remover("/api/condominios/$cid/foto")
        morador.app.imagens.remover("/api/usuarios/me/foto")
        assertNull(morador.app.areasComuns.listar().single { it.id == area.id }.referenciaDaFoto)
    }

    @Test
    fun moradorEnviaAFotoEAPortariaAConfereAntesDePedirAAbertura() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val morador = entrar("morador@lumen.test", "Residencial Aurora")
        val vm = VisitanteViewModel(morador.app.visitantes, morador.app.imagens)
        val documento = "FT${Random.nextInt(100_000, 999_999)}"
        vm.novo()
        vm.nome = "Visitante com foto"
        vm.documento = documento
        val primeira = imagem("png", 0x884422)
        vm.fotografia.escolher(ResultadoSelecao.Selecionada(primeira))
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())

        suspend fun registro() = morador.app.visitantes.listar().single { it.documento == documento }
        val cadastrado = registro()
        assertTrue(cadastrado.temFoto)
        assertContentEquals(primeira.bytes, morador.app.imagens.baixar(assertNotNull(cadastrado.referenciaDaFoto)))

        val unidade = morador.me.lista("vinculos")
            .first { it.texto("status") == "Aprovado" && it.id("condominioId") == morador.app.sessao.condominio }
            .id("apartamentoId")!!
        val visita = morador.app.visitas.autorizar(NovaVisita(cadastrado.id!!, unidade))

        val porteiro = entrar("porteiro@lumen.test")
        val cid = porteiro.app.sessao.condominio!!
        val central = PortariaViewModel(
            RepositorioRemotoDispositivo(porteiro.app.api) { cid }, RepositorioRemotoVisita(porteiro.app.api) { cid }, 1_000
        )
        suspend fun esperado(): String {
            central.atualizarTudo()
            return assertNotNull(central.estado.visitantes.valorOuNull!!.single { it.id == visita.id }.foto)
        }
        val referencia = esperado()
        assertContentEquals(primeira.bytes, porteiro.app.imagens.baixar(referencia))

        // Substituição: a versão muda e a portaria recebe a nova imagem.
        vm.editar(registro())
        val segunda = imagem("jpeg", 0x224488)
        vm.fotografia.escolher(ResultadoSelecao.Selecionada(segunda))
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())
        val nova = esperado()
        assertNotEquals(referencia, nova)
        assertContentEquals(segunda.bytes, porteiro.app.imagens.baixar(nova))

        // Arquivo corrompido: o servidor recusa e o aplicativo não diz que gravou.
        vm.editar(registro())
        vm.fotografia.escolher(ResultadoSelecao.Selecionada(ImagemSelecionada("x.png", "image/png", primeira.bytes.copyOf(30))))
        assertTrue(!vm.gravarEEsperar())
        assertTrue("fotografia não foi gravada" in vm.mensagem.orEmpty(), vm.mensagem.orEmpty())
        assertContentEquals(segunda.bytes, porteiro.app.imagens.baixar(esperado()))
        vm.dispensarMensagem()

        // Eventos do equipamento e abertura simulada, após a conferência humana.
        central.atualizarTudo()
        val equipamento = central.estado.dispositivos.valorOuNull!!.single { it.deviceId == "condominio-esp32-01" }.id
        central.selecionar(equipamento)
        withTimeout(45_000) {
            while ((central.estado.movimentacoes.valorOuNull?.total ?: 0L) == 0L) { central.atualizarTudo(); delay(500) }
        }
        central.conferir(visita.id)
        central.atualizarTudo()
        val conferido = central.estado.visitantes.valorOuNull!!.single { it.id == central.estado.visitaEmConferencia }
        assertEquals("Visitante com foto" to "AUTORIZADA", conferido.nome to conferido.status)
        assertContentEquals(segunda.bytes, porteiro.app.imagens.baixar(assertNotNull(conferido.foto)))
        assertNotNull(central.estado.selecionado?.ultimaMovimentacao)
        central.escolherVisitaDaAbertura(visita.id)
        central.solicitarAbertura(equipamento)
        withTimeout(15_000) { while (central.estado.comando is ComandoAbertura.Enviando) delay(50) }
        assertIs<ComandoAbertura.Enviado>(central.estado.comando)

        // Quem não pertence ao condomínio não baixa a foto, nem pela rota de lá.
        val rota = nova.substringBefore('#')
        val deFora = entrar("sindico.jardim@lumen.test")
        assertEquals(403, assertFailsWith<ApiException> { deFora.app.imagens.baixar(rota) }.status)
        val administrador = entrar("admin@condominio.com")
        assertEquals(403, assertFailsWith<ApiException> { administrador.app.imagens.baixar(rota) }.status)

        // Remoção.
        vm.editar(registro())
        vm.fotografia.pedirRemocao()
        assertTrue(vm.gravarEEsperar(), vm.mensagem.orEmpty())
        val semFoto = registro()
        assertTrue(!semFoto.temFoto)
        assertNull(semFoto.referenciaDaFoto)
        assertEquals(404, assertFailsWith<ApiException> { porteiro.app.imagens.baixar(rota) }.status)
    }
}
