package org.example.condominio

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "condominio-inteligente-pi-frontend",
    ) {
        App()
    }
}