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
    val forma = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(forma).background(CorCampo).border(1.dp, CorBorda, forma)
            .clickable(onClick = abrir).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (foto != null) foto() else Icone(icone)
            Column(Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold, color = CorTexto)
                if (grupo.isNotBlank()) Text(grupo, color = CorTerracota, fontSize = 12.sp)
            }
            if (editar != null) IconButton(onClick = editar) { Icon(Icons.Filled.Edit, "Editar $titulo", tint = CorTerracota) }
            if (excluir != null) IconButton(onClick = excluir) { Icon(Icons.Filled.Delete, "Excluir $titulo", tint = CorVermelho) }
        }
        campos.forEach { (nome, valor) -> Text("$nome: $valor", color = CorTextoSecundario, fontSize = 13.sp) }
    }
}
