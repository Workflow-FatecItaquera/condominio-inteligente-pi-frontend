package org.example.condominio

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.NovaVisita
import org.example.condominio.domain.model.VisitanteDados
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.lista
import org.example.condominio.portal.texto
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.PortariaViewModel

private const val EQUIPAMENTO = "condominio-esp32-01"

/**
 * Central de portaria contra o backend de desenvolvimento com `LUMEN_DEV_MQTT=local`
 * (broker em 127.0.0.1 e equipamentos imitados por software; não é Wokwi nem ESP32).
 * Só executa quando `LUMEN_E2E_URL` e `LUMEN_E2E_SENHA` estão definidas.
 */
class PortariaContraBackendTest {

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

    private fun central(portal: Portal): PortariaViewModel {
        val cid = portal.app.sessao.condominio!!
        return PortariaViewModel(
            RepositorioRemotoDispositivo(portal.app.api) { cid },
            RepositorioRemotoVisita(portal.app.api) { cid },
            1_000
        )
    }

    private suspend fun esperar(limiteMs: Long = 15_000, condicao: () -> Boolean) =
        withTimeout(limiteMs) { while (!condicao()) delay(100) }

    private suspend fun PortariaViewModel.selecionarEquipamento(deviceId: String): Long {
        atualizarTudo()
        val id = estado.dispositivos.valorOuNull!!.single { it.deviceId == deviceId }.id
        selecionar(id)
        atualizarTudo()
        return id
    }

    private fun PortariaViewModel.movimentos() = estado.movimentacoes.valorOuNull?.total ?: 0

    @Test
    fun portariaAcompanhaEventosRegistraVisitaEPedeAbertura() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val porteiro = entrar("porteiro@lumen.test")
        assertTrue(porteiro.acessaPortaria)
        val vm = central(porteiro)
        val id = vm.selecionarEquipamento(EQUIPAMENTO)

        val acompanhamento = launch { vm.acompanhar() }
        esperar(45_000) { vm.movimentos() > 0 }
        val antes = vm.movimentos()
        // O equipamento imitado publica a cada 30 s: a lista precisa crescer sozinha.
        esperar(45_000) { vm.movimentos() > antes }
        acompanhamento.cancel()

        val movimento = assertNotNull(vm.estado.selecionado?.ultimaMovimentacao)
        assertNotNull(movimento.noDispositivo)
        assertNotNull(movimento.recebidaEm)
        assertTrue(movimento.cameraAcionada)
        assertNotNull(vm.estado.selecionado?.ultimoContato)
        assertTrue(assertNotNull(vm.estado.disponibilidade.valorOuNull).podeSolicitar)

        val morador = entrar("morador@lumen.test", "Residencial Aurora")
        val unidade = morador.me.lista("vinculos")
            .first { it.texto("status") == "Aprovado" && it.id("condominioId") == morador.app.sessao.condominio }
            .id("apartamentoId")!!
        val documento = "CP${Random.nextInt(100_000, 999_999)}"
        morador.app.visitantes.criar(VisitanteDados("Visitante da central", documento))
        val visitante = morador.app.visitantes.listar().single { it.documento == documento }
        val visita = morador.app.visitas.autorizar(NovaVisita(visitante.id!!, unidade))
        val idVisita = visita.id!!

        fun situacao() = vm.estado.visitantes.valorOuNull?.firstOrNull { it.id == idVisita }?.status
        vm.atualizarTudo()
        assertEquals("AUTORIZADA", situacao())

        vm.registrarEntrada(idVisita, "codigo-errado")
        esperar { !vm.estado.registrandoVisita && vm.estado.avisoDeVisita != null }
        assertEquals("AUTORIZADA", situacao())
        vm.dispensarAvisoDeVisita()

        vm.registrarEntrada(idVisita, visita.codigo!!)
        esperar { !vm.estado.registrandoVisita && situacao() == "ENTRADA_REGISTRADA" }

        vm.escolherVisitaDaAbertura(idVisita)
        vm.solicitarAbertura(id)
        esperar { vm.estado.comando !is ComandoAbertura.Enviando }
        val enviado = assertIs<ComandoAbertura.Enviado>(vm.estado.comando)
        assertTrue(enviado.mensagem.isNotBlank())
        esperar { vm.estado.aberturas.valorOuNull?.itens?.firstOrNull()?.detalhes?.any { "visita nº $idVisita" in it } == true }

        vm.registrarSaida(idVisita)
        esperar { !vm.estado.registrandoVisita && situacao() == "FINALIZADA" }
    }

    @Test
    fun sindicoConsultaERenomeiaMasNaoAbreECondominioSemEquipamentosFicaVazio() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val sindico = entrar("sindico@lumen.test", "Residencial Aurora")
        val vm = central(sindico)
        val id = vm.selecionarEquipamento(EQUIPAMENTO)
        val disponibilidade = assertNotNull(vm.estado.disponibilidade.valorOuNull)
        assertFalse(disponibilidade.podeSolicitar)
        assertNotNull(disponibilidade.motivo)

        vm.solicitarAbertura(id)
        esperar { vm.estado.comando !is ComandoAbertura.Enviando }
        assertEquals("Sem permissão para abrir", assertIs<ComandoAbertura.Falhou>(vm.estado.comando).titulo)

        val original = vm.estado.selecionado!!
        vm.renomear(id, "Entrada renomeada")
        esperar { !vm.estado.salvandoNome && vm.estado.selecionado?.nome == "Entrada renomeada" }
        assertEquals(original.deviceId, vm.estado.selecionado?.deviceId)
        assertEquals(original.localizacao, vm.estado.selecionado?.localizacao)
        vm.renomear(id, original.nome)
        esperar { !vm.estado.salvandoNome && vm.estado.selecionado?.nome == original.nome }

        // O mesmo síndico é apenas morador em outro condomínio: lá a central não é oferecida nem autorizada.
        val comoMorador = entrar("sindico@lumen.test", "Residencial Jardim")
        assertFalse(comoMorador.acessaPortaria)
        val negado = central(comoMorador)
        negado.atualizarTudo()
        assertIs<Carga.Falha>(negado.estado.dispositivos)

        val outro = entrar("sindico.jardim@lumen.test")
        assertTrue(outro.acessaPortaria)
        val vazio = central(outro)
        vazio.atualizarTudo()
        assertEquals(emptyList(), vazio.estado.dispositivos.valorOuNull)
        assertEquals(null, vazio.estado.selecionadoId)
        assertNotNull(vazio.estado.visitantes.valorOuNull)
    }

    @Test
    fun moradorEAdministradorGlobalNaoOperamAPortaria() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val aurora = entrar("porteiro@lumen.test").app.sessao.condominio!!
        for (email in listOf("morador@lumen.test", "admin@condominio.com")) {
            val portal = entrar(email)
            assertFalse(portal.acessaPortaria, email)
            val repositorio = RepositorioRemotoDispositivo(portal.app.api) { aurora }
            assertEquals(403, assertFailsWith<ApiException>(email) { repositorio.listar() }.status)
            assertEquals(403, assertFailsWith<ApiException>(email) { repositorio.solicitarAbertura(1, null) }.status)
        }
    }
}
