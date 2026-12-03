package org.example.condominio.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.coroutines.cancellation.CancellationException
import org.example.condominio.data.repository.RepositorioRemotoImagem
import org.jetbrains.compose.resources.decodeToImageBitmap

private sealed interface EstadoDaFoto {
    data object Carregando : EstadoDaFoto
    class Pronta(val imagem: ImageBitmap) : EstadoDaFoto
    data object Falha : EstadoDaFoto
}

/** Carregador usado por [FotoDoVisitante]: baixa os bytes com o token da sessão e os desenha. */
fun carregadorDeFoto(imagens: RepositorioRemotoImagem): @Composable (String, String, Modifier) -> Unit =
    { referencia, descricao, modificador -> FotoDoServidor(imagens, referencia, descricao, modificador) }

@Composable
private fun FotoDoServidor(imagens: RepositorioRemotoImagem, referencia: String, descricao: String, modifier: Modifier) {
    val contexto = imagens.contextoAtual
    var tentativa by remember(referencia) { mutableIntStateOf(0) }
    // Trocar a referência, a sessão ou o condomínio apaga a imagem anterior antes de buscar a nova.
    var estado by remember(referencia, contexto) { mutableStateOf<EstadoDaFoto>(EstadoDaFoto.Carregando) }
    LaunchedEffect(referencia, contexto, imagens.alteracoes, tentativa) {
        estado = try {
            EstadoDaFoto.Pronta(imagens.baixar(referencia).decodeToImageBitmap())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            EstadoDaFoto.Falha
        }
    }
    var largura by remember { mutableIntStateOf(0) }
    val grande = with(LocalDensity.current) { largura.toDp() } > 150.dp
    Box(modifier.onSizeChanged { largura = it.width }, contentAlignment = Alignment.Center) {
        when (val atual = estado) {
            EstadoDaFoto.Carregando -> CircularProgressIndicator(Modifier.size(20.dp), color = CorTerracota, strokeWidth = 2.dp)
            // Em destaque a fotografia aparece inteira; nas miniaturas ela preenche o quadro.
            is EstadoDaFoto.Pronta -> Image(atual.imagem, descricao, Modifier.fillMaxSize(),
                contentScale = if (grande) ContentScale.Fit else ContentScale.Crop)
            EstadoDaFoto.Falha -> Text("falha na foto\ntoque para repetir",
                Modifier.fillMaxSize().mao().clickable { estado = EstadoDaFoto.Carregando; tentativa++ }.wrapContentSize(),
                color = CorVermelho, fontSize = 9.sp, lineHeight = 12.sp, textAlign = TextAlign.Center)
        }
    }
}
