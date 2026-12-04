package org.example.condominio.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.condominio.presentation.imagem.LIMITE_IMAGEM_PADRAO_BYTES
import org.example.condominio.presentation.imagem.rememberSeletorImagem
import org.example.condominio.presentation.imagem.tamanhoPorExtenso
import org.example.condominio.presentation.viewmodel.EdicaoDeFoto
import org.jetbrains.compose.resources.decodeToImageBitmap

/** Campo de fotografia dos formulários: escolher, ver a prévia, trocar e remover. Só vale ao Gravar. */
@Composable
fun CampoFotografia(edicao: EdicaoDeFoto, nome: String, habilitado: Boolean = true, rotulo: String = "Fotografia") {
    val seletor = rememberSeletorImagem(aoConcluir = edicao::escolher)
    val nova = edicao.selecionada
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(rotulo, color = LocalRotulo.current, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val quadro = Modifier.size(112.dp)
            if (nova == null) FotoDoVisitante(edicao.gravada.takeUnless { edicao.remover }, nome.ifBlank { "?" }, quadro)
            else {
                val previa = remember(nova) { runCatching { nova.bytes.decodeToImageBitmap() }.getOrNull() }
                val forma = RoundedCornerShape(13.dp)
                Box(quadro.clip(forma).border(1.dp, CorBorda, forma), contentAlignment = Alignment.Center) {
                    if (previa == null) Text("sem prévia", color = CorVermelho, fontSize = 11.sp)
                    else Image(previa, "Prévia da fotografia escolhida", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    when {
                        nova != null -> "${nova.nome} · ${(nova.tamanhoBytes + 1023) / 1024} KB. Será enviada ao Gravar."
                        edicao.remover -> "A fotografia será removida ao Gravar."
                        edicao.gravada != null -> "Fotografia gravada."
                        else -> "Sem fotografia."
                    },
                    color = CorTextoSecundario, fontSize = 12.sp
                )
                BotaoSecundario(
                    if (nova != null || edicao.gravada != null) "Trocar fotografia" else "Escolher fotografia",
                    { if (habilitado) seletor.abrir() }
                )
                when {
                    nova != null -> TextButton(onClick = edicao::limpar, enabled = habilitado, modifier = Modifier.mao(habilitado)) { Text("Descartar escolha") }
                    edicao.remover -> TextButton(onClick = edicao::desfazerRemocao, enabled = habilitado, modifier = Modifier.mao(habilitado)) { Text("Manter a fotografia") }
                    edicao.gravada != null -> TextButton(onClick = edicao::pedirRemocao, enabled = habilitado, modifier = Modifier.mao(habilitado)) {
                        Text("Remover fotografia", color = CorVermelho)
                    }
                }
            }
        }
        Text("JPEG ou PNG, até ${tamanhoPorExtenso(LIMITE_IMAGEM_PADRAO_BYTES)}.", color = CorTextoSecundario, fontSize = 12.sp)
        edicao.aviso?.let { Text(it, color = CorVermelho, fontSize = 13.sp) }
        if (edicao.enviando) LinearProgressIndicator(Modifier.fillMaxWidth(), color = CorTerracota, trackColor = CorAreia)
    }
}
