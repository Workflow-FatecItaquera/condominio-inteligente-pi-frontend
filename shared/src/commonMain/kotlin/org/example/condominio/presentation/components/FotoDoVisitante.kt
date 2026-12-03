package org.example.condominio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Como desenhar uma fotografia guardada no servidor (referência iniciada por `/api/`). É fornecido
 * uma única vez na raiz do aplicativo; o carregador preenche o [Modifier] recebido e trata as próprias
 * falhas.
 */
val LocalCarregadorDeFoto =
    staticCompositionLocalOf<(@Composable (foto: String, descricao: String, modifier: Modifier) -> Unit)?> { null }

/**
 * Fotografia de uma pessoa ou registro, ou um espaço reservado com as iniciais quando não há como
 * exibi-la. Endereços antigos do campo textual `foto` não são abertos: o token nunca sai para fora da API.
 */
@Composable
fun FotoDoVisitante(foto: String?, nome: String, modifier: Modifier = Modifier.size(64.dp)) {
    val forma = RoundedCornerShape(13.dp)
    val carregador = LocalCarregadorDeFoto.current
    val referencia = foto?.takeIf { it.isNotBlank() }
    val descricao = if (referencia == null) "$nome sem fotografia" else "Fotografia de $nome"
    Box(
        modifier.clip(forma).background(Color(0xFFF5E6D0)).border(1.dp, CorBorda, forma)
            .semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center
    ) {
        if (referencia?.startsWith("/api/") == true && carregador != null) carregador(referencia, descricao, Modifier.fillMaxSize())
        else Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(iniciais(nome), color = CorTerracota, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(if (referencia == null) "sem foto" else "foto indisponível", color = CorTextoSecundario, fontSize = 9.sp,
                lineHeight = 11.sp, textAlign = TextAlign.Center)
        }
    }
}

internal fun iniciais(nome: String) = nome.split(' ').filter { it.isNotBlank() }
    .let { partes -> listOfNotNull(partes.firstOrNull(), partes.drop(1).lastOrNull()) }
    .joinToString("") { it.take(1).uppercase() }.ifEmpty { "?" }
