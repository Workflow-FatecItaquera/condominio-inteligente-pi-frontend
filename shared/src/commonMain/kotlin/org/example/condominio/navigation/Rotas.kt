package org.example.condominio.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.*
import org.example.condominio.presentation.config.Servico

@Serializable
enum class PaginaLume { BOAS_VINDAS, INTRO, LOGIN, CADASTRO, INICIO, SERVICOS, PERFIL, FINANCAS, LISTA, DETALHE, FORMULARIO, AGENDA, PRIMEIRO_ACESSO, APROVACOES, SEGURANCA, SITE_PUBLICO, CENTRAL_PORTARIA, EQUIPAMENTOS, COMO_FUNCIONA, DISPOSITIVOS }

@Serializable
data class Destino(
    val pagina: PaginaLume, val servicoId: String? = null, val id: Long? = null,
    val areaId: Long? = null, val inicio: String? = null, val fim: String? = null,
    /** Papel pretendido ao pedir acesso a um condomínio. */
    val perfil: String? = null
) : NavKey {
    val servico get() = Servico.entries.find { it.id == servicoId }
}

fun lista(s: Servico) = Destino(PaginaLume.LISTA, s.id)
fun detalhe(s: Servico, id: Long?) = Destino(PaginaLume.DETALHE, s.id, id)
fun formulario(s: Servico, id: Long? = null) = Destino(PaginaLume.FORMULARIO, s.id, id)

internal val configuracaoNavegacao = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) { subclass(Destino::class, Destino.serializer()) }
    }
}
