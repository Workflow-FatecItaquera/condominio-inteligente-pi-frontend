package org.example.condominio.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import org.example.condominio.presentation.config.modules.todosModulos
import org.example.condominio.presentation.screens.auth.LoginScreen
import org.example.condominio.presentation.screens.crud.CrudScreen
import org.example.condominio.presentation.screens.home.HomeScreen

@Composable
fun NavegacaoCondominio() {
    val backStack = rememberNavBackStack(configuracaoNavegacao, RotaLogin)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        },
        entryProvider = entryProvider {
            entry<RotaLogin> {
                LoginScreen(
                    aoEntrar = {
                        backStack.clear()
                        backStack.add(RotaHome)
                    },
                    aoCriarConta = {}
                )
            }

            entry<RotaHome> {
                HomeScreen(
                    aoAbrirModulo = { modulo ->
                        backStack.add(RotaModulo(modulo.id))
                    },
                    aoSair = {
                        backStack.clear()
                        backStack.add(RotaLogin)
                    }
                )
            }

            entry<RotaModulo> { rota ->
                val modulo = todosModulos.firstOrNull { it.id == rota.moduloId }
                if (modulo == null) {
                    Text("Módulo não encontrado")
                } else {
                    CrudScreen(
                        modulo = modulo,
                        aoVoltar = { voltar(backStack) }
                    )
                }
            }
        }
    )
}

private fun voltar(backStack: MutableList<NavKey>) {
    if (backStack.size > 1) {
        backStack.removeAt(backStack.lastIndex)
    }
}
