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
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.repository.RepositorioRemotoDispositivo
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.AssociacaoDeDispositivo
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.texto
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.EquipamentosViewModel
import org.example.condominio.presentation.viewmodel.PortariaViewModel

/**
 * Ciclo de um equipamento pelas telas do síndico contra o backend de desenvolvimento.
 * Usa um identificador novo a cada execução e o desvincula ao final.
 */
class EquipamentosContraBackendTest {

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

    private suspend fun esperar(condicao: () -> Boolean) = withTimeout(15_000) { while (!condicao()) delay(100) }

    private fun gestao(portal: Portal): EquipamentosViewModel {
        val cid = portal.app.sessao.condominio!!
        return EquipamentosViewModel(
            RepositorioRemotoDispositivo(portal.app.api) { cid },
            { portal.app.areasComuns.listar().filter { it.condominioId == cid } }
        )
    }

    @Test
    fun associacaoConfiguracaoDesativacaoReativacaoEDesvinculo() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val deviceId = "e2e-device-${Random.nextInt(100_000, 999_999)}"

        val sindico = entrar("sindico@lumen.test", "Residencial Aurora")
        assertTrue(sindico.gerenciaEquipamentos)
        val vm = gestao(sindico)
        vm.carregarAreas()
        vm.atualizar()
        assertTrue(assertNotNull(vm.integracao.valorOuNull).recebimento.topico.isNotBlank())
        assertTrue(vm.dispositivos.valorOuNull!!.none { it.deviceId == deviceId })

        vm.identificador = "x"
        vm.associar()
        assertNotNull(vm.erroIdentificador)

        vm.identificador = deviceId
        vm.novoNome = "Portão de serviço"
        vm.associar()
        esperar { !vm.ocupado && vm.selecionado?.deviceId == deviceId }
        val id = vm.selecionadoId!!
        assertEquals("ATIVADO", vm.selecionado?.statusAtivacao)
        assertEquals("", vm.identificador)
        vm.dispensarMensagem()

        vm.nome = "Portão dos fundos"
        vm.localizacao = "Fundos"
        vm.salvar()
        esperar { !vm.ocupado && vm.selecionado?.nome == "Portão dos fundos" }
        assertEquals(deviceId, vm.selecionado?.deviceId)
        assertEquals("Fundos", vm.selecionado?.localizacao)
        assertEquals(0, assertNotNull(vm.eventos.valorOuNull).total)

        val outro = entrar("sindico.jardim@lumen.test")
        val jardim = RepositorioRemotoDispositivo(outro.app.api) { outro.app.sessao.condominio }
        assertEquals(409, assertFailsWith<ApiException> { jardim.associar(AssociacaoDeDispositivo(deviceId)) }.status)
        assertTrue(jardim.listar().none { it.deviceId == deviceId })
        assertEquals(404, assertFailsWith<ApiException> { jardim.situacao(id) }.status)

        vm.dispensarMensagem()
        vm.desativar()
        esperar { !vm.ocupado && vm.selecionado?.statusAtivacao == "DESATIVADO" }

        val porteiro = entrar("porteiro@lumen.test")
        val cid = porteiro.app.sessao.condominio!!
        val daPortaria = RepositorioRemotoDispositivo(porteiro.app.api) { cid }
        val central = PortariaViewModel(daPortaria, RepositorioRemotoVisita(porteiro.app.api) { cid })
        central.atualizarTudo()
        central.selecionar(id)
        central.atualizarTudo()
        assertEquals(SituacaoDispositivo.DESATIVADO, central.estado.selecionado?.situacao)
        assertFalse(assertNotNull(central.estado.disponibilidade.valorOuNull).podeSolicitar)
        central.solicitarAbertura(id)
        esperar { central.estado.comando !is ComandoAbertura.Enviando }
        assertEquals("Equipamento indisponível", assertIs<ComandoAbertura.Falhou>(central.estado.comando).titulo)
        assertEquals(403, assertFailsWith<ApiException> { daPortaria.associar(AssociacaoDeDispositivo("e2e-porteiro-0001")) }.status)
        assertEquals(403, assertFailsWith<ApiException> { daPortaria.desvincular(id) }.status)

        vm.dispensarMensagem()
        vm.reativar()
        esperar { !vm.ocupado && vm.selecionado?.statusAtivacao == "ATIVADO" }
        assertEquals("Portão dos fundos", vm.selecionado?.nome)

        vm.dispensarMensagem()
        vm.desvincular()
        esperar { !vm.ocupado && vm.dispositivos.valorOuNull!!.none { it.deviceId == deviceId } }

        // Livre outra vez, o equipamento pode ser associado por outro condomínio.
        val noJardim = jardim.associar(AssociacaoDeDispositivo(deviceId))
        assertEquals("ATIVADO", noJardim.statusAtivacao)
        jardim.desvincular(noJardim.id)
        assertTrue(jardim.listar().none { it.deviceId == deviceId })
    }
}
