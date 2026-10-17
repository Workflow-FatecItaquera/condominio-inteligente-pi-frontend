package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val visitanteModulo = ModuloConfig(
    id = "visitantes", titulo = "Visitante",
    camposCriacao = listOf(
        campoTexto("nome", "Nome"), campoTexto("email", "E-mail", false, "Opcional"),
        campoTexto("documento", "Documento"), campoTexto("telefone", "Telefone", false, "Opcional"),
        campoBooleano("visitaAutorizada", "Visita autorizada"),
        campoDataHora("ultimaVisita", "Data e hora da última visita", false), campoTexto("foto", "Foto (URL)", false, "Opcional")
    ),
    camposEdicao = listOf(
        campoTexto("nome", "Nome"), campoTexto("email", "E-mail", false, "Opcional"),
        campoTexto("documento", "Documento"), campoTexto("telefone", "Telefone", false, "Opcional"),
        campoBooleano("visitaAutorizada", "Visita autorizada"),
        campoDataHora("ultimaVisita", "Data e hora da última visita", false), campoTexto("foto", "Foto (URL)", false, "Opcional"),
        campoDataHora("dataRegistro", "Cadastrado em", false, somenteLeitura = true)
    ),
    camposLista = listOf(CampoLista("nome", "Nome"), CampoLista("documento", "Documento"), CampoLista("email", "E-mail"), CampoLista("visitaAutorizada", "Visita autorizada"))
)
