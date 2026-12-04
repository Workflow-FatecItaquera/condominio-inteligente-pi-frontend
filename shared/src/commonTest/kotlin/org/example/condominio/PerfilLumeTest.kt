package org.example.condominio

import kotlin.io.encoding.Base64
import kotlin.test.*
import kotlinx.datetime.LocalDateTime
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.session.*
import org.example.condominio.data.session.Papel.*
import org.example.condominio.domain.model.Reserva
import org.example.condominio.navigation.ocupado

class PerfilLumeTest {
    private fun token(roles: String): String {
        val corpo = """{"sub":"teste@lume.local","roles":$roles}"""
        return "cabecalho." + Base64.UrlSafe.encode(corpo.encodeToByteArray()).trimEnd('=') + ".assinatura"
    }

    @Test fun sessaoAceitaSomentePapeisRecebidos() {
        val sessao = SessaoAuth()
        sessao.iniciar(token("""["ROLE_MORADOR","ROLE_SINDICO"]"""))
        assertEquals(SINDICO, sessao.papel)
        sessao.selecionar(PORTARIA)
        assertEquals(SINDICO, sessao.papel)
        sessao.selecionar(MORADOR)
        assertEquals(MORADOR, sessao.papel)
        sessao.encerrar()
        assertNull(sessao.conta)
        assertNull(sessao.token)
        assertFailsWith<ApiException> { sessao.iniciar(token("""["ROLE_DESCONHECIDO"]""")) }
        assertFailsWith<ApiException> { sessao.iniciar(token("""["ROLE_ADMIN"]""")) }
        assertFalse(sessao.autenticado)
    }

    @Test fun agendaAceitaHorariosAdjacentesEIgnoraAPropriaReservaNaEdicao() {
        fun hora(h: Int) = LocalDateTime(2027, 1, 3, h, 0)
        val agenda = listOf(Reserva(id=7, areaComumId=2, inicio=hora(10), fim=hora(12)))
        assertTrue(agenda.ocupado(2,hora(11),hora(13)))
        assertFalse(agenda.ocupado(2,hora(12),hora(14)))
        assertFalse(agenda.ocupado(2,hora(10),hora(12),7))
        assertFalse(agenda.ocupado(3,hora(10),hora(12)))
    }
}
