package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Ocorrencia(
    override val id: Long? = null,
    val condominioId: Long = 0L,
    val categoria: String = "",
    val descricao: String = "",
    val status: String = "",
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val criadaEm: LocalDateTime? = null
) : Entidade
