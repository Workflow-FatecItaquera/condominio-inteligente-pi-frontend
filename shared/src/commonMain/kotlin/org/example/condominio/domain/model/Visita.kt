package org.example.condominio.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class PessoaDaVisita(
    val id: Long = 0,
    val nome: String = "",
    val documento: String = "",
    val foto: String? = null,
    val temFoto: Boolean = false,
    val fotoUrl: String? = null,
    val fotoVersao: String? = null
) {
    val referenciaDaFoto get() = referenciaDeFoto(fotoUrl, fotoVersao)
}

/** Autorização de entrada de um visitante em uma unidade. Datas em ISO-8601 UTC. */
@Serializable
data class Visita(
    override val id: Long? = null,
    val condominioId: Long = 0,
    val visitante: PessoaDaVisita = PessoaDaVisita(),
    val nome: String = "",
    val apartamentoId: Long = 0,
    val unidade: String = "",
    val autorizadoPor: String = "",
    val inicioPrevisto: String = "",
    val fimPrevisto: String = "",
    val status: String = "",
    /** Só chega para quem pode apresentá-lo; a portaria não o recebe. */
    val codigo: String? = null,
    val entradaEm: String? = null,
    val saidaEm: String? = null,
    val motivo: String? = null
) : Entidade

/** Dados mínimos para a portaria conferir quem é esperado no dia. */
@Serializable
data class VisitaEsperada(
    val id: Long,
    val visitanteId: Long = 0,
    val nome: String = "",
    val foto: String? = null,
    val unidade: String = "",
    val autorizadoPor: String = "",
    val inicioPrevisto: String = "",
    val fimPrevisto: String = "",
    val status: String = "",
    val entradaEm: String? = null,
    val saidaEm: String? = null,
    val temFoto: Boolean = false,
    val fotoUrl: String? = null,
    val fotoVersao: String? = null
) {
    val referenciaDaFoto get() = referenciaDeFoto(fotoUrl, fotoVersao)
}

@Serializable
data class NovaVisita(
    val visitanteId: Long,
    val apartamentoId: Long,
    val inicioPrevisto: String? = null,
    val fimPrevisto: String? = null
)

@Serializable
data class CodigoDeVisita(val codigo: String)

@Serializable
data class MotivoDeVisita(val motivo: String? = null)

fun statusDaVisita(status: String) = when (status) {
    "AUTORIZADA" -> "Autorizada"
    "ENTRADA_REGISTRADA" -> "No condomínio"
    "FINALIZADA" -> "Finalizada"
    "CANCELADA" -> "Cancelada"
    "RECUSADA" -> "Recusada"
    "EXPIRADA" -> "Expirada"
    else -> status
}
