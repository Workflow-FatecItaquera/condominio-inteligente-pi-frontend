package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val cobrancaModulo = ModuloConfig(
    id = "cobrancas", titulo = "Cobrança",
    camposCriacao = listOf(
        campoRelacionamento("apartamentoId", "Apartamento"),
        campoTexto("competencia", "Competência", dica = "AAAA-MM"), campoDecimal("valor", "Valor"),
        campoTexto("descricao", "Descrição"), campoData("vencimento", "Data de vencimento")
    ),
    camposLista = listOf(CampoLista("competencia", "Competência"), CampoLista("descricao", "Descrição"), CampoLista("valor", "Valor"), CampoLista("vencimento", "Vencimento"), CampoLista("apartamentoId", "ID do apartamento"))
)
