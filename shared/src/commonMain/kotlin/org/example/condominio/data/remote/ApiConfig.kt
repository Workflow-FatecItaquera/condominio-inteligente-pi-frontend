package org.example.condominio.data.remote

/**
 * Configuração central da API REST.
 * Se o endereço ou os caminhos do backend forem diferentes, basta ajustar aqui.
 */
object ApiConfig {
    const val URL_LOCAL = "http://localhost:8080"
    const val URL_EMULADOR_ANDROID = "http://10.0.2.2:8080"

    /** Endereço base usado por Desktop e Web. O Android altera este valor na MainActivity. */
    var baseUrl: String = URL_LOCAL

    const val CAMINHO_LOGIN = "/auth/login"
    const val CAMINHO_REGISTRO = "/auth/register"

    const val CAMINHO_USUARIOS = "/api/usuarios"
    const val CAMINHO_CONDOMINIOS = "/api/condominios"
    const val CAMINHO_APARTAMENTOS = "/api/apartamentos"
    const val CAMINHO_RESERVAS = "/api/reservas"
    const val CAMINHO_AREAS_COMUNS = "/api/areascomuns"
    const val CAMINHO_PAGAMENTOS = "/api/pagamentos"
    const val CAMINHO_COBRANCAS = "/api/cobrancas"
    const val CAMINHO_DESPESAS = "/api/despesas"
    const val CAMINHO_OCORRENCIAS = "/api/ocorrencias"
    const val CAMINHO_ENCOMENDAS = "/api/encomendas"

    /** Coleções cuja rota não leva o condomínio: o cliente informa qual está em uso para reduzir a listagem. */
    private val COLECOES = listOf(
        CAMINHO_USUARIOS, CAMINHO_CONDOMINIOS, CAMINHO_APARTAMENTOS, CAMINHO_RESERVAS, CAMINHO_AREAS_COMUNS,
        CAMINHO_PAGAMENTOS, CAMINHO_COBRANCAS, CAMINHO_DESPESAS, CAMINHO_OCORRENCIAS, CAMINHO_ENCOMENDAS
    )

    fun ehColecao(caminho: String): Boolean {
        val base = caminho.substringBefore('?')
        if (base.startsWith("$CAMINHO_USUARIOS/me")) return false
        return COLECOES.any { base == it || (base.startsWith("$it/") && it != CAMINHO_CONDOMINIOS) } ||
            Regex("$CAMINHO_CONDOMINIOS/\\d+").matches(base)
    }

    /** Rotas privadas aninhadas: o condomínio vai no caminho e o servidor confere o vínculo. */
    fun doCondominio(condominioId: Long?, recurso: String): String {
        val cid = condominioId ?: throw ApiException("Escolha um condomínio em uso.")
        return "/api/condominios/$cid/$recurso"
    }
}
