package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer

@Serializable
data class Usuario(
    override val id: Long? = null,
    val nome: String = "",
    val cpf: String = "",
    val email: String? = null,
    val senha: String? = null,
    val telefone: String? = null,
    val foto: String? = null,
    @Serializable(with = LocalDateTimeLenientSerializer::class)
    @kotlinx.serialization.SerialName("dataRegistro")
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.json.JsonNames("dataCadastro")
    val dataCadastro: LocalDateTime? = null,
    val temFoto: Boolean = false,
    val fotoUrl: String? = null,
    val fotoVersao: String? = null
) : Entidade {
    val referenciaDaFoto: String? get() = referenciaDeFoto(fotoUrl, fotoVersao)
}

/** Morador ou porteiro que o síndico cadastra no próprio condomínio; o condomínio vai na rota. */
@Serializable
data class NovaPessoa(
    val nome: String,
    val cpf: String,
    val email: String,
    val senha: String,
    val papel: String,
    val telefone: String? = null,
    val apartamentoId: Long? = null
)
