package org.example.condominio

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.example.condominio.presentation.config.modules.todosModulos

class SharedCommonTest {

    @Test
    fun somenteUsuarioOcorrenciaEEncomendaEstaoDisponiveis() {
        assertEquals(
            setOf("usuarios", "ocorrencias", "encomendas"),
            todosModulos.map { it.id }.toSet()
        )
    }

    @Test
    fun modulosPossuemCamposParaAsTelas() {
        assertFalse(todosModulos.isEmpty())
        todosModulos.forEach { modulo ->
            assertFalse(
                modulo.camposCriacao.isEmpty(),
                "${modulo.titulo} não tem campos de cadastro"
            )
        }
    }

    @Test
    fun camposDoFormularioNaoSeRepetemNoMesmoModulo() {
        todosModulos.forEach { modulo ->
            val chaves = modulo.camposCriacao.map { it.chave }
            assertEquals(
                chaves.size,
                chaves.toSet().size,
                "Campos repetidos em ${modulo.titulo}"
            )
        }
    }
}
