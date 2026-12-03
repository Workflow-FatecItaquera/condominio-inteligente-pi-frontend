package org.example.condominio.presentation.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Tons derivados da paleta oficial (marfim, bege, coral, vermelho e marrom). */
val CorAreiaClara = Color(0xFFF9E7C9)
val CorAreiaSuave = Color(0xFFFBEFD8)
val CorBordaCampo = Color(0xFFD9BE9C)
val CorErroSuave = Color(0xFFF8DBD3)

/** Degradê das telas de acesso e dos destaques; o texto marfim mantém contraste sobre ele. */
val DegradeLume = Brush.linearGradient(listOf(Color(0xFFC94D3B), Color(0xFFB0413E), Color(0xFF8F3634)))

val FormaCampo = RoundedCornerShape(12.dp)
val FormaBotao = RoundedCornerShape(12.dp)
val FormaCartao = RoundedCornerShape(16.dp)

private val esquema = lightColorScheme(
    primary = CorTerracota, onPrimary = CorFundo, primaryContainer = CorAreia, onPrimaryContainer = CorTexto,
    secondary = CorTexto, onSecondary = CorFundo, secondaryContainer = CorAreia, onSecondaryContainer = CorTexto,
    tertiary = CorCoral, onTertiary = Color.White, tertiaryContainer = CorAreiaClara, onTertiaryContainer = CorTexto,
    background = CorFundo, onBackground = CorTexto, surface = CorFundo, onSurface = CorTexto,
    surfaceVariant = CorAreiaClara, onSurfaceVariant = CorTextoSecundario, surfaceTint = CorTerracota,
    surfaceContainerLowest = Color.White, surfaceContainerLow = CorCampo, surfaceContainer = CorCampo,
    surfaceContainerHigh = CorFundo, surfaceContainerHighest = CorAreiaClara,
    outline = CorBordaCampo, outlineVariant = CorBorda,
    error = CorVermelho, onError = Color.White, errorContainer = CorErroSuave, onErrorContainer = Color(0xFF6E211F),
    inverseSurface = CorTexto, inverseOnSurface = CorFundo, inversePrimary = CorAreia
)

private val base = Typography()
private val tipografia = Typography(
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold)
)

private val formas = Shapes(
    extraSmall = RoundedCornerShape(10.dp), small = RoundedCornerShape(10.dp), medium = FormaCampo,
    large = FormaCartao, extraLarge = RoundedCornerShape(22.dp)
)

/** Tema único do aplicativo: diálogos, menus e controles do Material herdam a identidade do Lumen. */
@Composable
fun TemaLume(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema, typography = tipografia, shapes = formas, content = conteudo)
}

/** Cursor de mão na Web e no Desktop. Em controles desabilitados, mantém o cursor comum. */
fun Modifier.mao(ativo: Boolean = true): Modifier = if (ativo) pointerHoverIcon(PointerIcon.Hand) else this

/** Superfície clicável com cursor de mão e contorno destacado sob o ponteiro ou o foco do teclado. */
@Composable
fun Modifier.superficieClicavel(
    forma: Shape,
    fundo: Color,
    borda: Color = CorBorda,
    acao: () -> Unit
): Modifier {
    val fonte = remember { MutableInteractionSource() }
    val sobre by fonte.collectIsHoveredAsState()
    val foco by fonte.collectIsFocusedAsState()
    return clip(forma).background(fundo)
        .border(if (foco || sobre) 2.dp else 1.dp, if (foco) CorTexto else if (sobre) CorTerracota else borda, forma)
        .mao().clickable(interactionSource = fonte, indication = LocalIndication.current, onClick = acao)
}
