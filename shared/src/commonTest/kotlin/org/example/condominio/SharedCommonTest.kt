package org.example.condominio

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.Json
import org.example.condominio.domain.model.Usuario
import org.example.condominio.presentation.config.modules.todosModulos
import org.example.condominio.util.dataFormatada
import org.example.condominio.util.moeda
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraDataOuNull
import org.example.condominio.util.paraDecimalOuNull
import org.example.condominio.util.paraTextoIso
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class SharedCommonTest {

    @Test
    fun todasAsOnzeEntidadesEstaoDisponiveisNaHome() {
        assertEquals(
            setOf(
                "usuarios", "condominios", "apartamentos", "visitantes", "reservas", "areascomuns",
                "pagamentos", "cobrancas", "despesas", "ocorrencias", "encomendas"
            ),
            todosModulos.map { it.id }.toSet()
        )
        assertEquals(11, todosModulos.size)
    }

    @Test
    fun idsDosModulosNaoSeRepetem() {
        assertEquals(todosModulos.size, todosModulos.map { it.id }.toSet().size)
    }

    @Test
    fun converteDecimalComVirgulaOuPonto() {
        assertEquals(150.5, "150,50".paraDecimalOuNull())
        assertEquals(150.5, "150.5".paraDecimalOuNull())
        assertNull("abc".paraDecimalOuNull())
    }

    @Test
    fun converteDataEDataHora() {
        assertEquals(LocalDate(2026, 3, 15), "2026-03-15".paraDataOuNull())
        assertNull("15/03/2026".paraDataOuNull())
        assertEquals(LocalDateTime(2026, 3, 15, 10, 30, 0), "2026-03-15T10:30".paraDataHoraOuNull())
        assertEquals(LocalDateTime(2026, 3, 15, 10, 30, 0), "2026-03-15 10:30:00".paraDataHoraOuNull())
        assertEquals(LocalDateTime(2026, 3, 15, 10, 30, 0), "2026-03-15T10:30:00Z".paraDataHoraOuNull())
        assertNull("".paraDataHoraOuNull())
        assertEquals("2026-03-15T10:30:00", LocalDateTime(2026, 3, 15, 10, 30, 0).paraTextoIso())
    }

    @Test
    fun formataValoresParaOsCards() {
        assertEquals("R$ 1.234,50", 1234.5.moeda())
        assertEquals("15/03/2026", LocalDate(2026, 3, 15).dataFormatada())
    }

    @Test
    fun usuarioAceitaPapeisComoListaOuTexto() {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        val comLista = json.decodeFromString<Usuario>(
            """{"id":1,"nome":"Ana","cpf":"12345678901","papeis":["ADMIN","SINDICO"],"dataCadastro":"2026-01-01T10:00:00Z"}"""
        )
        assertEquals("ADMIN, SINDICO", comLista.papeis)
        assertNotNull(comLista.dataCadastro)

        val comTexto = json.decodeFromString<Usuario>("""{"id":2,"nome":"Bia","papeis":"MORADOR"}""")
        assertEquals("MORADOR", comTexto.papeis)
    }
}
