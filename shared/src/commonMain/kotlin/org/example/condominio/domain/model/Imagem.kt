package org.example.condominio.domain.model

fun referenciaDeFoto(url: String?, versao: String?): String? =
    url?.takeIf { it.startsWith("/api/") }?.let { if (versao.isNullOrBlank()) it else "$it#$versao" }
