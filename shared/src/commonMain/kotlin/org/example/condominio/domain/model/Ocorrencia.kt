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
    /** Chave de [VISIBILIDADES]. Nula no envio: o servidor mantém a atual (ou restringe, na criação). */
    val visibilidade: String? = null,
    /** Vêm do servidor conforme a sessão; ignorados no envio. */
    val podeEditar: Boolean = false,
    val podeExcluir: Boolean = false,
    /** Administração do condomínio: altera o status. */
    val podeGerenciar: Boolean = false
) : Entidade

/** Quem enxerga a ocorrência além do autor e do síndico. */
val VISIBILIDADES = listOf(
    "RESTRITA" to "Somente autor e síndico",
    "PORTARIA" to "Autor, síndico e portaria",
    "CONDOMINIO" to "Todo o condomínio"
)

fun rotuloDaVisibilidade(chave: String?) = VISIBILIDADES.firstOrNull { it.first == chave }?.second ?: "Não informada"
