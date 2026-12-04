package org.example.condominio.data.session

data class SessaoGuardada(val token: String, val condominioId: Long?)

interface ArmazenamentoSessao {
    fun ler(): SessaoGuardada?
    fun gravar(sessao: SessaoGuardada)
    fun apagar()
}

class ArmazenamentoVolatil : ArmazenamentoSessao {
    private var atual: SessaoGuardada? = null
    override fun ler() = atual
    override fun gravar(sessao: SessaoGuardada) { atual = sessao }
    override fun apagar() { atual = null }
}

internal fun SessaoGuardada.codificar(): String = "$token|${condominioId ?: ""}"

internal fun decodificarSessao(texto: String?): SessaoGuardada? {
    val bruto = texto?.takeIf { it.isNotBlank() } ?: return null
    val partes = bruto.split('|')
    val token = partes.firstOrNull()?.takeIf { it.count { c -> c == '.' } == 2 && ' ' !in it } ?: return null
    return SessaoGuardada(token, partes.getOrNull(1)?.toLongOrNull())
}

expect fun armazenamentoDaSessao(): ArmazenamentoSessao
