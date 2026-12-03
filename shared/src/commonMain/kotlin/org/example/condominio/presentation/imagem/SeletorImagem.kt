package org.example.condominio.presentation.imagem

import androidx.compose.runtime.Composable

/** Limite inicial de tamanho da fotografia: 1 MB (1.048.576 bytes). */
const val LIMITE_IMAGEM_PADRAO_BYTES: Int = 1024 * 1024

/** Tipos MIME aceitos pelos seletores de imagem. */
val TIPOS_IMAGEM_ACEITOS: List<String> = listOf("image/jpeg", "image/png")

/**
 * Fotografia escolhida pelo usuario, ja lida e validada.
 *
 * @property nome nome do arquivo, como informado pelo sistema (ex.: "porteiro.jpg").
 * @property tipoMime "image/jpeg" ou "image/png".
 * @property bytes conteudo binario completo do arquivo.
 */
class ImagemSelecionada(
    val nome: String,
    val tipoMime: String,
    val bytes: ByteArray,
) {
    val tamanhoBytes: Int get() = bytes.size

    override fun toString(): String = "ImagemSelecionada(nome=$nome, tipoMime=$tipoMime, tamanhoBytes=$tamanhoBytes)"
}

/** Motivos pelos quais uma selecao pode falhar. */
enum class MotivoFalhaSelecao {
    TIPO_NAO_SUPORTADO,
    ARQUIVO_MUITO_GRANDE,
    ARQUIVO_VAZIO,
    ERRO_LEITURA,
    SELETOR_INDISPONIVEL,
}

/** Resultado entregue ao chamador apos cada abertura do seletor. */
sealed interface ResultadoSelecao {
    /** O usuario escolheu uma imagem valida. */
    class Selecionada(val imagem: ImagemSelecionada) : ResultadoSelecao

    /** O usuario fechou o seletor sem escolher nada. */
    data object Cancelada : ResultadoSelecao

    /** Nada foi selecionado por causa de [motivo]; [mensagem] pode ser exibida ao usuario. */
    class Falha(val motivo: MotivoFalhaSelecao, val mensagem: String) : ResultadoSelecao
}

/**
 * Contrato minimo de um seletor de imagens, igual em todas as plataformas.
 *
 * Cada plataforma implementa [rememberSeletorImagem]. [abrir] apenas dispara a selecao; o resultado chega de forma
 * assincrona no callback informado na criacao do seletor, uma vez por chamada a [abrir].
 * Em Web, [abrir] deve ser chamado diretamente de um clique do usuario.
 */
interface SeletorImagem {
    fun abrir()
}

/** Seletor de imagens da plataforma. [aoConcluir] recebe o resultado de cada abertura. */
@Composable
expect fun rememberSeletorImagem(
    limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES,
    aoConcluir: (ResultadoSelecao) -> Unit,
): SeletorImagem

/** Tipo deduzido dos primeiros bytes; nulo se nao for JPEG nem PNG. */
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

/** Transforma o conteudo lido em resultado, decidindo o tipo pelo proprio arquivo. */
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

/**
 * Validacao comum a todas as plataformas. Retorna `null` se a imagem e valida ou o
 * motivo da recusa. Implementacoes Android/Desktop devem reutiliza-la.
 */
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

/** Mensagem em portugues para exibir ao usuario. */
fun mensagemDaFalha(motivo: MotivoFalhaSelecao, limiteBytes: Int = LIMITE_IMAGEM_PADRAO_BYTES): String = when (motivo) {
    MotivoFalhaSelecao.TIPO_NAO_SUPORTADO -> "Formato não suportado. Escolha uma imagem JPEG ou PNG."
    MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE -> "A imagem excede o limite de ${limiteBytes / 1024} KB."
    MotivoFalhaSelecao.ARQUIVO_VAZIO -> "O arquivo selecionado está vazio."
    MotivoFalhaSelecao.ERRO_LEITURA -> "Não foi possível ler o arquivo selecionado."
    MotivoFalhaSelecao.SELETOR_INDISPONIVEL -> "O seletor de arquivos não está disponível neste dispositivo."
}
