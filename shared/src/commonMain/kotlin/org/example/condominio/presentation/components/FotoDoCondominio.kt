package org.example.condominio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Fotografia do condomínio guardada no servidor; sem ela, o ícone de prédio. */
@Composable
fun FotoDoCondominio(foto: String?, nome: String, modifier: Modifier = Modifier.size(72.dp)) {
    val carregador = LocalCarregadorDeFoto.current
    val referencia = foto?.takeIf { it.startsWith("/api/") }
    val descricao = if (referencia == null) "$nome sem fotografia" else "Fotografia de $nome"
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(CorAreia).semantics { contentDescription = descricao },
        contentAlignment = Alignment.Center
    ) {
        if (referencia != null && carregador != null) carregador(referencia, descricao, Modifier.fillMaxSize())
        else Icone("building", CorTexto, Modifier.size(30.dp))
    }
}
