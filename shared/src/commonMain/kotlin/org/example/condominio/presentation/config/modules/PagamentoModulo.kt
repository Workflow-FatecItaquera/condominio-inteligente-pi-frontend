package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val pagamentoModulo = ModuloConfig(
    id = "pagamentos", titulo = "Pagamento",
    camposCriacao = listOf(
        campoRelacionamento("cobrancaId", "Cobrança"),
        campoDecimal("valor", "Valor pago"), campoData("dataPagamento", "Data de pagamento"),
        campoEscolha("formaPagamento", "Forma de pagamento", listOf("PIX", "Dinheiro", "Cartão", "Transferência", "Boleto", "Outro")),
        campoRelacionamento("confirmadoPorId", "Confirmado por")
    ),
    camposLista = listOf(CampoLista("cobrancaId", "ID da cobrança"), CampoLista("valor", "Valor pago"), CampoLista("dataPagamento", "Data do pagamento"), CampoLista("formaPagamento", "Forma de pagamento"), CampoLista("confirmadoPorId", "Confirmado por (ID)"))
)
