package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Reserva(
    override val id: Long? = null,
    val usuarioId: Long = 0L,
    val areaComumId: Long = 0L,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val inicio: LocalDateTime? = null,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val fim: LocalDateTime? = null,
    val motivo: String = "",
    val recorrencia: String? = null
) : Entidade
