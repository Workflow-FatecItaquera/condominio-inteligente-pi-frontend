package org.example.condominio.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class Despesa(
    override val id: Long? = null,
    val condominioId: Long = 0L,
    val descricao: String = "",
    val categoria: String = "",
    val valor: Double = 0.0,
    val vencimento: LocalDate? = null,
    val dataPagamento: LocalDate? = null
) : Entidade
