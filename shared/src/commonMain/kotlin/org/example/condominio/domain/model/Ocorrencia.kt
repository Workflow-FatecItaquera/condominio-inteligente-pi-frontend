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
    val criadaEm: LocalDateTime? = null,
    val visibilidade: String? = null,
    val podeEditar: Boolean = false,
    val podeExcluir: Boolean = false,
    val podeGerenciar: Boolean = false
) : Entidade

val VISIBILIDADES = listOf(
    "RESTRITA" to "Somente autor e síndico",
    "PORTARIA" to "Autor, síndico e portaria",
    "CONDOMINIO" to "Todo o condomínio"
)

fun rotuloDaVisibilidade(chave: String?) = VISIBILIDADES.firstOrNull { it.first == chave }?.second ?: "Não informada"
