package org.example.condominio

import org.example.condominio.util.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormatosTest {

    @Test
    fun dataDigitadaViraOFormatoDoServidorEVolta() {
        assertEquals("2026-12-04", valorDaData("04122026", hora = false))
        assertEquals("04122026", digitosDaData("2026-12-04", hora = false))
        assertEquals("2026-12-04 09:30", valorDaData("041220260930", hora = true))
        // O calendário e o servidor entregam o horário com "T" e segundos.
        assertEquals("041220260930", digitosDaData("2026-12-04T09:30:00", hora = true))
        // Data colada no formato brasileiro.
        assertEquals("04122026", digitosDaData("04/12/2026", hora = false))
    }

    @Test
    fun dataIncompletaOuInexistenteFicaComoDigitosEEhApontada() {
        assertEquals("0412", valorDaData("0412", hora = false))
        assertFalse(dataImpossivel("0412", hora = false))
        assertEquals("31022026", valorDaData("31022026", hora = false))
        assertTrue(dataImpossivel("31022026", hora = false))
        assertTrue(dataImpossivel("041220262500", hora = true))
        assertNull("31022026".paraDataOuNull())
        assertNull("04122026".paraDataHoraOuNull())
    }

    @Test
    fun competenciaDigitadaComoMesEAno() {
        assertEquals("2026-12", valorDaCompetencia("122026"))
        assertEquals("122026", digitosDaCompetencia("2026-12"))
        assertFalse(competenciaValida(valorDaCompetencia("132026")))
    }

    @Test
    fun quantiaAceitaVirgulaPontoEValorColado() {
        assertEquals("150,5", quantiaDigitada("150,5"))
        assertEquals("150,", quantiaDigitada("150."))
        assertEquals("1234,56", quantiaDigitada("R$ 1.234,56"))
        assertEquals("1000", quantiaDigitada("1.000"))
        assertNull(quantiaDigitada("12,345"))
        assertNull(quantiaDigitada("abc"))
        assertEquals("150,50", quantiaDoCampo(150.5))
        assertEquals(1234.56, quantiaDigitada("1.234,56")!!.paraDecimalOuNull())
    }

    @Test
    fun cpfConfereOsDigitosVerificadores() {
        assertTrue(cpfValido("52998224725"))
        assertFalse(cpfValido("52998224724"))
        assertFalse(cpfValido("11111111111"))
        assertFalse(cpfValido("123"))
    }

    @Test
    fun campoDeTamanhoFixoNaoCortaTextoColado() {
        assertEquals("12345678901", digitosAceitos("123.456.789-01", "", 11))
        assertNull(digitosAceitos("123456789012", "12345678901", 11))
        assertEquals("123456789012", digitosAceitos("123456789012", "", 11))
        assertEquals("11988887777", telefoneAceito("+55 (11) 98888-7777", ""))
    }

    @Test
    fun nomeDePessoaAceitaAcentosHifenEApostrofo() {
        assertTrue(nomeDePessoaValido("Ana-Luísa D'Ávila"))
        assertFalse(nomeDePessoaValido("Ana 2"))
        assertEquals("João ", nomeDePessoaAceito("João 7!"))
    }
}
