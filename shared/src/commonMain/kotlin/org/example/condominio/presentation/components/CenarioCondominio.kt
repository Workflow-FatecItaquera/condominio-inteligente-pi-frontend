package org.example.condominio.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Cenário de fundo das telas de acesso: casa, prédio e árvores sobre uma colina suave.
// As cores são misturas opacas da paleta oficial com o bege do painel: nada transparece através das paredes.
// A casa é o primeiro plano; o prédio e a colina distante recuam com tons mais claros.
// Sistema de coordenadas do desenho: 1000 x 480, com o solo em y = 470.
private const val LarguraCenario = 1000f
private const val AlturaCenario = 480f
private const val SoloCenario = 470f
// Faixa vazia no topo do desenho (acima do telhado do prédio): não ocupa altura na tela.
private const val TopoCenario = 60f
private const val ProporcaoCenario = (AlturaCenario - TopoCenario) / LarguraCenario

/** Abaixo disto o desenho perde os detalhes; melhor não mostrar. */
private val AlturaMinimaCenario = 120.dp

private fun tom(cor: Color, quanto: Float) = lerp(CorAreia, cor, quanto)

private val TracoCenario = CorTexto.copy(alpha = .55f)
private val TracoFinoCenario = CorTexto.copy(alpha = .3f)
private val TracoDistante = CorTexto.copy(alpha = .3f)

private class FormaCenario(d: String, val fundo: Color? = null, val traco: Color? = null, val espessura: Float = 1.6f) {
    val caminho: Path by lazy { PathParser().parsePathString(d).toPath() }
}

// Ordem de desenho: do fundo para a frente (colina, prédio, casa, árvores).
private val formasCenario by lazy {
    listOf(
        // Colina distante.
        FormaCenario("M-2000 470 L-2000 350 C-1200 350 -500 322 -80 338 C180 348 330 372 520 352 C700 332 840 296 1040 312 C1400 340 2000 330 3000 330 L3000 470 Z", fundo = tom(CorCoral, .07f)),
        // Colina próxima, ocupa toda a largura.
        FormaCenario("M-2000 470 L-2000 392 C-1500 392 -1100 372 -600 378 C-250 382 -40 410 250 396 C560 380 760 350 1000 372 C1300 398 1700 380 3000 380 L3000 470 Z", fundo = tom(CorCoral, .17f)),
        // Prédio: corpo.
        FormaCenario("M585 108 L847 108 L847 470 L585 470 Z", fundo = tom(CorFundo, .42f), traco = TracoDistante),
        // Prédio: telhado de pouca inclinação.
        FormaCenario("M571 108 L716 68 L861 108 Z", fundo = tom(CorTerracota, .36f), traco = TracoDistante),
        // Prédio: janela linha 1 coluna 1.
        FormaCenario("M619 146 L663 146 L663 188 L619 188 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 1 coluna 2.
        FormaCenario("M693 146 L737 146 L737 188 L693 188 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 1 coluna 3.
        FormaCenario("M767 146 L811 146 L811 188 L767 188 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 2 coluna 1.
        FormaCenario("M619 222 L663 222 L663 264 L619 264 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 2 coluna 2.
        FormaCenario("M693 222 L737 222 L737 264 L693 264 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 2 coluna 3.
        FormaCenario("M767 222 L811 222 L811 264 L767 264 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 3 coluna 1.
        FormaCenario("M619 298 L663 298 L663 340 L619 340 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 3 coluna 2.
        FormaCenario("M693 298 L737 298 L737 340 L693 340 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: janela linha 3 coluna 3.
        FormaCenario("M767 298 L811 298 L811 340 L767 340 Z", fundo = tom(CorFundo, .85f), traco = TracoDistante),
        // Prédio: porta de entrada.
        FormaCenario("M688 382 L744 382 L744 470 L688 470 Z", fundo = tom(CorCoral, .45f), traco = TracoDistante),
        // Casa: paredes.
        FormaCenario("M138 292 L498 292 L498 470 L138 470 Z", fundo = tom(CorFundo, .85f), traco = TracoCenario),
        // Casa: telhado de duas águas.
        FormaCenario("M116 292 L318 146 L520 292 Z", fundo = tom(CorTerracota, .74f), traco = TracoCenario),
        // Casa: fiadas de telha.
        FormaCenario("M259.9 188 L376.1 188 M210.1 224 L425.9 224 M163 258 L473 258", traco = TracoFinoCenario, espessura = 1.3f),
        // Casa: chaminé.
        FormaCenario("M410 212.5 L410 176 L448 176 L448 240 Z", fundo = tom(CorFundo, .85f), traco = TracoCenario),
        // Casa: tampa da chaminé.
        FormaCenario("M405 168 L453 168 L453 176 L405 176 Z", fundo = tom(CorTexto, .4f), traco = TracoCenario),
        // Casa: porta principal.
        FormaCenario("M288 352 L348 352 L348 470 L288 470 Z", fundo = tom(CorCoral, .95f), traco = TracoCenario),
        // Casa: painéis da porta.
        FormaCenario("M298 364 L338 364 L338 404 L298 404 Z M298 414 L338 414 L338 454 L298 454 Z", traco = TracoFinoCenario, espessura = 1.3f),
        // Casa: maçaneta.
        FormaCenario("M335.8 412 C335.8 410.2 337.2 408.8 339 408.8 C340.8 408.8 342.2 410.2 342.2 412 C342.2 413.8 340.8 415.2 339 415.2 C337.2 415.2 335.8 413.8 335.8 412 Z", fundo = CorTexto),
        // Casa: verga da porta.
        FormaCenario("M280 346 L356 346", traco = TracoCenario),
        // Casa: degrau.
        FormaCenario("M276 470 L276 463 L360 463 L360 470", traco = TracoCenario),
        // Casa: janela esquerda.
        FormaCenario("M185 326 L243 326 L243 396 L185 396 Z", fundo = CorFundo, traco = TracoCenario),
        // Casa: caixilho da janela esquerda.
        FormaCenario("M214 326 L214 396 M185 361 L243 361", traco = TracoFinoCenario, espessura = 1.3f),
        // Casa: peitoril da janela esquerda.
        FormaCenario("M180 401 L248 401", traco = TracoCenario),
        // Casa: janela direita.
        FormaCenario("M393 326 L451 326 L451 396 L393 396 Z", fundo = CorFundo, traco = TracoCenario),
        // Casa: caixilho da janela direita.
        FormaCenario("M422 326 L422 396 M393 361 L451 361", traco = TracoFinoCenario, espessura = 1.3f),
        // Casa: peitoril da janela direita.
        FormaCenario("M388 401 L456 401", traco = TracoCenario),
        // Árvore esquerda: tronco.
        FormaCenario("M57 404 L57 470 L67 470 L67 404 Z", fundo = tom(CorTexto, .35f), traco = TracoCenario, espessura = 1.4f),
        // Árvore esquerda: copa.
        FormaCenario("M22 352 C22 323.3 39.9 300 62 300 C84.1 300 102 323.3 102 352 C102 380.7 84.1 404 62 404 C39.9 404 22 380.7 22 352 Z", fundo = tom(CorCoral, .46f), traco = TracoCenario),
        // Árvore direita: tronco.
        FormaCenario("M925 406 L925 470 L935 470 L935 406 Z", fundo = tom(CorTexto, .35f), traco = TracoCenario, espessura = 1.4f),
        // Árvore direita: copa.
        FormaCenario("M894 358 C894 331.5 910.1 310 930 310 C949.9 310 966 331.5 966 358 C966 384.5 949.9 406 930 406 C910.1 406 894 384.5 894 358 Z", fundo = tom(CorCoral, .46f), traco = TracoCenario),
    )
}

/**
 * Cenário decorativo ancorado no rodapé e ocupando toda a largura disponível.
 * A altura é a que a proporção do desenho pede, limitada por [alturaMaxima]: assim ele cresce
 * em telas grandes, mas nunca invade o texto que vem acima.
 */
@Composable
fun CenarioCondominio(modifier: Modifier = Modifier, alturaMaxima: Dp = Dp.Infinity) {
    BoxWithConstraints(modifier) {
        val altura = minOf(maxWidth * ProporcaoCenario, alturaMaxima)
        if (altura >= AlturaMinimaCenario) {
            Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(altura).clipToBounds()) {
                val escala = minOf(size.width / LarguraCenario, size.height / (AlturaCenario - TopoCenario))
                val x0 = (size.width - LarguraCenario * escala) / 2f
                val y0 = size.height - AlturaCenario * escala
                val solo = y0 + SoloCenario * escala
                // O chão se estende até as bordas do painel mesmo quando o desenho é mais estreito.
                drawRect(tom(CorTerracota, .13f), Offset(0f, solo), Size(size.width, size.height - solo))
                withTransform({
                    translate(x0, y0)
                    scale(escala, escala, Offset.Zero)
                }) {
                    formasCenario.forEach { f ->
                        f.fundo?.let { drawPath(f.caminho, it) }
                        f.traco?.let { drawPath(f.caminho, it, style = Stroke(f.espessura, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
                    }
                }
                drawLine(TracoCenario, Offset(0f, solo), Offset(size.width, solo), strokeWidth = 1.6f * escala, cap = StrokeCap.Round)
            }
        }
    }
}
