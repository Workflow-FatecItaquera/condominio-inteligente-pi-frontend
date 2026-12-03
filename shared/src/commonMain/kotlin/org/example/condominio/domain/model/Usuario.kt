package org.example.condominio.domain.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.LocalDateTimeLenientSerializer
import org.example.condominio.data.remote.StringOuListaSerializer

@Serializable
data class Usuario(
    override val id: Long? = null,
    val nome: String = "",
    val cpf: String = "",
    val email: String? = null,
    val senha: String? = null,
    val telefone: String? = null,
    val foto: String? = null,
    /** "ADMIN" ou "USUARIO". Os papéis de cada condomínio ficam nos vínculos. */
    val papelGlobal: String? = null,
    @Serializable(with = StringOuListaSerializer::class)
    val papeis: String? = null,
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
