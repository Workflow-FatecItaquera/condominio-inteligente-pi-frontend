package org.example.condominio

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.layout.safeDrawingPadding
import org.example.condominio.presentation.components.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
            val carregador = remember(container) { carregadorDeFoto(container.imagens) }
            // As fotografias guardadas na memória valem só para a sessão e o condomínio atuais.
            LaunchedEffect(container.sessao.token, container.sessao.condominio) { container.imagens.conferirContexto() }
            CompositionLocalProvider(LocalPlataforma provides plataforma, LocalCarregadorDeFoto provides carregador) {
                NavegacaoCondominio(container)
            }
        }
    }
}
