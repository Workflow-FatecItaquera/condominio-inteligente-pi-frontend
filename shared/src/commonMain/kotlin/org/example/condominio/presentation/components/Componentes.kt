package org.example.condominio.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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
            if (amplo) GuiaLumi(LocalServico.current?.guia.orEmpty(), Modifier.width(214.dp))
        }
    }
}

@Composable
fun RotuloDoCampo(rotulo: String) {
    Text(rotulo, color = LocalRotulo.current, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun MensagemDeCampo(texto: String) {
    val escuro = LocalRotulo.current == CorFundo
    Row(
        Modifier.fillMaxWidth().clip(FormaCampo).background(if (escuro) CorErroSuave else Color.Transparent)
            .padding(horizontal = if (escuro) 10.dp else 2.dp, vertical = if (escuro) 6.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icone("alert", CorVermelho, Modifier.size(15.dp))
        Text(texto, color = CorVermelho, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    dica: String = "",
    senha: Boolean = false,
    habilitado: Boolean = true,
    erro: String? = null,
    mascara: VisualTransformation? = null,
    aoConcluir: (() -> Unit)? = null,
    teclado: KeyboardType? = null,
    limite: Int? = null
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RotuloDoCampo(rotulo)
        val focoSenha = LocalFocoSenha.current
        var focado by remember { mutableStateOf(false) }
        var visivel by remember { mutableStateOf(false) }
        val longo = !senha && listOf("Descrição", "Observa", "Motivo", "Resposta").any { rotulo.startsWith(it) }
        val tipoDoTeclado = teclado ?: when {
            senha -> KeyboardType.Password
            rotulo.startsWith("E-mail") -> KeyboardType.Email
            rotulo.startsWith("Telefone") -> KeyboardType.Phone
            rotulo.startsWith("CPF") || rotulo.startsWith("CNPJ") -> KeyboardType.Number
            else -> KeyboardType.Text
        }
        val estilo = TextStyle(color = CorTexto, fontSize = 15.sp, lineHeight = 20.sp)
        BasicTextField(
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = rotulo }.onFocusChanged {
                focado=it.isFocused
                if (senha) focoSenha(it.isFocused)
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = tipoDoTeclado,
                capitalization = if (rotulo.startsWith("Nome")) KeyboardCapitalization.Words else KeyboardCapitalization.Unspecified,
                // "Próximo" leva ao campo seguinte; no último campo, "Concluir" executa a ação da tela.
                imeAction = when { longo -> ImeAction.Default; aoConcluir != null -> ImeAction.Done; else -> ImeAction.Next }
            ),
            keyboardActions = KeyboardActions(onDone = { aoConcluir?.invoke() }),
            value = valor,
            onValueChange = { novo ->
                // No limite, digitar não tem efeito; um texto colado é aceito até onde couber.
                if (limite == null || novo.length <= limite || novo.length < valor.length) aoAlterar(novo)
                else if (novo.length - valor.length > 1) aoAlterar(novo.take(limite))
            },
            enabled = habilitado,
            singleLine = !longo,
            minLines = if (longo) 3 else 1,
            visualTransformation = when {
                senha && !visivel -> PasswordVisualTransformation()
                else -> mascara ?: VisualTransformation.None
            },
            textStyle = estilo,
            cursorBrush = SolidColor(CorTerracota),
            decorationBox = { inner ->
                val contorno = when { erro != null -> CorVermelho; focado -> CorTerracota; else -> CorBordaCampo }
                Row(
                    modifier = Modifier.fillMaxWidth().clip(FormaCampo).background(if (habilitado) CorCampo else CorAreiaSuave)
                        .border(if (focado || erro != null) 2.dp else 1.dp, contorno, FormaCampo).heightIn(min = 48.dp)
                        .padding(start = 14.dp, end = if (senha) 4.dp else 14.dp,
                            top = if (longo) 13.dp else 0.dp, bottom = if (longo) 13.dp else 0.dp),
                    verticalAlignment = if (longo) Alignment.Top else Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.weight(1f), contentAlignment = if (longo) Alignment.TopStart else Alignment.CenterStart) {
                        if (valor.isEmpty() && dica.isNotEmpty()) Text(dica, style = estilo, color = CorTextoSecundario, maxLines = if (longo) 3 else 1)
                        inner()
                    }
                    if (senha) Box(
                        Modifier.clip(FormaCampo).mao().clickable { visivel = !visivel }.heightIn(min = 44.dp).padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(if (visivel) "Ocultar" else "Mostrar", color = CorTerracota, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        )
        erro?.let { MensagemDeCampo(it) }
        if (longo && limite != null) Text("${valor.length}/$limite", Modifier.align(Alignment.End),
            color = LocalRotulo.current, fontSize = 12.sp)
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
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RotuloDoCampo(rotulo)
        Box {
            Row(
                modifier = Modifier.fillMaxWidth().superficieClicavel(FormaCampo, CorCampo, CorBordaCampo) { expandido = true }
                    .heightIn(min = 48.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val escolhido = opcoes.firstOrNull { it.first == valor }?.second
                Text(escolhido ?: valor.ifBlank { dica }, Modifier.weight(1f), fontSize = 15.sp, lineHeight = 20.sp,
                    color = if (escolhido == null && valor.isBlank()) CorTextoSecundario else CorTexto)
                Icone("arrow", CorTerracota, Modifier.size(16.dp).rotate(if (expandido) -90f else 90f))
            }
            DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                opcoes.forEach { opcao ->
                    val marcado = opcao.first == valor
                    DropdownMenuItem(
                        text = { Text(opcao.second, fontWeight = if (marcado) FontWeight.Bold else FontWeight.Normal) },
                        modifier = Modifier.background(if (marcado) CorAreiaClara else Color.Transparent).mao(),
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
    val carregando = !habilitado && (texto.endsWith("…") || texto.endsWith("..."))
    val fonte = remember { MutableInteractionSource() }
    val sobre by fonte.collectIsHoveredAsState()
    val foco by fonte.collectIsFocusedAsState()
    val base = if (acesso) CorTexto else CorTerracota
    Button(
        onClick = aoClicar,
        enabled = habilitado,
        interactionSource = fonte,
        modifier = modificador.fillMaxWidth().heightIn(min = 48.dp).mao(habilitado),
        shape = FormaBotao,
        border = if (foco) BorderStroke(3.dp, if (acesso) CorAreia else CorTexto) else null,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (sobre) lerp(base, Color.Black, .16f) else base, contentColor = CorFundo,
            disabledContainerColor = if (carregando) base.copy(alpha = .8f) else CorBorda,
            disabledContentColor = if (carregando) CorFundo else CorTextoSecundario
        )
    ) {
        if (carregando) {
            CircularProgressIndicator(Modifier.size(18.dp), color = CorFundo, strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

@Composable
fun BotaoSecundario(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier, habilitado: Boolean = true) {
    val acesso = LocalRotulo.current == CorFundo
    val fonte = remember { MutableInteractionSource() }
    val sobre by fonte.collectIsHoveredAsState()
    val foco by fonte.collectIsFocusedAsState()
    val contorno = if (acesso) CorFundo else CorTerracota
    OutlinedButton(
        onClick = aoClicar,
        enabled = habilitado,
        interactionSource = fonte,
        modifier = modificador.fillMaxWidth().heightIn(min = 48.dp).mao(habilitado),
        shape = FormaBotao,
        border = BorderStroke(if (foco) 3.dp else 1.5.dp,
            if (!habilitado) CorBorda else if (acesso || foco || sobre) contorno else contorno.copy(alpha = .55f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (acesso) CorFundo.copy(alpha = if (sobre) .18f else .06f) else if (sobre) CorAreiaClara else CorCampo,
            contentColor = if (acesso) CorFundo else CorTerracota,
            disabledContentColor = CorTextoSecundario
        )
    ) { Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center) }
}

@Composable
fun BotaoExcluir(texto: String, aoClicar: () -> Unit, modificador: Modifier = Modifier) {
    Button(
        onClick = aoClicar,
        modifier = modificador.fillMaxWidth().heightIn(min = 48.dp).mao(),
        shape = FormaBotao,
        colors = ButtonDefaults.buttonColors(containerColor = CorVermelho, contentColor = Color.White)
    ) {
        Icon(Icons.Filled.Delete, null, Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(texto, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun MensagemDialogo(titulo: String, mensagem: String, aoFechar: () -> Unit, textoBotao: String = "Entendi") {
    DialogoLume(titulo, mensagem, tipoDoAviso(titulo, mensagem), aoFechar, {
        Button(onClick = aoFechar, modifier = Modifier.heightIn(min = 44.dp).mao(), shape = FormaBotao) { Text(textoBotao) }
    })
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
    val tipo = when {
        perigo -> TipoAviso.ATENCAO
        titulo.contains("portão", ignoreCase = true) || titulo.contains("abertura", ignoreCase = true) -> TipoAviso.PORTAO
        else -> TipoAviso.CONFIRMACAO
    }
    DialogoLume(titulo, mensagem, tipo, aoCancelar, {
        Button(
            onClick = aoConfirmar,
            modifier = Modifier.heightIn(min = 44.dp).mao(),
            shape = FormaBotao,
            colors = ButtonDefaults.buttonColors(containerColor = if (perigo) CorVermelho else CorTerracota, contentColor = Color.White)
        ) { Text(textoConfirmar) }
    }) {
        OutlinedButton(onClick = aoCancelar, modifier = Modifier.heightIn(min = 44.dp).mao(), shape = FormaBotao,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CorTexto)) { Text("Cancelar") }
    }
}
