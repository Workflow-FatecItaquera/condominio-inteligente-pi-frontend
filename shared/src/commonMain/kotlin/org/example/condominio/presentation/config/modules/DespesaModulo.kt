package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val despesaModulo = ModuloConfig(
    id = "despesas", titulo = "Despesa", apoio = true,
    camposCriacao = listOf(campoRelacionamento("condominioId", "Condomínio"), campoTexto("descricao", "Descrição"), campoTexto("categoria", "Categoria"), campoDecimal("valor", "Valor"), campoData("vencimento", "Vencimento"), campoData("dataPagamento", "Data do pagamento", false)),
    camposLista = listOf(CampoLista("descricao", "Descrição"), CampoLista("categoria", "Categoria"), CampoLista("valor", "Valor"), CampoLista("vencimento", "Vencimento"), CampoLista("dataPagamento", "Data do pagamento"))
)
