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
import org.example.condominio.data.repository.RepositorioRemotoPlataformaIot
import org.example.condominio.data.repository.RepositorioRemotoVisita
import org.example.condominio.di.AppContainer
import org.example.condominio.domain.model.AtivacaoDeDispositivo
import org.example.condominio.portal.Portal
import org.example.condominio.portal.id
import org.example.condominio.portal.texto
import org.example.condominio.presentation.portaria.*
import org.example.condominio.presentation.viewmodel.EquipamentosViewModel
import org.example.condominio.presentation.viewmodel.PlataformaIotViewModel
import org.example.condominio.presentation.viewmodel.PortariaViewModel

/**
 * Ciclo de vida de um equipamento pelas telas de gestão contra o backend de desenvolvimento.
 * Registra um identificador novo a cada execução e o libera ao final.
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
    fun registroAtivacaoConfiguracaoDesativacaoELiberacao() = runBlocking<Unit> {
        if (url == null || senha == null) return@runBlocking
        val numero = Random.nextInt(100_000, 999_999)
        val deviceId = "e2e-device-$numero"
        val codigo = "codigo-$numero-${Random.nextInt(100_000, 999_999)}"

        val admin = entrar("admin@condominio.com")
        assertTrue(admin.administraPlataforma)
        assertFalse(admin.gerenciaEquipamentos)
        assertFalse(admin.acessaPortaria)
        val plataforma = PlataformaIotViewModel(RepositorioRemotoPlataformaIot(admin.app.api))
        plataforma.identificador = deviceId
        plataforma.numeroSerie = "SERIE-$numero"
        plataforma.codigo = codigo
        plataforma.registrar()
        esperar { !plataforma.ocupado && plataforma.mensagem != null }
        assertEquals("", plataforma.codigo)
        assertEquals("DISPONIVEL", plataforma.dispositivos.valorOuNull!!.single { it.deviceId == deviceId }.statusAtivacao)
        val diagnostico = assertNotNull(plataforma.diagnostico.valorOuNull)
        assertTrue(diagnostico.envio.transporte.isNotBlank())

        val sindico = entrar("sindico@lumen.test", "Residencial Aurora")
        assertTrue(sindico.gerenciaEquipamentos)
        assertFalse(sindico.administraPlataforma)
        val vm = gestao(sindico)
        vm.carregarCatalogo()
        vm.atualizar()
        assertTrue(assertNotNull(vm.produtos.valorOuNull).isNotEmpty())
        assertTrue(vm.dispositivos.valorOuNull!!.none { it.deviceId == deviceId })
        assertEquals(403, assertFailsWith<ApiException> { RepositorioRemotoPlataformaIot(sindico.app.api).listar() }.status)

        vm.identificador = deviceId
        vm.codigo = "codigo-errado-123"
        vm.ativar()
        esperar { !vm.ocupado && vm.mensagem != null }
        assertTrue(vm.dispositivos.valorOuNull!!.none { it.deviceId == deviceId })
        vm.dispensarMensagem()

        vm.codigo = codigo
        vm.novoNome = "Portão de serviço"
        vm.ativar()
        esperar { !vm.ocupado && vm.selecionado?.deviceId == deviceId }
        val id = vm.selecionadoId!!
        assertEquals("ATIVADO", vm.selecionado?.statusAtivacao)
        assertEquals("", vm.codigo)

        vm.nome = "Portão dos fundos"
        vm.localizacao = "Fundos"
        vm.salvar()
        esperar { !vm.ocupado && vm.selecionado?.nome == "Portão dos fundos" }
        assertEquals(deviceId, vm.selecionado?.deviceId)
        assertEquals("Fundos", vm.selecionado?.localizacao)
        assertEquals(0, assertNotNull(vm.eventos.valorOuNull).total)

        // Outro condomínio não consegue se apropriar de um equipamento já ativado.
        val outro = entrar("sindico.jardim@lumen.test")
        val jardim = RepositorioRemotoDispositivo(outro.app.api) { outro.app.sessao.condominio }
        assertEquals(409, assertFailsWith<ApiException> { jardim.ativar(AtivacaoDeDispositivo(deviceId, codigo)) }.status)
        assertTrue(jardim.listar().none { it.deviceId == deviceId })
        assertEquals(404, assertFailsWith<ApiException> { jardim.situacao(id) }.status)

        vm.desativar()
        esperar { !vm.ocupado && vm.selecionado?.statusAtivacao == "DESATIVADO" }

        val porteiro = entrar("porteiro@lumen.test")
        val cid = porteiro.app.sessao.condominio!!
        val central = PortariaViewModel(
            RepositorioRemotoDispositivo(porteiro.app.api) { cid }, RepositorioRemotoVisita(porteiro.app.api) { cid }
        )
        central.atualizarTudo()
        central.selecionar(id)
        central.atualizarTudo()
        assertEquals(SituacaoDispositivo.DESATIVADO, central.estado.selecionado?.situacao)
        assertFalse(assertNotNull(central.estado.disponibilidade.valorOuNull).podeSolicitar)
        central.solicitarAbertura(id)
        esperar { central.estado.comando !is ComandoAbertura.Enviando }
        assertEquals("Equipamento indisponível", assertIs<ComandoAbertura.Falhou>(central.estado.comando).titulo)

        // O administrador não ganha operação sobre o condomínio.
        val comoAdmin = RepositorioRemotoDispositivo(admin.app.api) { cid }
        assertEquals(403, assertFailsWith<ApiException> { comoAdmin.desativar(id) }.status)

        plataforma.dispensarMensagem()
        plataforma.liberar(id, "novo-$codigo")
        esperar { !plataforma.ocupado && plataforma.mensagem != null }
        vm.atualizar()
        assertTrue(vm.dispositivos.valorOuNull!!.none { it.deviceId == deviceId })
    }
}
