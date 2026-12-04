package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.example.condominio.presentation.components.*

/** Como a pessoa pretende usar o Lume. É só uma intenção: não concede papel nem acesso. */
enum class Jornada(
    val icone: String, val titulo: String, val descricao: String, val passos: List<String>, val botao: String
) {
    MORADOR(
        "home", "Sou morador", "Quero acompanhar visitas, encomendas, reservas e cobranças da minha unidade.",
        listOf("Encontre o seu condomínio.", "Escolha a unidade e peça acesso.", "Aguarde a aprovação do síndico."),
        "Continuar como morador"
    ),
    PORTEIRO(
        "gate", "Sou porteiro", "Quero atender a portaria: visitas esperadas, entradas, saídas e encomendas.",
        listOf("Encontre o condomínio onde trabalha.", "Peça acesso à portaria.", "Aguarde a aprovação do síndico."),
        "Continuar como porteiro"
    ),
    SINDICO(
        "building", "Sou síndico", "Quero cadastrar e administrar o meu condomínio.",
        listOf("Cadastre o condomínio.", "Organize unidades e áreas comuns.", "Aprove moradores e porteiros."),
        "Continuar como síndico"
    )
}

@Composable
fun EscolhaJornada(escolher: (Jornada) -> Unit, entrar: () -> Unit, voltar: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(CorFundo)) {
        val ladoALado = maxWidth >= 960.dp
        val altura = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                Modifier.widthIn(max = 1080.dp).fillMaxWidth().heightIn(min = altura)
                    .padding(horizontal = if (ladoALado) 32.dp else 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Marca()
                    TextButton(onClick = voltar, modifier = Modifier.mao()) { Text("Voltar", color = CorTerracota) }
                }
                Text("Como você vai usar o Lume?", color = CorTexto, fontWeight = FontWeight.ExtraBold,
                    fontSize = if (ladoALado) 32.sp else 26.sp, lineHeight = if (ladoALado) 38.sp else 32.sp, letterSpacing = (-1).sp)
                Text("A escolha personaliza o seu começo. O acesso a cada condomínio depende de aprovação.",
                    color = CorTextoSecundario, fontSize = 15.sp, lineHeight = 21.sp)
                if (ladoALado) Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Jornada.entries.forEach { BlocoDaJornada(it, Modifier.weight(1f).fillMaxHeight()) { escolher(it) } }
                } else Jornada.entries.forEach { BlocoDaJornada(it, Modifier.fillMaxWidth()) { escolher(it) } }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("Já possui uma conta?", color = CorTexto, fontSize = 14.sp)
                    TextButton(onClick = entrar, modifier = Modifier.mao()) { Text("Entrar", color = CorTerracota, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun BlocoDaJornada(jornada: Jornada, modificador: Modifier, acao: () -> Unit) {
    Column(modificador.clip(FormaCartao).background(CorAreia).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(CorTerracota, CircleShape), contentAlignment = Alignment.Center) {
                Icone(jornada.icone, CorFundo, Modifier.size(24.dp))
            }
            Text(jornada.titulo, color = CorTexto, fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.ExtraBold)
        }
        Text(jornada.descricao, color = CorTexto, fontSize = 14.sp, lineHeight = 20.sp)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            jornada.passos.forEachIndexed { i, passo ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(22.dp).background(CorTerracota, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", color = CorFundo, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(passo, color = CorTexto, fontSize = 13.sp, lineHeight = 18.sp)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        BotaoPrimario(jornada.botao, acao)
    }
}
