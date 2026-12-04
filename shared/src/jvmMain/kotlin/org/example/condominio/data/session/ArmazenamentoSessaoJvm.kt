package org.example.condominio.data.session

// Desktop: não havia persistência de sessão e esta etapa não cria uma. Decisão do grupo, se desejarem.
actual fun armazenamentoDaSessao(): ArmazenamentoSessao = ArmazenamentoVolatil()
