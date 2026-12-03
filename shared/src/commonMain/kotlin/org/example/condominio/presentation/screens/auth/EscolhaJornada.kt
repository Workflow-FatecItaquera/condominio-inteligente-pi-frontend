package org.example.condominio.presentation.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import org.example.condominio.presentation.components.*

/** O que a pessoa quer fazer depois de entrar. É só uma intenção: não concede papel nem acesso. */
enum class Jornada { ENCONTRAR, CADASTRAR }

/** Passo entre "Criar minha conta" e o formulário da conta. */
@Composable
fun EscolhaJornada(escolher: (Jornada) -> Unit, entrar: () -> Unit, voltar: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(CorFundo)) {
        val ladoALado = maxWidth >= 720.dp
        val altura = maxHeight
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                Modifier.widthIn(max = 920.dp).fillMaxWidth().heightIn(min = altura)
                    .padding(horizontal = if (ladoALado) 32.dp else 18.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Marca()
                    TextButton(onClick = voltar, modifier = Modifier.mao()) { Text("Voltar", color = CorTerracota) }
                }
                Text("Como você deseja utilizar o Lume?", color = CorTexto, fontWeight = FontWeight.ExtraBold,
                    fontSize = if (ladoALado) 34.sp else 28.sp, lineHeight = if (ladoALado) 40.sp else 34.sp, letterSpacing = (-1).sp)
                Text("Escolha como deseja começar sua experiência com o Lume.", color = CorTextoSecundario, fontSize = 15.sp, lineHeight = 21.sp)

                val encontrar: @Composable (Modifier) -> Unit = { m ->
                    BlocoDaJornada(
                        m, "search", "Encontrar meu condomínio",
                        "Sou morador ou porteiro e quero participar de um condomínio que já utiliza o Lume.",
                        listOf("Encontre seu condomínio.", "Solicite seu ingresso.", "Aguarde a aprovação do responsável."),
                        "Encontrar condomínio", escuro = false
                    ) { escolher(Jornada.ENCONTRAR) }
                }
                val cadastrar: @Composable (Modifier) -> Unit = { m ->
                    BlocoDaJornada(
                        m, "building", "Cadastrar meu condomínio",
                        "Sou síndico e quero começar a gerenciar meu condomínio gratuitamente.",
                        listOf("Cadastre seu condomínio.", "Organize moradores e unidades.", "Gerencie sua comunidade em um só lugar."),
                        "Cadastrar condomínio", escuro = true
                    ) { escolher(Jornada.CADASTRAR) }
                }
                if (ladoALado) Row(Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    encontrar(Modifier.weight(1f).fillMaxHeight())
                    cadastrar(Modifier.weight(1f).fillMaxHeight())
                } else {
                    encontrar(Modifier.fillMaxWidth())
                    cadastrar(Modifier.fillMaxWidth())
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text("Já possui uma conta?", color = CorTexto, fontSize = 14.sp)
                    TextButton(onClick = entrar, modifier = Modifier.mao()) { Text("Entrar", color = CorTerracota, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun BlocoDaJornada(
    modificador: Modifier, icone: String, titulo: String, descricao: String, passos: List<String>, botao: String,
    escuro: Boolean, acao: () -> Unit
) {
    val fundo: Color = if (escuro) CorTerracota else CorAreia
    val texto: Color = if (escuro) CorFundo else CorTexto
    val selo: Color = if (escuro) CorFundo else CorTerracota
    val noSelo: Color = if (escuro) CorTerracota else CorFundo
    Column(modificador.clip(FormaCartao).background(fundo).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(Modifier.size(52.dp).background(selo, CircleShape), contentAlignment = Alignment.Center) {
            Icone(icone, noSelo, Modifier.size(28.dp))
        }
        Text(titulo, color = texto, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(descricao, color = texto, fontSize = 15.sp, lineHeight = 21.sp)
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            passos.forEachIndexed { i, passo ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(24.dp).background(selo, CircleShape), contentAlignment = Alignment.Center) {
                        Text("${i + 1}", color = noSelo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(passo, color = texto, fontSize = 14.sp, lineHeight = 19.sp)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        // No bloco vermelho vale o botão marrom das telas de acesso.
        CompositionLocalProvider(LocalRotulo provides if (escuro) CorFundo else LocalRotulo.current) { BotaoPrimario(botao, acao) }
    }
}
