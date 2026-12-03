package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Condominio(
    override val id: Long? = null,
    val nome: String = "",
    val rua: String = "",
    val numero: Int = 0,
    val bairro: String = "",
    val cidade: String = "",
    val cnpj: String = "",
    val foto: String? = null,
    val cep: String? = null,
    val uf: String? = null,
    val descricao: String? = null,
    val statusVerificacao: String? = null
) : Entidade
