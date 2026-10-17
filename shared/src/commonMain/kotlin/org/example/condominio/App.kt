package org.example.condominio

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.example.condominio.navigation.NavegacaoCondominio
import org.example.condominio.presentation.components.CorFundo

@Composable
@androidx.compose.ui.tooling.preview.Preview
fun App() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = CorFundo
        ) {
            NavegacaoCondominio()
        }
    }
}
