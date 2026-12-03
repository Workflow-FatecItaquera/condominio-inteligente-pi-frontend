package org.example.condominio.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class Cobranca(
    override val id: Long? = null,
    val apartamentoId: Long = 0L,
    val competencia: String = "",
    val valor: Double = 0.0,
    val descricao: String = "",
    val vencimento: LocalDate? = null
) : Entidade
