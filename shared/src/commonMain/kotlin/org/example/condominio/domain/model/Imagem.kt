package org.example.condominio.domain.model

/**
 * Referência de uma fotografia guardada no servidor: a rota informada pela API mais a versão, para
 * que uma substituição seja percebida. Nula quando o registro não tem fotografia.
 */
fun referenciaDeFoto(url: String?, versao: String?): String? =
    url?.takeIf { it.startsWith("/api/") }?.let { if (versao.isNullOrBlank()) it else "$it#$versao" }
