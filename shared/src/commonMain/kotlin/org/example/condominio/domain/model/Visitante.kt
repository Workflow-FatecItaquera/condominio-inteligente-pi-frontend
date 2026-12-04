package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Visitante(
    override val id: Long? = null,
    val condominioId: Long? = null,
    val nome: String = "",
    val documento: String = "",
    val telefone: String? = null,
    val email: String? = null,
    val foto: String? = null,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    val dataRegistro: LocalDateTime? = null,
    val situacao: String = "Cadastrado",
    val visitaAtualId: Long? = null,
    val podeEditar: Boolean = false,
    val temFoto: Boolean = false,
    val fotoUrl: String? = null,
    val fotoVersao: String? = null
) : Entidade {
    val referenciaDaFoto get() = referenciaDeFoto(fotoUrl, fotoVersao)
}

@Serializable
data class VisitanteDados(
    val nome: String,
    val documento: String,
    val telefone: String? = null,
    val email: String? = null,
    val foto: String? = null
)
