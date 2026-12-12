package org.example.condominio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.example.condominio.presentation.components.CorAreia
import org.example.condominio.presentation.components.CorFundo
import org.example.condominio.presentation.components.DegradeLume
import org.jetbrains.skia.Image as SkiaImage
import java.awt.Cursor
import java.awt.GraphicsEnvironment
import java.awt.MouseInfo
import java.awt.Rectangle

private val AlturaBarra = 38.dp
private val CorBotaoSobre = Color(0x33FDF6E4)
private val CorFechar = Color(0xFFE25D44)

fun main() = application {
    remember { org.example.condominio.data.session.manterSessaoNoDesktop() }
    val estado = rememberWindowState(width = 1100.dp, height = 760.dp)
    val logo = remember {
        val bytes = checkNotNull(Thread.currentThread().contextClassLoader.getResourceAsStream("lume.png")).use { it.readBytes() }
        BitmapPainter(SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap())
    }
    Window(
        icon = logo,
        onCloseRequest = ::exitApplication,
        title = "Lume · Condomínio Inteligente",
        state = estado,
        undecorated = true,
    ) {
        // Ao maximizar, respeita a barra de tarefas do Windows.
        remember {
            window.maximizedBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().maximumWindowBounds
            window.minimumSize = java.awt.Dimension(900, 600)
        }
        remember { arredondarCantosNoWindows11() }
        val maximizada = estado.placement == WindowPlacement.Maximized
        Box(Modifier.fillMaxSize().background(CorAreia)) {
            Column(Modifier.fillMaxSize().then(if (maximizada) Modifier else Modifier.border(1.dp, Color(0xFFB0413E)))) {
                BarraDeTitulo(estado, logo, ::exitApplication)
                Box(Modifier.weight(1f).fillMaxWidth()) { App() }
            }
            if (!maximizada) BordasParaRedimensionar()
        }
    }
}

@Composable
private fun FrameWindowScope.BarraDeTitulo(estado: WindowState, logo: BitmapPainter, aoFechar: () -> Unit) {
    val maximizada = estado.placement == WindowPlacement.Maximized
    fun alternarMaximizada() {
        estado.placement = if (maximizada) WindowPlacement.Floating else WindowPlacement.Maximized
    }
    Row(
        Modifier.fillMaxWidth().height(AlturaBarra).background(DegradeLume),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        run {
            var origem: java.awt.Point? = null
            var mouse0: java.awt.Point? = null
            Row(
                Modifier.weight(1f).fillMaxHeight()
                    .pointerInput(maximizada) { detectTapGestures(onDoubleTap = { alternarMaximizada() }) }
                    .pointerInput(maximizada) {
                        detectDragGestures(
                            onDragStart = { origem = window.location; mouse0 = MouseInfo.getPointerInfo().location },
                            onDrag = { alteracao, _ ->
                                alteracao.consume()
                                val o = origem ?: return@detectDragGestures
                                val m0 = mouse0 ?: return@detectDragGestures
                                if (maximizada) return@detectDragGestures
                                val m = MouseInfo.getPointerInfo().location
                                window.setLocation(o.x + m.x - m0.x, o.y + m.y - m0.y)
                            },
                        )
                    }.padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(logo, contentDescription = null, modifier = Modifier.size(20.dp))
                BasicText(
                    "Lume",
                    modifier = Modifier.padding(start = 8.dp),
                    style = TextStyle(color = CorFundo, fontSize = 14.sp, fontWeight = FontWeight.Bold),
                )
                BasicText(
                    "Condomínio Inteligente",
                    modifier = Modifier.padding(start = 8.dp),
                    style = TextStyle(color = CorFundo.copy(alpha = 0.7f), fontSize = 12.sp),
                )
            }
        }
        BotaoJanela(Icone.MINIMIZAR, "Minimizar") { estado.isMinimized = true }
        BotaoJanela(if (maximizada) Icone.RESTAURAR else Icone.MAXIMIZAR, if (maximizada) "Restaurar" else "Maximizar") { alternarMaximizada() }
        BotaoJanela(Icone.FECHAR, "Fechar", fundoSobre = CorFechar, onClick = aoFechar)
    }
}

private enum class Icone { MINIMIZAR, MAXIMIZAR, RESTAURAR, FECHAR }

@Composable
private fun BotaoJanela(icone: Icone, descricao: String, fundoSobre: Color = CorBotaoSobre, onClick: () -> Unit) {
    val interacao = remember { MutableInteractionSource() }
    val sobre by interacao.collectIsHoveredAsState()
    Box(
        Modifier.width(46.dp).fillMaxHeight()
            .background(if (sobre) fundoSobre else Color.Transparent)
            .hoverable(interacao)
            .clickable(interactionSource = interacao, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(10.dp)) {
            val traco = Stroke(width = 1.2.dp.toPx())
            val cor = CorFundo
            val l = size.width
            when (icone) {
                Icone.MINIMIZAR -> drawLine(cor, Offset(0f, l / 2), Offset(l, l / 2), traco.width)
                Icone.MAXIMIZAR -> drawRect(cor, Offset(0.5f, 0.5f), Size(l - 1f, l - 1f), style = traco)
                Icone.RESTAURAR -> {
                    val q = l * 0.75f
                    drawRect(cor, Offset(0.5f, l - q), Size(q - 0.5f, q - 0.5f), style = traco)
                    drawLine(cor, Offset(l * 0.25f, 0.5f), Offset(l - 0.5f, 0.5f), traco.width)
                    drawLine(cor, Offset(l - 0.5f, 0.5f), Offset(l - 0.5f, q), traco.width)
                }
                Icone.FECHAR -> {
                    drawLine(cor, Offset(0f, 0f), Offset(l, l), traco.width)
                    drawLine(cor, Offset(l, 0f), Offset(0f, l), traco.width)
                }
            }
        }
    }
}

/** Janelas sem decoração perdem o redimensionamento nativo: bordas finas que arrastam o tamanho. */
@Composable
private fun FrameWindowScope.BordasParaRedimensionar() {
    val e = 5.dp
    Box(Modifier.fillMaxSize()) {
        Borda(Modifier.align(Alignment.CenterStart).fillMaxHeight().width(e), Cursor.W_RESIZE_CURSOR, esq = true)
        Borda(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(e), Cursor.E_RESIZE_CURSOR, dir = true)
        Borda(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(e), Cursor.N_RESIZE_CURSOR, topo = true)
        Borda(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(e), Cursor.S_RESIZE_CURSOR, base = true)
        Borda(Modifier.align(Alignment.TopStart).size(e * 2), Cursor.NW_RESIZE_CURSOR, esq = true, topo = true)
        Borda(Modifier.align(Alignment.TopEnd).size(e * 2), Cursor.NE_RESIZE_CURSOR, dir = true, topo = true)
        Borda(Modifier.align(Alignment.BottomStart).size(e * 2), Cursor.SW_RESIZE_CURSOR, esq = true, base = true)
        Borda(Modifier.align(Alignment.BottomEnd).size(e * 2), Cursor.SE_RESIZE_CURSOR, dir = true, base = true)
    }
}

@Composable
private fun FrameWindowScope.Borda(
    modifier: Modifier, cursor: Int,
    esq: Boolean = false, dir: Boolean = false, topo: Boolean = false, base: Boolean = false,
) {
    var inicio: Rectangle? = null
    var mouseInicio: java.awt.Point? = null
    Box(
        modifier
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(cursor)))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        inicio = window.bounds
                        mouseInicio = MouseInfo.getPointerInfo().location
                    },
                    onDrag = { alteracao, _ ->
                        alteracao.consume()
                        val b = inicio ?: return@detectDragGestures
                        val m0 = mouseInicio ?: return@detectDragGestures
                        val m = MouseInfo.getPointerInfo().location
                        val dx = m.x - m0.x
                        val dy = m.y - m0.y
                        val min = window.minimumSize
                        var x = b.x; var y = b.y; var w = b.width; var h = b.height
                        if (dir) w = (b.width + dx).coerceAtLeast(min.width)
                        if (base) h = (b.height + dy).coerceAtLeast(min.height)
                        if (esq) { w = (b.width - dx).coerceAtLeast(min.width); x = b.x + b.width - w }
                        if (topo) { h = (b.height - dy).coerceAtLeast(min.height); y = b.y + b.height - h }
                        window.setBounds(x, y, w, h)
                    },
                )
            },
    )
}

/**
 * Janelas sem decoração não ganham o arredondamento do Windows 11. Pede ao DWM (dwmapi) o canto
 * arredondado (DWMWA_WINDOW_CORNER_PREFERENCE = DWMWCP_ROUND) usando o PowerShell já presente no sistema,
 * sem dependência extra. Em outros sistemas, ou se falhar, a janela continua com cantos retos.
 */
private fun arredondarCantosNoWindows11() {
    if (!System.getProperty("os.name").orEmpty().startsWith("Windows")) return
    val pid = ProcessHandle.current().pid()
    val script = """
        Add-Type -TypeDefinition 'using System;using System.Runtime.InteropServices;public class DwmLume{[DllImport("dwmapi.dll")]public static extern int DwmSetWindowAttribute(IntPtr h,int a,ref int v,int s);}'
        for (${'$'}i=0; ${'$'}i -lt 40; ${'$'}i++) {
            ${'$'}h = (Get-Process -Id $pid).MainWindowHandle
            if (${'$'}h -ne [IntPtr]::Zero) { ${'$'}v = 2; [void][DwmLume]::DwmSetWindowAttribute(${'$'}h, 33, [ref]${'$'}v, 4); break }
            Start-Sleep -Milliseconds 250
        }
    """.trimIndent()
    Thread {
        runCatching {
            val codificado = java.util.Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE))
            ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-EncodedCommand", codificado)
                .redirectErrorStream(true).start().also { it.inputStream.readBytes() }.waitFor()
        }
    }.apply { isDaemon = true; start() }
}
