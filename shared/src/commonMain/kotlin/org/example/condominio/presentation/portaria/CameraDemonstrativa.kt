package org.example.condominio.presentation.portaria

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*
import org.example.condominio.resources.Res
import org.example.condominio.resources.camera_entrada
import org.jetbrains.compose.resources.painterResource

@Composable
fun ImagemDemonstrativa(modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(14.dp)
    Box(modifier.clip(forma).border(1.dp, CorBorda, forma)) {
        Image(
            painterResource(Res.drawable.camera_entrada), "Imagem demonstrativa da câmera na entrada",
            Modifier.fillMaxSize(), contentScale = ContentScale.Crop
        )
        Text(
            "Imagem demonstrativa",
            Modifier.align(Alignment.BottomStart).padding(8.dp).background(Color(0x99000000), RoundedCornerShape(6.dp))
                .padding(horizontal = 7.dp, vertical = 3.dp),
            color = Color.White, fontSize = 10.sp
        )
    }
}
