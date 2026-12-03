package org.example.condominio.presentation.imagem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import javax.swing.SwingUtilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val EXTENSOES = listOf("jpg", "jpeg", "png")

/** Seletor de arquivos do sistema operacional. */
@Composable
actual fun rememberSeletorImagem(limiteBytes: Int, aoConcluir: (ResultadoSelecao) -> Unit): SeletorImagem {
    val escopo = rememberCoroutineScope()
    val retorno by rememberUpdatedState(aoConcluir)
    return remember(limiteBytes) {
        object : SeletorImagem {
            private var aberto = false

            override fun abrir() {
                if (aberto) return
                aberto = true
                // Abre depois de o clique terminar, para a janela não ficar presa ao evento.
                SwingUtilities.invokeLater {
                    val escolha = runCatching { escolherArquivo() }
                    aberto = false
                    val arquivo = escolha.getOrNull()
                    when {
                        escolha.isFailure -> retorno(falhaDaSelecao(MotivoFalhaSelecao.SELETOR_INDISPONIVEL, limiteBytes))
                        arquivo == null -> retorno(ResultadoSelecao.Cancelada)
                        else -> escopo.launch {
                            retorno(withContext(Dispatchers.IO) { lerImagemDoArquivo(arquivo, limiteBytes) })
                        }
                    }
                }
            }
        }
    }
}

private fun escolherArquivo(): File? {
    val dialogo = FileDialog(null as Frame?, "Escolher fotografia (JPEG ou PNG)", FileDialog.LOAD)
    try {
        // O Windows ignora o filtro por código; o padrão no campo do nome faz o mesmo papel.
        if (System.getProperty("os.name").startsWith("Windows")) dialogo.file = EXTENSOES.joinToString(";") { "*.$it" }
        else dialogo.setFilenameFilter { _, nome -> nome.substringAfterLast('.').lowercase() in EXTENSOES }
        dialogo.isVisible = true
        return dialogo.files.firstOrNull()
    } finally {
        dialogo.dispose()
    }
}

/** Lê e valida o arquivo escolhido; o tamanho é conferido antes da leitura. */
fun lerImagemDoArquivo(arquivo: File, limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES): ResultadoSelecao = try {
    if (arquivo.isFile && arquivo.length() > limiteBytes)
        falhaDaSelecao(MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE, limiteBytes)
    else resultadoDaLeitura(arquivo.name, arquivo.readBytes(), limiteBytes)
} catch (e: Exception) {
    falhaDaSelecao(MotivoFalhaSelecao.ERRO_LEITURA, limiteBytes)
}
