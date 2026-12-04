package org.example.condominio.presentation.imagem

import androidx.compose.runtime.Composable

const val LIMITE_IMAGEM_PADRAO_BYTES: Int = 10 * 1024 * 1024

val TIPOS_IMAGEM_ACEITOS: List<String> = listOf("image/jpeg", "image/png")

class ImagemSelecionada(
    val nome: String,
    val tipoMime: String,
    val bytes: ByteArray,
) {
    val tamanhoBytes: Int get() = bytes.size

    override fun toString(): String = "ImagemSelecionada(nome=$nome, tipoMime=$tipoMime, tamanhoBytes=$tamanhoBytes)"
}

enum class MotivoFalhaSelecao {
    TIPO_NAO_SUPORTADO,
    ARQUIVO_MUITO_GRANDE,
    ARQUIVO_VAZIO,
    ERRO_LEITURA,
    SELETOR_INDISPONIVEL,
}

sealed interface ResultadoSelecao {
    class Selecionada(val imagem: ImagemSelecionada) : ResultadoSelecao

    data object Cancelada : ResultadoSelecao

    class Falha(val motivo: MotivoFalhaSelecao, val mensagem: String) : ResultadoSelecao
}

/**
 * Seletor de imagens, igual em todas as plataformas. [abrir] só dispara a seleção; o resultado chega
 * depois, uma vez por chamada. Na Web, chame [abrir] diretamente de um clique.
 */
interface SeletorImagem {
    fun abrir()
}

@Composable
expect fun rememberSeletorImagem(
    limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES,
    aoConcluir: (ResultadoSelecao) -> Unit,
): SeletorImagem

fun tipoPeloConteudo(bytes: ByteArray): String? {
    fun comeca(vararg assinatura: Int) =
        bytes.size >= assinatura.size && assinatura.indices.all { bytes[it] == assinatura[it].toByte() }
    return when {
        comeca(0xFF, 0xD8, 0xFF) -> "image/jpeg"
        comeca(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) -> "image/png"
        else -> null
    }
}

fun falhaDaSelecao(motivo: MotivoFalhaSelecao, limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES) =
    ResultadoSelecao.Falha(motivo, mensagemDaFalha(motivo, limiteBytes))

fun resultadoDaLeitura(nome: String, bytes: ByteArray, limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES): ResultadoSelecao {
    val tipo = tipoPeloConteudo(bytes).orEmpty()
    val motivo = when {
        bytes.isEmpty() -> MotivoFalhaSelecao.ARQUIVO_VAZIO
        bytes.size > limiteBytes -> MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE
        else -> validarImagem(tipo, bytes.size, limiteBytes)
    }
    return if (motivo != null) falhaDaSelecao(motivo, limiteBytes)
    else ResultadoSelecao.Selecionada(ImagemSelecionada(nome, tipo, bytes))
}

fun validarImagem(
    tipoMime: String,
    tamanhoBytes: Int,
    limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES,
): MotivoFalhaSelecao? = when {
    tipoMime.lowercase() !in TIPOS_IMAGEM_ACEITOS -> MotivoFalhaSelecao.TIPO_NAO_SUPORTADO
    tamanhoBytes <= 0 -> MotivoFalhaSelecao.ARQUIVO_VAZIO
    tamanhoBytes > limiteBytes -> MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE
    else -> null
}

fun tamanhoPorExtenso(bytes: Int): String {
    val mega = 1024 * 1024
    return if (bytes >= mega && bytes % mega == 0) "${bytes / mega} MB" else "${(bytes + 1023) / 1024} KB"
}

fun mensagemDaFalha(motivo: MotivoFalhaSelecao, limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES): String = when (motivo) {
    MotivoFalhaSelecao.TIPO_NAO_SUPORTADO -> "Formato não suportado. Escolha uma imagem JPEG ou PNG."
    MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE -> "A imagem excede o limite de ${tamanhoPorExtenso(limiteBytes)}."
    MotivoFalhaSelecao.ARQUIVO_VAZIO -> "O arquivo selecionado está vazio."
    MotivoFalhaSelecao.ERRO_LEITURA -> "Não foi possível ler o arquivo selecionado."
    MotivoFalhaSelecao.SELETOR_INDISPONIVEL -> "O seletor de arquivos não está disponível neste dispositivo."
}
