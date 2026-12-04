package org.example.condominio.data.session

import kotlinx.browser.sessionStorage

private const val CHAVE = "lume.sessao"

private class ArmazenamentoWeb : ArmazenamentoSessao {
    override fun ler(): SessaoGuardada? = runCatching { decodificarSessao(sessionStorage.getItem(CHAVE)) }.getOrNull()
    override fun gravar(sessao: SessaoGuardada) { runCatching { sessionStorage.setItem(CHAVE, sessao.codificar()) } }
    override fun apagar() { runCatching { sessionStorage.removeItem(CHAVE) } }
}

actual fun armazenamentoDaSessao(): ArmazenamentoSessao = ArmazenamentoWeb()
