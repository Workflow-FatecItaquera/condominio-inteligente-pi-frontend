package org.example.condominio.presentation.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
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
        Text("lume.", fontSize = 26.sp, letterSpacing = (-1.5).sp, fontWeight = FontWeight.ExtraBold, color = if (clara) CorFundo else CorTexto)
    }
}

@Composable
fun Legenda(texto: String, cor: Color = CorTerracota) {
    Text(texto.uppercase(), fontSize = 10.sp, letterSpacing = 1.55.sp, fontWeight = FontWeight.Bold, color = cor)
}

@Composable
fun Cabecalho(titulo: String, descricao: String? = null, contexto: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        contexto?.let { Text(it, fontSize = 13.sp, color = CorTextoSecundario) }
        Text(titulo, fontWeight = FontWeight.ExtraBold, color = CorTexto, fontSize = 30.sp, lineHeight = 35.sp, letterSpacing = (-1).sp)
        descricao?.let { Text(it, fontSize = 15.sp, lineHeight = 21.sp, color = CorTextoSecundario) }
    }
}

@Composable
fun Secao(texto: String) {
    Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Box(Modifier.size(5.dp, 20.dp).background(CorCoral, RoundedCornerShape(50)))
        Text(texto, fontSize = 19.sp, lineHeight = 24.sp, color = CorTexto, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Painel(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    val forma = RoundedCornerShape(17.dp)
    Column(modifier.clip(forma).background(CorCampo).border(1.dp, CorBorda, forma).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = conteudo)
}

@Composable
fun GuiaLumi(texto: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(19.dp)).background(CorAreia).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

/** Duas colunas em telas largas; nas estreitas, a segunda vem logo abaixo da primeira. */
@Composable
fun DuasColunas(principal: @Composable ColumnScope.() -> Unit, lateral: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 760.dp) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Column(Modifier.weight(.6f), verticalArrangement = Arrangement.spacedBy(12.dp), content = principal)
            Column(Modifier.weight(.4f), verticalArrangement = Arrangement.spacedBy(12.dp), content = lateral)
        } else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { principal(); lateral() }
    }
}

/** Um grupo de informações com título; os pares rótulo e valor se distribuem conforme a largura. */
@Composable
fun GrupoDeDados(titulo: String, dados: List<Pair<String, String>>) {
    Painel(Modifier.fillMaxWidth()) {
        if (titulo.isNotBlank()) Text(titulo, color = CorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Grade(dados, 200) { (rotulo, valor) ->
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(rotulo, color = CorTextoSecundario, fontSize = 12.sp)
                SelectionContainer { Text(valor, color = CorTexto, fontSize = 15.sp, lineHeight = 20.sp) }
            }
        }
    }
}

@Composable
fun <T> Grade(itens: List<T>, largura: Int = 155, alturaIgual: Boolean = false, conteudo: @Composable (T) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val colunas = ((maxWidth.value + 10) / (largura + 10)).toInt().coerceIn(1, minOf(4, itens.size.coerceAtLeast(1)))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itens.chunked(colunas).forEach { linha ->
                // alturaIgual exige conteúdo sem BoxWithConstraints (medida intrínseca).
                val altura = if (alturaIgual) Modifier.height(IntrinsicSize.Max) else Modifier
                Row(Modifier.fillMaxWidth().then(altura), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    linha.forEach { item ->
                        val celula = if (alturaIgual) Modifier.weight(1f).fillMaxHeight() else Modifier.weight(1f)
                        Box(celula, propagateMinConstraints = alturaIgual) { conteudo(item) }
                    }
                    repeat(colunas - linha.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun SeloDoIcone(icone: String, fundo: Color, cor: Color) {
    Box(Modifier.size(40.dp).background(fundo, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icone(icone, cor) }
}

@Composable
fun Atalho(titulo: String, icone: String, acao: () -> Unit, detalhe: String? = null) {
    Column(Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorAreiaClara, acao = acao).heightIn(min = 108.dp).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        SeloDoIcone(icone, CorTerracota, CorFundo)
        Text(titulo, color = CorTexto, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
        detalhe?.let { Text(it, color = CorTexto, fontSize = 13.sp, lineHeight = 18.sp) }
    }
}

@Composable
fun Indicador(valor: String, rotulo: String, icone: String, acao: () -> Unit) {
    Row(Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorTexto, CorTexto, acao).heightIn(min = 92.dp).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        SeloDoIcone(icone, CorAreia, CorTexto)
        Column(Modifier.weight(1f)) {
            Text(valor, color = CorFundo, fontSize = if (valor.length > 8) 18.sp else 26.sp, fontWeight = FontWeight.ExtraBold)
            Text(rotulo, color = CorAreia, fontSize = 13.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
fun AcaoRapida(titulo: String, icone: String, acao: () -> Unit) {
    Row(Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorTerracota, CorTerracota, acao).heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SeloDoIcone(icone, CorFundo, CorTerracota)
        Text(titulo, Modifier.weight(1f), color = CorFundo, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold)
        Icone("arrow", CorFundo, Modifier.size(16.dp))
    }
}

@Composable
fun Destaque(titulo: String, link: String, estado: String? = null, acao: () -> Unit) {
    val forma = RoundedCornerShape(22.dp)
    Row(Modifier.fillMaxWidth().clip(forma).background(DegradeLume).mao().clickable(onClick = acao).padding(22.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            estado?.let { Text(it, color = CorAreia, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            Text(titulo, color = CorFundo, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, lineHeight = 31.sp)
            Box(Modifier.clip(RoundedCornerShape(50)).background(CorFundo).padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(link, color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Box(Modifier.size(96.dp,116.dp),contentAlignment=Alignment.Center){
            Box(Modifier.size(92.dp).background(Color(0x22FFF9ED),RoundedCornerShape(50)).border(1.dp,Color(0x55FFF9ED),RoundedCornerShape(50)))
            MascoteLume(Expressao.FELIZ,Modifier.size(78.dp,106.dp),claro=true)
        }
    }
}

@Composable
fun Linha(titulo: String, detalhe: String, icone: String, acao: () -> Unit) {
    Row(Modifier.fillMaxWidth().superficieClicavel(RoundedCornerShape(14.dp), CorCampo, acao = acao).heightIn(min = 64.dp).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        SeloDoIcone(icone, CorAreia, CorTexto)
        Column(Modifier.weight(1f)) {
            Text(titulo, fontWeight = FontWeight.Bold, color = CorTexto, fontSize = 15.sp)
            Text(detalhe, color = CorTextoSecundario, fontSize = 13.sp, lineHeight = 18.sp)
        }
        Icone("arrow", CorTerracota, Modifier.size(16.dp))
    }
}
