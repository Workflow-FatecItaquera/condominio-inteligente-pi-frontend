package org.example.condominio.presentation.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.example.condominio.presentation.config.Servico
import org.example.condominio.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

enum class Plataforma { ANDROID, DESKTOP, WEB }
val LocalPlataforma = staticCompositionLocalOf { Plataforma.DESKTOP }
val LocalServico = compositionLocalOf<Servico?> { null }

@Composable
fun Predios(modifier: Modifier) {
    Image(painterResource(Res.drawable.predios), null, modifier)
}

@Composable
fun Icone(nome: String, cor: Color = CorTerracota, modifier: Modifier = Modifier.size(22.dp)) {
    // O nome vem do menu do servidor: um ícone desconhecido não pode derrubar a tela.
    Icon(icones[nome] ?: icones.getValue("grid"), contentDescription = null, modifier = modifier, tint = cor)
}

@Composable
fun Marca(clara: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        MascoteLume(Expressao.NORMAL, Modifier.size(28.dp, 34.dp), claro=clara, animado=false)
        Text("Lumen", fontSize = 26.sp, letterSpacing = (-1.5).sp, fontWeight = FontWeight.ExtraBold, color = if (clara) CorFundo else CorTexto)
    }
}

@Composable
fun Legenda(texto: String, cor: Color = CorTerracota) {
    Text(texto.uppercase(), fontSize = 10.sp, letterSpacing = 1.55.sp, fontWeight = FontWeight.Bold, color = cor)
}

@Composable
fun Cabecalho(titulo: String, descricao: String? = null, categoria: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        categoria?.let { Legenda(it) }
        Text(titulo, fontWeight = FontWeight.Bold, color = CorTexto, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-1.2).sp)
        descricao?.let { Text(it, fontSize = 15.sp, lineHeight = 21.sp, color = CorTextoSecundario) }
    }
}

@Composable
fun Secao(texto: String) {
    Text(texto, fontSize = 20.sp, lineHeight = 24.sp, color = CorTexto, fontWeight = FontWeight.Bold)
}

@Composable
fun Painel(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    val forma = RoundedCornerShape(17.dp)
    Column(modifier.clip(forma).background(CorCampo).border(1.dp, CorBorda, forma).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = conteudo)
}

@Composable
fun GuiaLumi(titulo: String, texto: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(19.dp)).background(CorAreia).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Legenda(titulo)
        MascoteLume(Expressao.DUVIDA, Modifier.align(Alignment.CenterHorizontally).size(65.dp, 88.dp))
        Text(texto, color = CorTexto, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
fun Pagina(conteudo: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val margem = when { maxWidth < 600.dp -> 16.dp; LocalPlataforma.current==Plataforma.DESKTOP -> 24.dp; else -> 36.dp }
        Column(Modifier.widthIn(max = 1160.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(margem),
            verticalArrangement = Arrangement.spacedBy(16.dp), content = conteudo)
    }
}

@Composable
fun <T> Grade(itens: List<T>, largura: Int = 155, conteudo: @Composable (T) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val colunas = ((maxWidth.value + 10) / (largura + 10)).toInt().coerceIn(1, minOf(4, itens.size.coerceAtLeast(1)))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itens.chunked(colunas).forEach { linha ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    linha.forEach { item -> Box(Modifier.weight(1f)) { conteudo(item) } }
                    repeat(colunas - linha.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun Atalho(titulo: String, icone: String, acao: () -> Unit, detalhe: String? = null) {
    val forma = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().clip(forma).background(CorCampo).border(1.dp, CorBorda, forma)
        .clickable(onClick = acao).padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(35.dp).background(Color(0xFFF8E8D1), RoundedCornerShape(11.dp)), contentAlignment = Alignment.Center) { Icone(icone) }
        Text(titulo, color = CorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        detalhe?.let { Text(it, color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp) }
    }
}

@Composable
fun Destaque(categoria: String, titulo: String, link: String, acao: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
        .background(Brush.linearGradient(listOf(Color(0xFFF8DFBB), Color(0xFFF1CFA5))))
        .clickable(onClick = acao).padding(22.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Legenda(categoria)
            Text(titulo, color = CorTexto, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp)
            Text("$link  →", color = CorTexto, fontSize = 14.sp)
        }
        Box(Modifier.size(100.dp,118.dp),contentAlignment=Alignment.Center){
            Box(Modifier.size(90.dp).background(Color(0x33FFF9ED),RoundedCornerShape(50)).border(1.dp,Color(0xFFD7B48D),RoundedCornerShape(50)))
            MascoteLume(Expressao.FELIZ,Modifier.size(81.dp,110.dp))
        }
    }
}

@Composable
fun Linha(titulo: String, detalhe: String, icone: String, acao: () -> Unit) {
    val forma = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().clip(forma).background(CorCampo).border(1.dp, CorBorda, forma)
        .clickable(onClick = acao).padding(14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icone(icone)
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.SemiBold, color = CorTexto)
            Text(detalhe, color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icone("arrow", CorTextoSecundario, Modifier.size(16.dp))
    }
}
