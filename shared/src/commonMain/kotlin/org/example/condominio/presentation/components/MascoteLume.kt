package org.example.condominio.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import kotlinx.coroutines.delay

enum class Expressao(val camada:String) {
    NORMAL("normal"), FELIZ("feliz"), SONO("sono"), DUVIDA("duvida"), ALERTA("alerta"), TRISTE("triste")
}

private val contornos by lazy {
    tracosLume.mapValues { (_, curvas) -> curvas.map { PathParser().parsePathString(it).toPath() } }
}

private fun DrawScope.camada(nome:String, cor:Color, opacidade:Float=1f) {
    contornos.getValue(nome).forEach { drawPath(it,cor,alpha=opacidade) }
}

/** Os pivôs usam o mesmo sistema de coordenadas do SVG original. */
@Composable
fun MascoteLume(expressao:Expressao, modifier:Modifier, claro:Boolean=false, animado:Boolean=true) {
    val piscar = remember { Animatable(1f) }
    val aceno = remember { Animatable(0f) }
    val inclinacao by animateFloatAsState(
        when(expressao) { Expressao.DUVIDA -> -7f; Expressao.TRISTE -> 5f; else -> 0f },
        tween(260), label="Inclinação do Lume"
    )
    LaunchedEffect(expressao, animado) {
        aceno.snapTo(0f)
        if(animado && expressao==Expressao.FELIZ && coroutineContext[MotionDurationScale]?.scaleFactor!=0f) {
            aceno.animateTo(-40f,tween(290))
            aceno.animateTo(-24f,tween(150))
            aceno.animateTo(-37f,tween(150))
            aceno.animateTo(0f,tween(360))
        }
    }
    LaunchedEffect(animado,expressao) {
        piscar.snapTo(1f)
        if(animado && expressao!=Expressao.SONO && coroutineContext[MotionDurationScale]?.scaleFactor!=0f) {
            while(true) {
                delay(4600)
                piscar.animateTo(.12f,tween(85))
                piscar.animateTo(1f,tween(120))
            }
        }
    }
    val opacidades=Expressao.entries.map { e ->
        animateFloatAsState(if(e==expressao) 1f else 0f,tween(190),label=e.camada)
    }
    val corpo=if(claro) Color.White else Color(0xFFE25D44)
    val olhos=if(claro) Color(0xFFB0413E) else Color(0xFFFDF6E4)
    Canvas(modifier) {
        val escala=minOf(size.width/289f,size.height/400f)
        withTransform({
            translate((size.width-289f*escala)/2,(size.height-400f*escala)/2)
            scale(escala,escala,Offset.Zero)
            translate(-56f,-16f)
        }) {
            camada("braco_esquerdo",corpo)
            withTransform({rotate(aceno.value,Offset(252f,250f))}) { camada("braco_direito",corpo) }
            camada("corpo",corpo)
            withTransform({rotate(inclinacao,Offset(199f,249f))}) {
                camada("cabeca",corpo)
                withTransform({scale(1f,piscar.value,Offset(198f,181f))}) {
                    Expressao.entries.forEachIndexed { i,e ->
                        val peso=opacidades[i].value
                        if(peso>0f) camada("olhos_"+e.camada,olhos,peso)
                    }
                }
            }
        }
    }
}
