package org.example.condominio.data.session

/** O mínimo para retomar a sessão depois de recarregar a página: o token e o condomínio em uso. Nunca a senha. */
data class SessaoGuardada(val token: String, val condominioId: Long?)

interface ArmazenamentoSessao {
    fun ler(): SessaoGuardada?
    fun gravar(sessao: SessaoGuardada)
    fun apagar()
}

/** Sem persistência: vale só enquanto o aplicativo está aberto. É o comportamento atual do Desktop e do Android. */
class ArmazenamentoVolatil : ArmazenamentoSessao {
    private var atual: SessaoGuardada? = null
    override fun ler() = atual
    override fun gravar(sessao: SessaoGuardada) { atual = sessao }
    override fun apagar() { atual = null }
}

internal fun SessaoGuardada.codificar(): String = "$token|${condominioId ?: ""}"

/** Aceita só o formato que [codificar] produz e um token com três partes; qualquer outra coisa é descartada. */
internal fun decodificarSessao(texto: String?): SessaoGuardada? {
    val bruto = texto?.takeIf { it.isNotBlank() } ?: return null
    val partes = bruto.split('|')
    val token = partes.firstOrNull()?.takeIf { it.count { c -> c == '.' } == 2 && ' ' !in it } ?: return null
    return SessaoGuardada(token, partes.getOrNull(1)?.toLongOrNull())
}

/** Cada plataforma decide onde (e se) guarda a sessão. */
expect fun armazenamentoDaSessao(): ArmazenamentoSessao
