package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val reservaModulo = ModuloConfig(
    id = "reservas", titulo = "Reserva",
    camposCriacao = listOf(
        campoRelacionamento("usuarioId", "Usuário"),
        campoRelacionamento("areaComumId", "Área comum"),
        campoDataHora("inicio", "Data e hora de início"), campoDataHora("fim", "Data e hora de término"),
        campoTexto("motivo", "Motivo", dica = "Até 30 caracteres"),
        campoTexto("recorrencia", "Recorrência", false, "Opcional; até 30 caracteres")
    ),
    camposLista = listOf(CampoLista("usuarioId", "ID do usuário"), CampoLista("areaComumId", "ID da área comum"), CampoLista("inicio", "Início"), CampoLista("fim", "Término"), CampoLista("motivo", "Motivo"))
)
