package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Visitante(
    override val id: Long? = null,
    val nome: String = "",
    val email: String? = null,
    val documento: String = "",
    val telefone: String? = null,
    val visitaAutorizada: Boolean = false,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val ultimaVisita: LocalDateTime? = null,
    val foto: String? = null,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val dataRegistro: LocalDateTime? = null
) : Entidade
