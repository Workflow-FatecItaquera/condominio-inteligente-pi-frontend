package org.example.condominio.data.session

import android.content.Context
import android.content.SharedPreferences

private const val CHAVE = "sessao"

/** Preferências privadas do aplicativo: guardam só o token e o condomínio em uso, nunca a senha. */
private class ArmazenamentoDoAplicativo(private val preferencias: SharedPreferences) : ArmazenamentoSessao {
    override fun ler(): SessaoGuardada? = decodificarSessao(preferencias.getString(CHAVE, null))
    override fun gravar(sessao: SessaoGuardada) { preferencias.edit().putString(CHAVE, sessao.codificar()).apply() }
    override fun apagar() { preferencias.edit().remove(CHAVE).apply() }
}

private var preferenciasDaSessao: SharedPreferences? = null

/** Chamado pela Activity antes de montar as telas. */
fun manterSessaoNoAndroid(contexto: Context) {
    preferenciasDaSessao = contexto.applicationContext.getSharedPreferences("lume", Context.MODE_PRIVATE)
}

actual fun armazenamentoDaSessao(): ArmazenamentoSessao =
    preferenciasDaSessao?.let(::ArmazenamentoDoAplicativo) ?: ArmazenamentoVolatil()
