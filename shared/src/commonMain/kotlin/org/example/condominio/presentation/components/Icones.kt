package org.example.condominio.presentation.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private val caminhos = mapOf(
    "home" to "M3 11 12 3l9 8v10h-6v-7H9v7H3z",
    "cal" to "M3 6h18v15H3z M7 3v6m10-6v6M3 11h18m-13 4h3",
    "person" to "M16 8a4 4 0 1 1-8 0 4 4 0 0 1 8 0 M4 21v-2a8 8 0 0 1 16 0v2",
    "box" to "M3 7l9-5 9 5v11l-9 5-9-5z M3 7l9 5 9-5m-9 5v11M7 5l10 5",
    "pass" to "M2 5h20v14H2z M6 10h4m-4 4h6m4-5v6",
    "sun" to "M16 12a4 4 0 1 1-8 0 4 4 0 0 1 8 0 M12 2v3m0 14v3M2 12h3m14 0h3M5 5l2 2m10 10 2 2M5 19l2-2M17 7l2-2",
    "grid" to "M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z",
    "flag" to "M5 22V3q4-3 8 0t7 0v10q-4 3-8 0t-7 0",
    "wallet" to "M3 6h17v15H3z M3 6l14-4v4m-2 6h6v5h-6z",
    "chart" to "M3 3v18h19M7 17v-5m5 5V8m5 9V5",
    "building" to "M4 21V3h14v18m-16 0h20M8 7h2m3 0h2m-7 4h2m3 0h2m-5 10v-5h4v5",
    "link" to "M9 14l6-6m-4-2 2-2a5 5 0 0 1 7 7l-2 2m-4 3-2 2a5 5 0 0 1-7-7l2-2",
    "bell" to "M5 17h14l-2-4V9a5 5 0 0 0-10 0v4z M10 20q2 3 4 0",
    "arrow" to "m9 5 7 7-7 7",
    "back" to "m15 5-7 7 7 7",
    "check" to "m4 12 5 5L20 6",
    "search" to "M16 10a6 6 0 1 1-12 0 6 6 0 0 1 12 0m-2 5 6 6",
    "lock" to "M5 10h14v11H5z M8 10V7a4 4 0 0 1 8 0v3",
    "clock" to "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0m-10-6v7l4 2",
    "menu" to "M4 7h16M4 12h16M4 17h16",
    "exit" to "M9 4H4v16h5 M10 12h12m-5-5 5 5-5 5",
    "camera" to "M3 7h4l2-3h6l2 3h4v13H3z M16 13a4 4 0 1 1-8 0 4 4 0 0 1 8 0",
    "gate" to "M3 21V5m18 16V5M3 9h18M3 15h18M8 9v6m4-6v6m4-6v6",
    "alert" to "M12 3 2 20h20z M12 10v5m0 3v.01",
    "edit" to "M4 20h4L19 9l-4-4L4 16z M13 7l4 4",
    "refresh" to "M20 12a8 8 0 1 1-2.5-5.8 M20 4v5h-5"
)

val icones by lazy {
    caminhos.mapValues { (nome, d) ->
        ImageVector.Builder(nome, 24.dp, 24.dp, 24f, 24f)
            .addPath(pathData = addPathNodes(d), stroke = SolidColor(Color.Black), strokeLineWidth = 1.65f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round).build()
    }
}
