package org.example.condominio

import org.example.condominio.presentation.imagem.LIMITE_IMAGEM_PADRAO_BYTES
import org.example.condominio.presentation.imagem.MotivoFalhaSelecao
import org.example.condominio.presentation.imagem.validarImagem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ValidacaoImagemTest {

    @Test
    fun aceitaJpegEPngDentroDoLimite() {
        assertNull(validarImagem("image/jpeg", 1000))
        assertNull(validarImagem("image/png", LIMITE_IMAGEM_PADRAO_BYTES))
        assertNull(validarImagem("IMAGE/PNG", 10))
    }

    @Test
    fun recusaTipoTamanhoEArquivoVazio() {
        assertEquals(MotivoFalhaSelecao.TIPO_NAO_SUPORTADO, validarImagem("image/gif", 1000))
        assertEquals(MotivoFalhaSelecao.TIPO_NAO_SUPORTADO, validarImagem("", 1000))
        assertEquals(MotivoFalhaSelecao.ARQUIVO_VAZIO, validarImagem("image/png", 0))
        assertEquals(MotivoFalhaSelecao.ARQUIVO_MUITO_GRANDE, validarImagem("image/jpeg", LIMITE_IMAGEM_PADRAO_BYTES + 1))
    }
}
