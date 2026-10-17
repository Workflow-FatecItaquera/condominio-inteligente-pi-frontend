package org.example.condominio.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
data object RotaLogin : NavKey

@Serializable
data object RotaHome : NavKey

@Serializable
data class RotaModulo(val moduloId: String) : NavKey

internal val configuracaoNavegacao = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(RotaLogin::class, RotaLogin.serializer())
            subclass(RotaHome::class, RotaHome.serializer())
            subclass(RotaModulo::class, RotaModulo.serializer())
        }
    }
}
