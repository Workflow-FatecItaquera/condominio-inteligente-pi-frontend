package org.example.condominio.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class Pagamento(
    override val id: Long? = null,
    val cobrancaId: Long = 0L,
    val valor: Double = 0.0,
    val dataPagamento: LocalDate? = null,
    val formaPagamento: String = "",
    val confirmadoPorId: Long = 0L
) : Entidade
