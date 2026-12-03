package org.example.condominio.presentation.portaria

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.*

/**
 * Área da câmera. O protótipo não tem câmera: o que aparece é um desenho local, sempre identificado
 * como demonstração e sem relação com o que o equipamento detectou.
 */
@Composable
fun CameraDemonstrativa(movimentacao: MovimentacaoDetectada?, modifier: Modifier = Modifier) {
    Painel(modifier.fillMaxWidth()) {
        Secao("Câmera")
        val forma = RoundedCornerShape(14.dp)
        Box(
            Modifier.widthIn(max = 520.dp).fillMaxWidth().aspectRatio(16f / 9f).clip(forma).border(1.dp, CorBorda, forma)
                .semantics { contentDescription = "Imagem demonstrativa de uma entrada. Não é uma captura do equipamento." }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val l = size.width
                val a = size.height
                fun bloco(cor: Color, x: Float, y: Float, largura: Float, altura: Float, raio: Float = 0f) =
                    drawRoundRect(cor, Offset(l * x, a * y), Size(l * largura, a * altura), CornerRadius(l * raio))
                bloco(Color(0xFFEAD9BC), 0f, 0f, 1f, 1f)
                bloco(Color(0xFFC9B294), 0f, .8f, 1f, .2f)
                bloco(Color(0xFF8F7263), .28f, .12f, .44f, .68f, .02f)
                for (i in 0..6) bloco(Color(0xFFEAD9BC), .31f + i * .062f, .17f, .012f, .58f)
                drawCircle(Color(0xFF5A3C37), a * .085f, Offset(l * .17f, a * .45f))
                bloco(Color(0xFF5A3C37), .115f, .54f, .11f, .27f, .03f)
                bloco(Color(0xFFF8DFBB), .8f, .3f, .09f, .14f, .01f)
            }
            Text(
                "IMAGEM DEMONSTRATIVA",
                Modifier.align(Alignment.TopStart).padding(8.dp).background(Color(0xE6B0413E), RoundedCornerShape(8.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp
            )
        }
        Text(
            "Ilustração local: não foi capturada pelo equipamento. Neste protótipo o LED amarelo representa a fotografia.",
            color = CorTextoSecundario, fontSize = 12.sp, lineHeight = 17.sp
        )
        if (movimentacao != null) Text(
            if (movimentacao.cameraAcionada) "Na última movimentação o equipamento indicou o acionamento da câmera (LED)."
            else "Na última movimentação não houve acionamento da câmera.",
            color = CorTexto, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
        )
    }
}
