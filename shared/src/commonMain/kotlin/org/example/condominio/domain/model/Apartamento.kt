package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Apartamento(
    override val id: Long? = null,
    val condominioId: Long = 0L,
    val bloco: String = "",
    val numero: Int = 0,
    val andar: String = "",
    val interfone: String? = null
) : Entidade
