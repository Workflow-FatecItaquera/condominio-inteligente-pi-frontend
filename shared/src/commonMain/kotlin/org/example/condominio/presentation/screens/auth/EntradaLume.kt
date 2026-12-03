package org.example.condominio.presentation.screens.auth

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
import org.example.condominio.presentation.components.*
import org.example.condominio.resources.*

@Composable
fun AcessoLume(titulo: String, descricao: String, cadastro: Boolean, reacao: Expressao = Expressao.NORMAL, conteudo: @Composable () -> Unit) {
    var senhaEmFoco by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize().background(CorFundo), contentAlignment = Alignment.Center) {
        val amplo = maxWidth >= 760.dp
        val externo = if (amplo && LocalPlataforma.current == Plataforma.WEB) 24.dp else 0.dp
        Row(Modifier.widthIn(max = 1180.dp).fillMaxSize().padding(externo).clip(RoundedCornerShape(externo))) {
            if (amplo) Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFAEED9)).padding(30.dp)) {
                Legenda("Lumen  /  Condomínio inteligente")
                Column(Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    MascoteLume(Expressao.NORMAL, Modifier.size(88.dp, 115.dp))
                    Cabecalho(if (cadastro) "Seu lugar no Lumen." else "Bem-vindo de volta.",
                        "Os espaços, as pessoas e os cuidados que fazem parte do seu condomínio.")
                }
                Predios( Modifier.align(Alignment.BottomCenter).fillMaxWidth().heightIn(max = 135.dp))
            }
            Column(Modifier.weight(1f).fillMaxHeight().background(Brush.linearGradient(listOf(Color(0xFFD95740), Color(0xFFAA3E3B))))
                .verticalScroll(rememberScrollState()).padding(if (amplo) 36.dp else 24.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Marca(true)
                MascoteLume(if (senhaEmFoco) Expressao.SONO else if (cadastro) Expressao.FELIZ else reacao,
                    Modifier.align(Alignment.CenterHorizontally).height(if (cadastro) 80.dp else 122.dp).width(100.dp), claro=true)
                Text(titulo, color = CorFundo, fontSize = 35.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                Text(descricao, color = CorFundo, fontSize = 15.sp)
                CompositionLocalProvider(LocalRotulo provides CorFundo, LocalFocoSenha provides { senhaEmFoco = it }) { conteudo() }
            }
        }
    }
}

@Composable
fun BoasVindas(entrar: () -> Unit, cadastrar: () -> Unit, conhecer: () -> Unit) {
    AcessoLume("Faça parte do Lumen.", "Gestão gratuita. Tecnologia sob demanda.", false) {
        BotaoPrimario("Criar conta", cadastrar)
        BotaoSecundario("Fazer login", entrar)
        TextButton(onClick = conhecer) { Text("Conhecer o Lumen", color = CorFundo) }
    }
}

@Composable
fun Introducao(entrar: () -> Unit, cadastrar: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    val textos = listOf("Gestão gratuita para qualquer condomínio.", "Reservas, visitantes e encomendas em um só lugar.", "Automação modular, quando o condomínio quiser.")
    Pagina {
        Marca()
        MascoteLume(listOf(Expressao.FELIZ, Expressao.DUVIDA, Expressao.SONO)[etapa],
            Modifier.fillMaxWidth().height(185.dp))
        Cabecalho(textos[etapa], categoria = "Boas-vindas · ${etapa+1} / 3")
        BotaoPrimario(if (etapa == 2) "Criar minha conta" else "Continuar", { if (etapa == 2) cadastrar() else etapa++ })
        BotaoSecundario("Já tenho conta", entrar)
    }
}
