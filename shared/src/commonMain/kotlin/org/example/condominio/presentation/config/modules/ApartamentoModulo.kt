package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val apartamentoModulo = ModuloConfig(
    id = "apartamentos", titulo = "Apartamento", apoio = true,
    camposCriacao = listOf(campoRelacionamento("condominioId", "Condomínio"), campoTexto("bloco", "Bloco"), campoNumero("numero", "Número"), campoTexto("andar", "Andar"), campoTexto("interfone", "Interfone", false, "Opcional")),
    camposLista = listOf(CampoLista("bloco", "Bloco"), CampoLista("numero", "Número"), CampoLista("andar", "Andar"), CampoLista("condominioId", "ID do condomínio"))
)
