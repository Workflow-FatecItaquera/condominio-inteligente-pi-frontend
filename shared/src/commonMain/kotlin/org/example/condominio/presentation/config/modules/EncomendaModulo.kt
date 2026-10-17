package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val encomendaModulo = ModuloConfig(
    id = "encomendas", titulo = "Encomenda",
    camposCriacao = listOf(
        campoRelacionamento("apartamentoId", "Apartamento"),
        campoTexto("codigo", "Código"), campoTexto("descricao", "Descrição"), campoDataHora("recebidaEm", "Recebida em"),
        campoDataHora("retiradaEm", "Retirada em", false), campoEscolha("status", "Status", listOf("Pendente", "Recebida", "Retirada"))
    ),
    camposLista = listOf(CampoLista("codigo", "Código"), CampoLista("descricao", "Descrição"), CampoLista("status", "Status"), CampoLista("apartamentoId", "ID do apartamento"), CampoLista("recebidaEm", "Recebida em"))
)
