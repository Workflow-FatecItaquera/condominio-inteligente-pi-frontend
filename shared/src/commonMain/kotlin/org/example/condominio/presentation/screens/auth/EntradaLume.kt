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
                Legenda("Lume  /  Condomínio inteligente")
                Column(Modifier.align(Alignment.CenterStart), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    MascoteLume(Expressao.NORMAL, Modifier.size(88.dp, 115.dp))
                    Cabecalho(if (cadastro) "Seu lugar no Lume." else "Bem-vindo de volta.",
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
    if (LocalPlataforma.current == Plataforma.WEB) {
        Pagina {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Marca()
                Button(onClick = entrar) { Text("Acessar minha conta") }
            }
            HorizontalDivider(color = CorBorda)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val largo = maxWidth > 700.dp
                val arte: @Composable () -> Unit = {
                    Box(Modifier.fillMaxWidth().height(if (largo) 300.dp else 160.dp)
                        .background(CorAreia, RoundedCornerShape(24.dp))) {
                        Predios( Modifier.fillMaxWidth().height(120.dp).align(Alignment.BottomCenter))
                        MascoteLume(Expressao.FELIZ, Modifier.align(Alignment.Center).size(if (largo) 158.dp else 90.dp))
                    }
                }
                val chamada: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Legenda("Condomínio inteligente")
                        Text("Seu condomínio mais perto.", fontWeight = FontWeight.Bold, fontSize = if (largo) 51.sp else 35.sp,
                            lineHeight = if (largo) 54.sp else 39.sp, color = CorTexto)
                        Text("Da portaria à porta de casa. Acompanhe visitantes, encomendas e reservas em um só lugar.", color = CorTextoSecundario)
                        BotaoPrimario("Criar conta de morador", cadastrar)
                    }
                }
                if (largo) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Box(Modifier.weight(1f)) { chamada() }; Box(Modifier.weight(1f)) { arte() }
                } else Column(verticalArrangement = Arrangement.spacedBy(16.dp)) { arte(); chamada() }
            }
            Secao("Mais tempo para viver o seu lar.")
            Grade(listOf("Reserve um espaço" to "cal", "Receba suas visitas" to "pass", "Acompanhe suas encomendas" to "box")) {
                Atalho(it.first, it.second, entrar)
            }
        }
    } else AcessoLume("Faça parte do Lume.", "Seu condomínio mais perto, da portaria à porta de casa.", false) {
        BotaoPrimario("Cadastrar-se", cadastrar)
        BotaoSecundario("Fazer login", entrar)
        TextButton(onClick = conhecer) { Text("Conhecer o Lume", color = CorFundo) }
    }
}

@Composable
fun Introducao(entrar: () -> Unit, cadastrar: () -> Unit) {
    var etapa by remember { mutableIntStateOf(0) }
    val textos = listOf("Reserve espaços e cadastre visitantes.", "Acompanhe suas encomendas.", "Consulte as ocorrências do condomínio.")
    Pagina {
        Marca()
        MascoteLume(listOf(Expressao.FELIZ, Expressao.DUVIDA, Expressao.SONO)[etapa],
            Modifier.fillMaxWidth().height(185.dp))
        Cabecalho(textos[etapa], categoria = "Boas-vindas · ${etapa+1} / 3")
        BotaoPrimario(if (etapa == 2) "Criar minha conta" else "Continuar", { if (etapa == 2) cadastrar() else etapa++ })
        BotaoSecundario("Já tenho conta", entrar)
    }
}
