package org.example.condominio.presentation.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.components.CorBorda
import org.example.condominio.presentation.components.CorFundo
import org.example.condominio.presentation.components.CorTexto
import org.example.condominio.presentation.components.CorTextoSecundario
import org.example.condominio.presentation.components.CorVerde
import org.example.condominio.presentation.config.ModuloConfig
import org.example.condominio.presentation.config.modules.modulosPrincipais

@Composable
fun HomeScreen(
    aoAbrirModulo: (ModuloConfig) -> Unit,
    aoSair: () -> Unit
) {
    var confirmarSaida by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CorFundo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .width(520.dp)
        ) {
            Text(
                text = "Módulos disponíveis",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = CorTexto
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = "Selecione Usuário, Ocorrência ou Encomenda para continuar.",
                fontSize = 13.sp,
                color = CorTextoSecundario
            )

            Spacer(Modifier.height(11.dp))
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CorBorda)
            )
            Spacer(Modifier.height(22.dp))

            GradeModulos(modulosPrincipais, aoAbrirModulo)

            Spacer(Modifier.height(10.dp))
            Spacer(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CorBorda)
            )
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = { confirmarSaida = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(43.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = org.example.condominio.presentation.components.CorVermelho
                ),
                shape = RoundedCornerShape(5.dp)
            ) {
                Text("Voltar para o login")
            }
        }
    }

    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            title = { Text("Voltar para o login?") },
            text = { Text("Deseja sair da tela inicial e voltar para o login?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmarSaida = false
                        aoSair()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = org.example.condominio.presentation.components.CorVermelho
                    )
                ) {
                    Text("Voltar para o login")
                }
            },
            dismissButton = {
                Button(onClick = { confirmarSaida = false }) {
                    Text("Continuar")
                }
            }
        )
    }
}

@Composable
private fun GradeModulos(
    modulos: List<ModuloConfig>,
    aoAbrirModulo: (ModuloConfig) -> Unit
) {
    modulos.chunked(2).forEach { linha ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            linha.forEach { modulo ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(5.dp))
                        .background(CorVerde)
                        .clickable { aoAbrirModulo(modulo) }
                        .pointerHoverIcon(PointerIcon.Hand)
                        .padding(vertical = 15.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = modulo.titulo,
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (linha.size == 1) {
                Spacer(Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(14.dp))
    }
}
