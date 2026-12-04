package org.example.condominio

import kotlin.test.*
import kotlinx.serialization.json.*
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.session.*
import org.example.condominio.data.session.Papel.*
import org.example.condominio.presentation.components.TipoAviso
import org.example.condominio.presentation.screens.auth.*

class JornadaDeEntradaTest {
    private val token = "a.b.c"

    @Test fun sessaoGuardadaVoltaIgual() {
        assertEquals(SessaoGuardada(token, 7L), decodificarSessao(SessaoGuardada(token, 7L).codificar()))
        assertEquals(SessaoGuardada(token, null), decodificarSessao(SessaoGuardada(token, null).codificar()))
    }

    @Test fun sessaoGuardadaInvalidaEDescartada() {
        assertNull(decodificarSessao(null))
        assertNull(decodificarSessao(""))
        assertNull(decodificarSessao("senha123|4"))
    }

    @Test fun falhasSaoDiferenciadas() {
        assertEquals(FalhaDeSessao.SESSAO_INVALIDA, ApiException("x", 401).falhaDeSessao())
        assertEquals(FalhaDeSessao.SEM_AUTORIZACAO, ApiException("x", 403).falhaDeSessao())
        assertEquals(FalhaDeSessao.SERVIDOR_INDISPONIVEL, ApiException("x").falhaDeSessao())
        assertEquals(FalhaDeSessao.SERVIDOR_INDISPONIVEL, ApiException("x", 503).falhaDeSessao())
        assertEquals(FalhaDeSessao.OUTRA, IllegalStateException().falhaDeSessao())
    }

    private fun json(texto: String) = Json.parseToJsonElement(texto).jsonObject

    @Test fun condominiosMostramPerfilEUnidade() {
        val me = json("""{"condominios":[{"id":2,"nome":"Aurora","papeis":["MORADOR","SINDICO"],"statusVerificacao":"PENDENTE"},{"id":3,"nome":"Jardim","papeis":["PORTARIA"]}],
            "vinculos":[{"vinculoId":8,"condominioId":2,"apartamentoId":31,"unidade":"Bloco A · 101","status":"Aprovado"},
                        {"vinculoId":9,"condominioId":3,"status":"Aprovado"}]}""")
        val itens = condominiosDoAcesso(me)
        assertEquals(listOf(SINDICO, MORADOR), itens[0].perfis)
        assertEquals("Bloco A · 101", itens[0].unidade)
        assertTrue(itens[0].emVerificacao)
        assertNull(itens[1].unidade)
    }

    @Test fun atualizacaoInformaAprovacao() {
        val antes = json("""{"v":[{"vinculoId":1,"condominioId":2,"status":"Aguardando"}]}""").getValue("v").jsonArray.map { it.jsonObject }
        val depois = json("""{"v":[{"vinculoId":1,"condominioId":2,"condominio":"Aurora","status":"Aprovado"}]}""").getValue("v").jsonArray.map { it.jsonObject }
        val resultado = resumoDaAtualizacao(antes, depois)
        assertEquals(TipoAviso.CONFIRMACAO, resultado.tipo)
        assertTrue("Aurora" in resultado.texto)
        assertEquals(TipoAviso.INFORMACAO, resumoDaAtualizacao(antes, antes).tipo)
    }

    @Test fun mensagemDoIngressoPreservaATextoDoServidor() {
        assertEquals("Pedido já pendente.", ApiException("Pedido já pendente.", 409).mensagemDoIngresso())
        assertTrue("Minhas solicitações" in ApiException("Conflito: o registro já existe ou está em uso.", 409).mensagemDoIngresso())
    }
}
