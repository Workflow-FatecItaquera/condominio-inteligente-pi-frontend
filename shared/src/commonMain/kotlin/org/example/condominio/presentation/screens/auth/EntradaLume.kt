package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import org.example.condominio.presentation.components.*

private val vantagens = listOf(
    Triple("building", "Para quem vive o condomínio", "Síndicos, moradores e porteiros no mesmo sistema."),
    Triple("link", "Um acesso, vários condomínios", "Troque de condomínio sem sair da conta."),
    Triple("gate", "Lume Access", "Automação de portaria com equipamento ativado.")
)

@Composable
private fun Institucional(modifier: Modifier) {
    BoxWithConstraints(modifier.background(CorAreia)) {
        // Em janelas baixas o texto se compacta para o cenário continuar aparecendo.
        val folgado = maxHeight >= 760.dp
        val apertado = maxHeight < 620.dp
        val intervalo = when { folgado -> 22.dp; apertado -> 12.dp; else -> 16.dp }
        val tituloTamanho = when { folgado -> 38.sp; apertado -> 28.sp; else -> 32.sp }
        // Altura do bloco de texto (com margens): o cenário ocupa só o que sobra abaixo dele.
        var alturaTexto by remember { mutableIntStateOf(0) }
        if (alturaTexto > 0) {
            CenarioCondominio(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                alturaMaxima = (maxHeight - with(LocalDensity.current) { alturaTexto.toDp() }).coerceAtLeast(0.dp)
            )
        }
        // wrapContentHeight: o verticalScroll repassa a altura mínima do painel ao filho, e a medição precisa da altura real.
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).wrapContentHeight(Alignment.Top)
            .onSizeChanged { alturaTexto = it.height }.padding(horizontal = 48.dp, vertical = if (apertado) 22.dp else 32.dp),
            verticalArrangement = Arrangement.spacedBy(intervalo)) {
            Marca()
            if (folgado) Spacer(Modifier.height(18.dp))
            Text("Gestão gratuita para o seu condomínio.", color = CorTexto, fontSize = tituloTamanho, lineHeight = tituloTamanho * 1.14f,
                letterSpacing = (-1).sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.widthIn(max = 430.dp))
            vantagens.forEach { (icone, titulo, texto) ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(if (apertado) 36.dp else 44.dp).background(CorTerracota, CircleShape), contentAlignment = Alignment.Center) { Icone(icone, CorFundo) }
                    Column(Modifier.widthIn(max = 380.dp)) {
                        Text(titulo, color = CorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        if (!apertado) Text(texto, color = CorTexto, fontSize = 14.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun Simbolo(expressao: Expressao, tamanho: Dp) {
    Box(Modifier.size(tamanho), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().border(1.dp, CorFundo.copy(alpha = .16f), CircleShape))
        Box(Modifier.fillMaxSize(.8f).background(CorFundo.copy(alpha = .06f), CircleShape).border(1.dp, CorFundo.copy(alpha = .3f), CircleShape))
        MascoteLume(expressao, Modifier.fillMaxSize(.68f), claro = true)
    }
}

@Composable
fun AcessoLume(
    titulo: String, descricao: String?, cadastro: Boolean, reacao: Expressao = Expressao.NORMAL,
    aoInicio: (() -> Unit)? = null, conteudo: @Composable () -> Unit
) {
    var senhaEmFoco by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize().background(CorFundo)) {
        val amplo = maxWidth >= 860.dp
        val altura = maxHeight
        Row(Modifier.fillMaxSize()) {
            if (amplo) Institucional(Modifier.weight(1f).fillMaxHeight())
            Box(Modifier.weight(1f).fillMaxHeight().background(DegradeLume)) {
                Box(Modifier.align(Alignment.TopEnd).offset(46.dp, (-52).dp).size(150.dp).background(CorFundo.copy(alpha = .09f), CircleShape))
                Box(Modifier.align(Alignment.BottomStart).offset((-60).dp, 55.dp).size(170.dp).background(CorAreia.copy(alpha = .12f), CircleShape))
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(
                        Modifier.widthIn(max = 460.dp).fillMaxWidth().heightIn(min = altura).padding(horizontal = 26.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                    ) {
                        aoInicio?.let { VoltarAoInicio(it) }
                        if (!amplo) Marca(true)
                        val simbolo = when { cadastro -> 96.dp; altura < 720.dp -> 132.dp; else -> 196.dp }
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Simbolo(if (senhaEmFoco) Expressao.SONO else if (cadastro) Expressao.FELIZ else reacao, simbolo)
                        }
                        Text(titulo, color = CorFundo, fontSize = 36.sp, lineHeight = 40.sp, letterSpacing = (-1).sp, fontWeight = FontWeight.ExtraBold)
                        descricao?.let { Text(it, color = CorFundo, fontSize = 15.sp, lineHeight = 21.sp) }
                        CompositionLocalProvider(LocalRotulo provides CorFundo, LocalFocoSenha provides { senhaEmFoco = it }) { conteudo() }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoltarAoInicio(acao: () -> Unit) {
    TextButton(onClick = acao, modifier = Modifier.mao(), colors = ButtonDefaults.textButtonColors(contentColor = CorFundo),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)) {
        Icone("back", CorFundo, Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Voltar ao início", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LinkDeAcesso(texto: String, acao: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TextButton(onClick = acao, modifier = Modifier.mao(), colors = ButtonDefaults.textButtonColors(contentColor = CorFundo)) {
            Text(texto, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BoasVindas(entrar: () -> Unit, cadastrar: () -> Unit, conhecer: () -> Unit) {
    AcessoLume("Crie sua conta", "Depois do cadastro, encontre o seu condomínio ou registre um novo.", false) {
        BotaoPrimario("Criar minha conta", cadastrar)
        BotaoSecundario("Entrar", entrar)
        LinkDeAcesso("Conhecer o Lume", conhecer)
    }
}

@Composable
fun Introducao(entrar: () -> Unit, cadastrar: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    val textos = listOf("Gestão" to " gratuita para qualquer condomínio.", "Reservas," to " visitantes e encomendas no mesmo sistema.",
        "Automação" to " opcional, com dispositivos vendidos à parte.")
    Pagina {
        Marca()
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            MascoteLume(listOf(Expressao.FELIZ, Expressao.DUVIDA, Expressao.SONO)[etapa], Modifier.fillMaxWidth().height(230.dp))
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = CorTerracota)) { append(textos[etapa].first) }
                append(textos[etapa].second)
            }, color = CorTexto, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 520.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                textos.indices.forEach { i ->
                    Box(Modifier.size(width = if (i == etapa) 24.dp else 8.dp, height = 8.dp).background(if (i == etapa) CorTerracota else CorAreia, CircleShape))
                }
            }
            Column(Modifier.widthIn(max = 380.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BotaoPrimario(if (etapa == 2) "Criar minha conta" else "Continuar", { if (etapa == 2) cadastrar() else etapa++ })
                BotaoSecundario("Já tenho conta", entrar)
            }
        }
    }
}
