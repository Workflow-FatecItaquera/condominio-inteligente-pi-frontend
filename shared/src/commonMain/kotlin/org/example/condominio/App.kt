package org.example.condominio

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.layout.safeDrawingPadding
import org.example.condominio.presentation.components.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import org.example.condominio.di.AppContainer
import org.example.condominio.navigation.NavegacaoCondominio
import org.example.condominio.presentation.components.CorFundo

@Composable
fun App(plataforma: Plataforma = Plataforma.DESKTOP) {
    MaterialTheme(colorScheme = lightColorScheme(primary = CorTerracota, secondary = CorTextoSecundario,
        surface = CorCampo, background = CorFundo, onSurface = CorTexto, outline = CorBorda)) {
        Surface(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            color = CorFundo
        ) {
            val container = viewModel { AppContainer() }
            CompositionLocalProvider(LocalPlataforma provides plataforma) { NavegacaoCondominio(container) }
        }
    }
}
