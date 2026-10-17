package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val ocorrenciaModulo = ModuloConfig(
    id = "ocorrencias", titulo = "Ocorrência",
    camposCriacao = listOf(
        campoRelacionamento("condominioId", "Condomínio"),
        campoEscolha("categoria", "Categoria", listOf("Manutenção", "Segurança", "Barulho", "Cobrança indevida", "Limpeza", "Outro")),
        campoTexto("descricao", "Descrição", dica = "Descreva com pelo menos 10 caracteres"),
        campoEscolha("status", "Status", listOf("Aberta", "Em andamento", "Resolvida"))
    ),
    camposLista = listOf(CampoLista("categoria", "Categoria"), CampoLista("descricao", "Descrição"), CampoLista("status", "Status"), CampoLista("condominioId", "ID do condomínio"), CampoLista("criadaEm", "Criada em"))
)
