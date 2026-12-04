package org.example.condominio.data.session

import androidx.compose.runtime.*
import kotlin.io.encoding.Base64
import kotlinx.serialization.json.*
import org.example.condominio.data.remote.ApiException

/** Perfis locais: valem no condomínio do vínculo. PORTARIA aparece para a pessoa como "Porteiro". */
enum class Papel(val titulo: String) {
    MORADOR("Morador"), PORTARIA("Porteiro"), SINDICO("Síndico")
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
    /** Condomínio em uso. Os papéis disponíveis sempre se referem a ele. */
    var condominio by mutableStateOf<Long?>(null)
        private set
    val autenticado get() = token != null

    fun iniciar(novoToken: String, nome: String? = null) {
        val identidade = contaDoToken(novoToken).copy(nome = nome)
        condominio = null
        conta = identidade
        papel = identidade.papeis.first()
        token = novoToken
    }

    fun selecionar(novo: Papel) {
        if (novo in conta?.papeis.orEmpty()) papel = novo
    }

    /** Troca de condomínio: os papéis anteriores deixam de valer. Quem decide o acesso é o servidor. */
    fun usarCondominio(id: Long?, papeis: List<Papel>) {
        val atual = conta ?: return
        val validos = Papel.entries.reversed().filter { it in papeis }.ifEmpty { listOf(Papel.MORADOR) }
        val trocou = id != condominio
        condominio = id
        if (validos != atual.papeis) conta = atual.copy(papeis = validos)
        if (trocou || papel !in validos) papel = validos.first()
    }

    fun encerrar() {
        condominio = null
        token = null
        conta = null
        papel = null
    }
}
