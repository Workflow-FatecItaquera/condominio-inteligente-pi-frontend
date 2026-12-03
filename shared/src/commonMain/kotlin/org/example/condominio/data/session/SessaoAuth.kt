package org.example.condominio.data.session

import androidx.compose.runtime.*
import kotlin.io.encoding.Base64
import kotlinx.serialization.json.*
import org.example.condominio.data.remote.ApiException

enum class Papel(val titulo: String) {
    MORADOR("Morador"), PORTARIA("Portaria"), SINDICO("Síndico"), ADMIN("Administrador")
}

data class Conta(val email: String, val papeis: List<Papel>, val nome: String? = null)

internal fun contaDoToken(token: String): Conta {
    val conta = runCatching {
        val partes = token.split('.')
        require(partes.size == 3)
        val payload = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
            .decode(partes[1]).decodeToString()
        val claims = Json.parseToJsonElement(payload).jsonObject
        val email = (claims["email"] ?: claims.getValue("sub")).jsonPrimitive.content
        val autorizados = claims.getValue("roles").jsonArray.map { it.jsonPrimitive.content.removePrefix("ROLE_") }
        val papeis = Papel.entries.reversed().filter { it.name in autorizados }
        require(email.isNotBlank() && papeis.isNotEmpty())
        Conta(email, papeis)
    }
    return conta.getOrElse { throw ApiException("O servidor não informou um perfil de acesso reconhecido.") }
}

class SessaoAuth {
    var token by mutableStateOf<String?>(null)
        private set
    var conta by mutableStateOf<Conta?>(null)
        private set
    var papel by mutableStateOf<Papel?>(null)
        private set
    val autenticado get() = token != null

    fun iniciar(novoToken: String, nome: String? = null) {
        val identidade = contaDoToken(novoToken).copy(nome = nome)
        conta = identidade
        papel = identidade.papeis.first()
        token = novoToken
    }

    fun selecionar(novo: Papel) {
        if (novo in conta?.papeis.orEmpty()) papel = novo
    }

    fun encerrar() {
        token = null
        conta = null
        papel = null
    }
}
