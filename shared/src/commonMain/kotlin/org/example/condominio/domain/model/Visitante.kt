package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

/** Pessoa cadastrada em um condomínio. A autorização de entrada é uma [Visita]. */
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
    /** Fotografia guardada no servidor; os bytes saem de [fotoUrl] com o token da sessão. */
    val temFoto: Boolean = false,
    val fotoUrl: String? = null,
    val fotoVersao: String? = null
) : Entidade {
    val referenciaDaFoto get() = referenciaDeFoto(fotoUrl, fotoVersao)
}

/** Corpo do cadastro e da edição: condomínio e autoria vêm da rota e da sessão. */
@Serializable
data class VisitanteDados(
    val nome: String,
    val documento: String,
    val telefone: String? = null,
    val email: String? = null,
    val foto: String? = null
)
