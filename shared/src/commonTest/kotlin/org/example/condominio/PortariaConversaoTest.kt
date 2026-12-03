package org.example.condominio

import org.example.condominio.data.remote.ApiException
import org.example.condominio.domain.model.*
import org.example.condominio.presentation.portaria.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PortariaConversaoTest {

    private val evento = EventoDispositivo(
        id = 7, sensor = "PIR", eventType = "MOTION_DETECTED", timestamp = "2026-12-03T16:39:25",
        horarioDisponivel = true, receivedAt = "2026-12-03T19:39:26Z", cameraTriggered = true
    )

    @Test
    fun horarioDoEquipamentoEhSeparadoDoRecebimento() {
        val movimento = evento.paraMovimentacao()
        assertEquals("2026-12-03T16:39:25", movimento.noDispositivo.toString())
        assertNotNull(movimento.recebidaEm)
        assertTrue(movimento.cameraAcionada)
    }

    @Test
    fun semHorarioDoEquipamentoNadaEhInventado() {
        val movimento = evento.copy(timestamp = null, horarioDisponivel = false).paraMovimentacao()
        assertNull(movimento.noDispositivo)
        assertNotNull(movimento.recebidaEm)
        assertTrue(evento.copy(timestamp = null, horarioDisponivel = false).paraHistorico()
            .detalhes.any { it.endsWith("não informado") })
    }

    @Test
    fun equipamentoSemNomeNemLocalizacaoContinuaIdentificavel() {
        val d = Dispositivo(id = 1, deviceId = "condominio-esp32-01", statusAtivacao = "ATIVADO").paraPortaria()
        assertEquals("condominio-esp32-01", d.nome)
        assertEquals("Localização não informada", d.localizacaoExibida)
        assertEquals(SituacaoDispositivo.ATIVADO, d.situacao)
        assertEquals(SituacaoDispositivo.DESCONHECIDA, Dispositivo(id = 2, statusAtivacao = "NOVO").paraPortaria().situacao)
    }

    @Test
    fun somenteStatusEnviadoContaComoEnvio() {
        val comando = ComandoDispositivo(id = 3, status = "ENVIADO", simulado = true, mensagem = "Registrado")
        assertEquals(ComandoAbertura.Enviado(5, "Registrado", true), comando.paraEstado(5))
        assertEquals("Abertura solicitada (simulada)", comando.paraHistorico().titulo)
        assertIs<ComandoAbertura.Falhou>(comando.copy(status = "FALHOU").paraEstado(5))
        assertEquals(TipoEventoPortaria.ABERTURA_FALHOU, comando.copy(status = "EXPIRADO").paraHistorico().tipo)
    }

    @Test
    fun falhaSemRespostaNaoAfirmaQueOComandoDeixouDeSair() {
        assertIs<ComandoAbertura.SemResposta>(estadoDaFalha(1, ApiException("sem rede")))
        val comunicacao = assertIs<ComandoAbertura.Falhou>(estadoDaFalha(1, ApiException("broker fora", 502)))
        assertEquals("Falha de comunicação com o equipamento", comunicacao.titulo)
        assertEquals("broker fora", comunicacao.detalhe)
        assertEquals("Envio de comandos indisponível", assertIs<ComandoAbertura.Falhou>(estadoDaFalha(1, ApiException("x", 503))).titulo)
        assertEquals("Sem permissão para abrir", assertIs<ComandoAbertura.Falhou>(estadoDaFalha(1, ApiException("x", 403))).titulo)
    }

    @Test
    fun comandoDeOutroEquipamentoEhIgnorado() {
        assertEquals(ComandoAbertura.Ocioso, ComandoAbertura.Enviando(1).paraDispositivo(2))
        assertEquals(ComandoAbertura.Enviando(1), ComandoAbertura.Enviando(1).paraDispositivo(1))
    }
}
