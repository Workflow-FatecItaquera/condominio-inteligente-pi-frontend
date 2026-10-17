package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val condominioModulo = ModuloConfig(
    id = "condominios", titulo = "Condomínio", apoio = true,
    camposCriacao = listOf(campoTexto("nome", "Nome"), campoTexto("rua", "Rua"), campoNumero("numero", "Número"), campoTexto("bairro", "Bairro"), campoTexto("cidade", "Cidade"), campoTexto("cnpj", "CNPJ", dica = "14 números"), campoTexto("foto", "Foto (URL)", false, "Opcional")),
    camposLista = listOf(CampoLista("nome", "Nome"), CampoLista("cidade", "Cidade"), CampoLista("bairro", "Bairro"), CampoLista("cnpj", "CNPJ"))
)
