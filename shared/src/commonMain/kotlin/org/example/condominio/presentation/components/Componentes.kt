package org.example.condominio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val CorFundo = Color(0xFFF0EFEF)
val CorVerde = Color(0xFF4E795A)
val CorVermelho = Color(0xFF804747)
val CorTexto = Color(0xFF343434)
val CorTextoSecundario = Color(0xFF666666)
val CorBorda = Color(0xFFBDBBBB)
val CorCampo = Color(0xFFFFFFFF)

@Composable
fun TelaBase(titulo: String, subtitulo: String? = null, conteudo: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(CorFundo).padding(horizontal = 22.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.fillMaxWidth().width(520.dp)) {
            Text(titulo, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = CorTexto)
            if (!subtitulo.isNullOrBlank()) {
                Spacer(Modifier.height(5.dp))
                Text(subtitulo, fontSize = 13.sp, color = CorTextoSecundario)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(CorBorda))
            Spacer(Modifier.height(18.dp))
            conteudo()
        }
    }
}

@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    dica: String = "",
    senha: Boolean = false,
    habilitado: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(rotulo, color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(5.dp))
        BasicTextField(
            value = valor,
            onValueChange = aoAlterar,
            enabled = habilitado,
            singleLine = true,
            visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = androidx.compose.ui.text.TextStyle(color = CorTexto, fontSize = 14.sp),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(CorCampo)
                        .border(1.dp, CorBorda, RoundedCornerShape(5.dp)).padding(horizontal = 11.dp, vertical = 12.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        if (valor.isEmpty() && dica.isNotEmpty()) Text(dica, color = Color.Gray, fontSize = 14.sp)
                        inner()
                    }
                }
            }
        )
    }
}

@Composable
fun CampoSelecao(
    rotulo: String,
    valor: String,
    opcoes: List<Pair<String, String>>,
    aoSelecionar: (String) -> Unit,
    dica: String = "Selecione"
) {
    var expandido by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(rotulo, color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(5.dp))
        Box {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(5.dp)).background(CorCampo)
                    .border(1.dp, CorBorda, RoundedCornerShape(5.dp)).clickable { expandido = true }
                    .padding(horizontal = 11.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(opcoes.firstOrNull { it.first == valor }?.second ?: if (valor.isBlank()) dica else valor, fontSize = 14.sp, color = CorTexto)
                Text("▾", color = CorTextoSecundario)
            }
            DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                opcoes.forEach { opcao ->
                    DropdownMenuItem(
                        text = { Text(opcao.second) },
                        onClick = { aoSelecionar(opcao.first); expandido = false }
                    )
                }
            }
        }
    }
}

@Composable
fun CampoBooleano(rotulo: String, valor: String, aoAlterar: (String) -> Unit) {
    CampoSelecao(rotulo, valor, listOf("true" to "Sim / ativo", "false" to "Não / inativo"), aoAlterar)
}

@Composable
fun BotaoPrimario(texto: String, aoClicar: () -> Unit, habilitado: Boolean = true, modificador: Modifier = Modifier) {
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CorVerde)
    ) { Text(texto, fontSize = 14.sp) }
}

@Composable
fun BotaoSecundario(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier) {
    OutlinedButton(
        onClick = aoClicar,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = CorVerde)
    ) { Text(texto, fontSize = 14.sp) }
}

@Composable
fun BotaoExcluir(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier) {
    Button(
        onClick = aoClicar,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(5.dp),
        colors = ButtonDefaults.buttonColors(containerColor = CorVermelho)
    ) { Text(texto, fontSize = 14.sp) }
}

@Composable
fun MensagemDialogo(titulo: String, mensagem: String, aoFechar: () -> Unit, textoBotao: String = "Entendi") {
    AlertDialog(
        onDismissRequest = aoFechar,
        title = { Text(titulo) },
        text = { Text(mensagem) },
        confirmButton = { Button(onClick = aoFechar) { Text(textoBotao) } }
    )
}

@Composable
fun ConfirmarDialogo(
    titulo: String,
    mensagem: String,
    aoCancelar: () -> Unit,
    aoConfirmar: () -> Unit,
    textoConfirmar: String = "Confirmar",
    perigo: Boolean = false
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text(titulo) },
        text = { Text(mensagem) },
        confirmButton = {
            Button(
                onClick = aoConfirmar,
                colors = ButtonDefaults.buttonColors(containerColor = if (perigo) CorVermelho else CorVerde)
            ) { Text(textoConfirmar) }
        },
        dismissButton = { OutlinedButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
