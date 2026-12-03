package org.example.condominio.presentation.imagem

import android.content.Context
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
    else resultadoDaLeitura(nomeDoArquivo(contexto, uri), conteudo, limiteBytes)
} catch (e: Exception) {
    falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
}

private fun nomeDoArquivo(contexto: Context, uri: Uri): String =
    contexto.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "fotografia"
