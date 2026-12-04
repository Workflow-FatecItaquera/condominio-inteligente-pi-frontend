package org.example.condominio

import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    remember { org.example.condominio.data.session.manterSessaoNoDesktop() }
    Window(
        icon = remember {
            val bytes = checkNotNull(Thread.currentThread().contextClassLoader.getResourceAsStream("lume.png")).use { it.readBytes() }
            BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap())
        },
        onCloseRequest = ::exitApplication,
        title = "Lume · Condomínio Inteligente",
        state = androidx.compose.ui.window.rememberWindowState(width = 1100.dp, height = 760.dp),
    ) {
        App()
    }
}
