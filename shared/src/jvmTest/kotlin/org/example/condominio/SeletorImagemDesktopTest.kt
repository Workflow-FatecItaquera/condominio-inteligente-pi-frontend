package org.example.condominio

import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import org.example.condominio.presentation.imagem.MotivoFalhaSelecao
import org.example.condominio.presentation.imagem.ResultadoSelecao
import org.example.condominio.presentation.imagem.lerImagemDoArquivo

class SeletorImagemDesktopTest {

    private val pasta = Files.createTempDirectory("lumen-imagens").toFile().apply { deleteOnExit() }
    private val png = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3)

    private fun arquivo(nome: String, bytes: ByteArray) = File(pasta, nome).apply { writeBytes(bytes); deleteOnExit() }

    private fun motivo(resultado: ResultadoSelecao) = assertIs<ResultadoSelecao.Falha>(resultado).motivo

    @Test
    fun entregaNomeBytesETipoDeduzidoDoConteudo() {
        val imagem = assertIs<ResultadoSelecao.Selecionada>(lerImagemDoArquivo(arquivo("foto.jpg", png))).imagem
        assertEquals("foto.jpg", imagem.nome)
        assertEquals("image/png", imagem.tipoMime)
        assertContentEquals(png, imagem.bytes)
    }

    @Test
    fun recusaTextoComExtensaoDeImagemArquivoGrandeVazioEAusente() {
        assertEquals(MotivoFalhaSelecao.TIPO_NAO_SUPORTADO, motivo(lerImagemDoArquivo(arquivo("x.png", "texto".encodeToByteArray()))))
        assertEquals(MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE, motivo(lerImagemDoArquivo(arquivo("g.png", png), png.size - 1)))
        assertEquals(MotivoFalhaSelecao.ARQUIVO_VAZIO, motivo(lerImagemDoArquivo(arquivo("v.png", ByteArray(0)))))
        assertEquals(MotivoFalhaSelecao.ERRO_LEITURA, motivo(lerImagemDoArquivo(File(pasta, "nao-existe.png"))))
    }
}
