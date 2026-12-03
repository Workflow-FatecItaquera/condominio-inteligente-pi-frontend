package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import org.example.condominio.presentation.components.*

private val vantagens = listOf(
    Triple("building", "Gestão gratuita", "Crie sua conta e cadastre ou encontre o seu condomínio."),
    Triple("link", "Um acesso, vários condomínios", "Alterne entre os vínculos e papéis autorizados."),
    Triple("gate", "Lume Access", "Automação de portaria quando houver equipamento ativado.")
)

/** Área institucional das telas largas. */
@Composable
private fun Institucional(modifier: Modifier) {
    BoxWithConstraints(modifier.background(CorAreia)) {
        val alto = maxHeight >= 700.dp
        if (alto) Predios(Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = 140.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 48.dp, vertical = 36.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)) {
            Marca()
            Spacer(Modifier.height(if (alto) 26.dp else 0.dp))
            Legenda("Gestão · Convivência · Automação")
            Text("Uma plataforma aberta para a vida em condomínio.", color = CorTexto, fontSize = 38.sp, lineHeight = 43.sp,
                letterSpacing = (-1.2).sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.widthIn(max = 460.dp))
            vantagens.forEach { (icone, titulo, texto) ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(CorTerracota, CircleShape), contentAlignment = Alignment.Center) { Icone(icone, CorFundo) }
                    Column(Modifier.widthIn(max = 380.dp)) {
                        Text(titulo, color = CorTexto, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(texto, color = CorTexto, fontSize = 14.sp, lineHeight = 19.sp)
                    }
                }
            }
        }
    }
}

/** Mascote com os anéis e círculos das referências de entrada. */
@Composable
private fun Simbolo(expressao: Expressao, tamanho: Dp) {
    Box(Modifier.size(tamanho), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().border(1.dp, CorFundo.copy(alpha = .16f), CircleShape))
        Box(Modifier.fillMaxSize(.8f).background(CorFundo.copy(alpha = .06f), CircleShape).border(1.dp, CorFundo.copy(alpha = .3f), CircleShape))
        MascoteLume(expressao, Modifier.fillMaxSize(.68f), claro = true)
    }
}

@Composable
fun AcessoLume(titulo: String, descricao: String, cadastro: Boolean, reacao: Expressao = Expressao.NORMAL, conteudo: @Composable () -> Unit) {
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
                        if (!amplo) Marca(true)
                        val simbolo = when { cadastro -> 96.dp; altura < 720.dp -> 132.dp; else -> 196.dp }
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Simbolo(if (senhaEmFoco) Expressao.SONO else if (cadastro) Expressao.FELIZ else reacao, simbolo)
                        }
                        Text(titulo, color = CorFundo, fontSize = 36.sp, lineHeight = 40.sp, letterSpacing = (-1).sp, fontWeight = FontWeight.ExtraBold)
                        Text(descricao, color = CorFundo, fontSize = 15.sp, lineHeight = 21.sp)
                        CompositionLocalProvider(LocalRotulo provides CorFundo, LocalFocoSenha provides { senhaEmFoco = it }) { conteudo() }
                    }
                }
            }
        }
    }
}

/** Ação discreta sobre o fundo vermelho. */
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
    AcessoLume("Faça parte do Lume.", "Crie sua conta gratuita para encontrar ou cadastrar um condomínio. Gestão para quem mora, administra ou cuida da portaria.", false) {
        BotaoPrimario("Criar minha conta", cadastrar)
        BotaoSecundario("Entrar", entrar)
        LinkDeAcesso("Conhecer o Lume", conhecer)
    }
}

@Composable
fun Introducao(entrar: () -> Unit, cadastrar: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    val textos = listOf("Gestão" to " gratuita para qualquer condomínio.", "Reservas," to " visitantes e encomendas em um só lugar.",
        "Automação" to " modular, quando o condomínio quiser.")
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
