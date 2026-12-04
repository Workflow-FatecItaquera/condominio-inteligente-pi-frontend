package org.example.condominio.data.session

import java.util.prefs.Preferences

private const val CHAVE = "sessao"

private class ArmazenamentoDoUsuario : ArmazenamentoSessao {
    private val no get() = Preferences.userRoot().node("br/lume")
    override fun ler(): SessaoGuardada? = runCatching { decodificarSessao(no.get(CHAVE, null)) }.getOrNull()
    override fun gravar(sessao: SessaoGuardada) { runCatching { no.put(CHAVE, sessao.codificar()); no.flush() } }
    override fun apagar() { runCatching { no.remove(CHAVE); no.flush() } }
}

private var guardarNoComputador = false

fun manterSessaoNoDesktop() { guardarNoComputador = true }

actual fun armazenamentoDaSessao(): ArmazenamentoSessao =
    if (guardarNoComputador) ArmazenamentoDoUsuario() else ArmazenamentoVolatil()
