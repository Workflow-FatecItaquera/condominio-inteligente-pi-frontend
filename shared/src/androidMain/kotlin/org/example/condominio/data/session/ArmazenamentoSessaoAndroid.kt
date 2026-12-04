package org.example.condominio.data.session

// Android: guardar em disco exige um Context (SharedPreferences) ligado na MainActivity. Fica fora desta etapa.
actual fun armazenamentoDaSessao(): ArmazenamentoSessao = ArmazenamentoVolatil()
