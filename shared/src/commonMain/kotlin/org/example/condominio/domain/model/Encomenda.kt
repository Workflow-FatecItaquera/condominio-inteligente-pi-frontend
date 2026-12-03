package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Encomenda(
    override val id: Long? = null,
    val apartamentoId: Long = 0L,
    val codigo: String = "",
    val descricao: String = "",
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val recebidaEm: LocalDateTime? = null,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val retiradaEm: LocalDateTime? = null,
    val status: String = ""
) : Entidade
