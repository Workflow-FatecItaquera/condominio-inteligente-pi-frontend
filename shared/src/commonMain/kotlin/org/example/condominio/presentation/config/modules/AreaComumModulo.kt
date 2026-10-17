package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val areaComumModulo = ModuloConfig(
    id = "areascomuns", titulo = "Área comum",
    camposCriacao = listOf(
        campoRelacionamento("condominioId", "Condomínio"),
        campoTexto("nome", "Nome"), campoTexto("tipo", "Tipo"), campoNumero("capacidade", "Capacidade"), campoTexto("foto", "Foto (URL)", false, "Opcional")
    ),
    camposLista = listOf(CampoLista("nome", "Nome"), CampoLista("tipo", "Tipo"), CampoLista("capacidade", "Capacidade"), CampoLista("condominioId", "ID do condomínio"))
)
