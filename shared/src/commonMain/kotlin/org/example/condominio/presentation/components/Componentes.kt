package org.example.condominio.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val CorFundo = Color(0xFFFDF6E4)
val CorAreia = Color(0xFFF5D7AF)
val CorCoral = Color(0xFFE25D44)
val CorTerracota = Color(0xFFB0413E)
val CorVermelho = Color(0xFF9B3331)
val CorTexto = Color(0xFF5A3C37)
val CorTextoSecundario = Color(0xFF795F54)
val CorBorda = Color(0xFFE7D6BD)
val CorCampo = Color(0xFFFFFBF2)
val LocalFocoSenha = compositionLocalOf<(Boolean) -> Unit> { {} }
val LocalRotulo = compositionLocalOf { CorTexto }

@Composable
fun TelaBase(titulo: String, subtitulo: String? = null, conteudo: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val amplo = maxWidth >= 780.dp
        Row(Modifier.widthIn(max = 1120.dp).fillMaxSize().padding(if (amplo) 32.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Cabecalho(titulo, subtitulo)
                Spacer(Modifier.height(14.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(CorCampo)
                    .border(1.dp, CorBorda, RoundedCornerShape(19.dp)).padding(18.dp)) { conteudo() }
            }
            if (amplo) GuiaLumi("Guia do Lumi", LocalServico.current?.guia.orEmpty(), Modifier.width(214.dp))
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
        Text(rotulo, color = LocalRotulo.current, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        val focoSenha = LocalFocoSenha.current
        var focado by remember { mutableStateOf(false) }
        val teclado = when {
            senha -> KeyboardType.Password
            rotulo.startsWith("E-mail") -> KeyboardType.Email
            rotulo.startsWith("Telefone") -> KeyboardType.Phone
            rotulo.startsWith("CPF") || rotulo.startsWith("CNPJ") -> KeyboardType.Number
            else -> KeyboardType.Text
        }
        BasicTextField(
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = rotulo }.onFocusChanged {
                focado=it.isFocused
                if (senha) focoSenha(it.isFocused)
            },
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
            value = valor,
            onValueChange = aoAlterar,
            enabled = habilitado,
            singleLine = true,
            visualTransformation = if (senha) PasswordVisualTransformation() else VisualTransformation.None,
            textStyle = androidx.compose.ui.text.TextStyle(color = CorTexto, fontSize = 14.sp),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(CorCampo)
                        .border(if(focado) 2.dp else 1.dp, if(focado) CorTerracota else CorBorda, RoundedCornerShape(13.dp)).heightIn(min=48.dp).padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Box(Modifier.weight(1f)) {
                        if (valor.isEmpty() && dica.isNotEmpty()) Text(dica, color = CorTextoSecundario, fontSize = 14.sp)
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
        Text(rotulo, color = LocalRotulo.current, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Box {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(CorCampo)
                    .border(1.dp, CorBorda, RoundedCornerShape(13.dp)).clickable { expandido = true }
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
    val acesso = LocalRotulo.current == CorFundo
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.buttonColors(containerColor = if (acesso) CorFundo else CorTerracota, contentColor = if (acesso) CorTerracota else Color.White)
    ) { Text(texto, fontSize = 14.sp) }
}

@Composable
fun BotaoSecundario(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier) {
    OutlinedButton(
        onClick = aoClicar,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = CorCampo, contentColor = CorTerracota)
    ) { Text(texto, fontSize = 14.sp) }
}

@Composable
fun BotaoExcluir(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier) {
    Button(
        onClick = aoClicar,
        modifier = modificador.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(13.dp),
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
                colors = ButtonDefaults.buttonColors(containerColor = if (perigo) CorVermelho else CorTerracota)
            ) { Text(textoConfirmar) }
        },
        dismissButton = { OutlinedButton(onClick = aoCancelar) { Text("Cancelar") } }
    )
}
