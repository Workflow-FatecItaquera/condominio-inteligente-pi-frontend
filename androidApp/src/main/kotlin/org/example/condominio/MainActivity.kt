package org.example.condominio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.session.manterSessaoNoAndroid

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // No emulador Android, o "localhost" do computador é acessado por 10.0.2.2.
        ApiConfig.baseUrl = ApiConfig.URL_EMULADOR_ANDROID
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        manterSessaoNoAndroid(this)

        setContent {
            App(org.example.condominio.presentation.components.Plataforma.ANDROID)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(org.example.condominio.presentation.components.Plataforma.ANDROID)
}
