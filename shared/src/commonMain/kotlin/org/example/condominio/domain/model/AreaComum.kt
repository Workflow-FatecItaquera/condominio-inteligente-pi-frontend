package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class AreaComum(
    override val id: Long? = null,
    val condominioId: Long = 0L,
    val nome: String = "",
    val tipo: String = "",
    val capacidade: Int = 0,
    val foto: String? = null
) : Entidade
