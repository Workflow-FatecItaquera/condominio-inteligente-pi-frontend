package org.example.condominio.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Card das listagens: título, situação, três campos e os ícones de edição e exclusão permitidos. */
@Composable
fun CartaoRegistro(
    titulo: String,
    grupo: String,
    campos: List<Pair<String, String>>,
    icone: String,
    abrir: () -> Unit,
    editar: (() -> Unit)? = null,
    excluir: (() -> Unit)? = null,
    /** Substitui o ícone quando o registro tem fotografia. */
    foto: (@Composable () -> Unit)? = null
) {
    Column(
        Modifier.fillMaxWidth().superficieClicavel(FormaCartao, CorCampo, acao = abrir).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (foto != null) foto()
            else Box(Modifier.size(40.dp).background(CorAreia, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) { Icone(icone, CorTexto) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(titulo, fontWeight = FontWeight.Bold, color = CorTexto, fontSize = 16.sp, lineHeight = 20.sp)
                if (grupo.isNotBlank()) Box(Modifier.background(CorAreiaClara, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 2.dp)) {
                    Text(grupo, color = CorTexto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (editar != null) IconButton(onClick = editar, modifier = Modifier.mao().background(CorAreiaClara, RoundedCornerShape(12.dp))) {
                Icon(Icons.Filled.Edit, "Editar $titulo", tint = CorTexto)
            }
            if (excluir != null) IconButton(onClick = excluir, modifier = Modifier.mao().background(CorErroSuave, RoundedCornerShape(12.dp))) {
                Icon(Icons.Filled.Delete, "Excluir $titulo", tint = CorVermelho)
            }
        }
        if (campos.isNotEmpty()) HorizontalDivider(color = CorBorda)
        campos.forEach { (nome, valor) ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(nome, Modifier.widthIn(min = 92.dp), color = CorTextoSecundario, fontSize = 13.sp)
                Text(valor, Modifier.weight(1f), color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
