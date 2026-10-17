package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.BotaoPrimario
import org.example.condominio.presentation.components.BotaoSecundario
import org.example.condominio.presentation.components.CampoTexto
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.TelaBase

@Composable
fun LoginScreen(aoEntrar: () -> Unit, aoCriarConta: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }

    TelaBase("Login", "Condomínio Inteligente") {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            CampoTexto("E-mail", email, { email = it }, "Insira seu e-mail")
            CampoTexto("Senha", senha, { senha = it }, "Insira sua senha", senha = true)
            BotaoPrimario("Entrar", aoClicar = aoEntrar)
            Spacer(Modifier.height(3.dp))
            BotaoSecundario("Criar conta de morador", aoClicar = aoCriarConta)
            Text(
                "Tela demonstrativa desenvolvida com Compose. Os campos não autenticam nem enviam dados.",
                modifier = Modifier.padding(top = 4.dp),
                fontSize = 12.sp,
                color = CorTextoSecundario
            )
        }
    }
}
