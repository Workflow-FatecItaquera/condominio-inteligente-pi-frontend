package org.example.condominio.presentation.imagem

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Seletor de fotos do próprio Android: o aplicativo recebe acesso apenas à imagem escolhida,
 * sem permissão de armazenamento.
 */
@Composable
actual fun rememberSeletorImagem(limiteBytes: Int, aoConcluir: (ResultadoSelecao) -> Unit): SeletorImagem {
    val contexto = LocalContext.current.applicationContext
    val escopo = rememberCoroutineScope()
    val retorno by rememberUpdatedState(aoConcluir)
    val lancador = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) retorno(ResultadoSelecao.Cancelada)
        else escopo.launch { retorno(withContext(Dispatchers.IO) { ler(contexto, uri, limiteBytes) }) }
    }
    return remember(lancador, limiteBytes) {
        object : SeletorImagem {
            override fun abrir() {
                try {
                    lancador.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                } catch (e: Exception) {
                    retorno(falhaDaSelecao(MotivoFalhaSelecao.SELETOR_INDISPONIVEL, limiteBytes))
                }
            }
        }
    }
}

private fun ler(contexto: Context, uri: Uri, limiteBytes: Int): ResultadoSelecao = try {
    // Lê no máximo um byte além do limite: um arquivo enorme não vai inteiro para a memória.
    val conteudo = contexto.contentResolver.openInputStream(uri)?.use { entrada ->
        val saida = ByteArrayOutputStream()
        val bloco = ByteArray(16 * 1024)
        while (saida.size() <= limiteBytes) {
            val lidos = entrada.read(bloco)
            if (lidos < 0) break
            saida.write(bloco, 0, lidos)
        }
        saida.toByteArray()
    }
    if (conteudo == null) falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
    else resultadoDaLeitura(
        nomeDoArquivo(contexto, uri),
        if (conteudo.size <= limiteBytes) prepararParaTela(conteudo) else conteudo,
        limiteBytes
    )
} catch (e: Exception) {
    falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
}

private const val LADO_MAXIMO = 4096
private const val QUALIDADE_JPEG = 92

private fun prepararParaTela(original: ByteArray): ByteArray {
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(original, 0, original.size, medidas)
    val maiorLado = maxOf(medidas.outWidth, medidas.outHeight)
    val jpeg = tipoPeloConteudo(original) == "image/jpeg"
    val orientacao = if (jpeg) ExifInterface(ByteArrayInputStream(original))
        .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
    else ExifInterface.ORIENTATION_NORMAL
    val giro = giroPara(orientacao)
    if (maiorLado <= 0 || (maiorLado <= LADO_MAXIMO && giro.isIdentity)) return original
    var amostra = 1
    while (maiorLado / amostra > LADO_MAXIMO) amostra *= 2
    val reduzida = BitmapFactory.decodeByteArray(
        original, 0, original.size, BitmapFactory.Options().apply { inSampleSize = amostra }
    ) ?: return original
    val pronta = if (giro.isIdentity) reduzida
    else Bitmap.createBitmap(reduzida, 0, 0, reduzida.width, reduzida.height, giro, true)
    val saida = ByteArrayOutputStream()
    pronta.compress(if (jpeg) Bitmap.CompressFormat.JPEG else Bitmap.CompressFormat.PNG, QUALIDADE_JPEG, saida)
    return saida.toByteArray()
}

private fun giroPara(orientacao: Int) = Matrix().apply {
    when (orientacao) {
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
        ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> { postRotate(90f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
        ExifInterface.ORIENTATION_TRANSVERSE -> { postRotate(270f); postScale(-1f, 1f) }
        ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
    }
}

private fun nomeDoArquivo(contexto: Context, uri: Uri): String =
    contexto.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "fotografia"
