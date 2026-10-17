package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import org.example.condominio.presentation.components.MensagemDialogo
import org.example.condominio.presentation.components.TelaBase

@Composable
fun CadastroPublicoScreen(aoVoltar: () -> Unit) {
    var nome by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var mostrarAviso by remember { mutableStateOf(false) }

    TelaBase("Criar conta", "Cadastro de morador") {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            CampoTexto("Nome", nome, { nome = it }, "Nome completo")
            CampoTexto("CPF", cpf, { cpf = it.filter(Char::isDigit) }, "11 números")
            CampoTexto("E-mail", email, { email = it }, "nome@exemplo.com")
            CampoTexto("Senha", senha, { senha = it }, "Sua senha", senha = true)
            CampoTexto("Telefone (opcional)", telefone, { telefone = it }, "Com DDD")
            BotaoPrimario("Cadastrar", aoClicar = { mostrarAviso = true })
            BotaoSecundario("Voltar ao login", aoClicar = aoVoltar)
            Text(
                "Tela demonstrativa. Nenhum dado é enviado ou armazenado.",
                fontSize = 12.sp,
                color = CorTextoSecundario
            )
        }
    }

    if (mostrarAviso) {
        MensagemDialogo(
            titulo = "Somente interface",
            mensagem = "Este formulário demonstra a tela em Compose. Os dados não foram enviados nem salvos.",
            aoFechar = { mostrarAviso = false }
        )
    }
}
