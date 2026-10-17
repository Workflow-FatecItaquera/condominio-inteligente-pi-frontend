package org.example.condominio.presentation.config.modules

import org.example.condominio.presentation.config.CampoLista
import org.example.condominio.presentation.config.ModuloConfig


val usuarioModulo = ModuloConfig(
    id = "usuarios", titulo = "Usuário",
    camposCriacao = listOf(
        campoTexto("nome", "Nome"), campoTexto("cpf", "CPF", dica = "Somente 11 números"),
        campoTexto("email", "E-mail", dica = "nome@exemplo.com"), campoSenha("senha", "Senha"),
        campoTexto("telefone", "Telefone", false, "Opcional")
    ),
    camposEdicao = listOf(
        campoTexto("nome", "Nome"), campoTexto("cpf", "CPF", dica = "Somente 11 números"),
        campoTexto("telefone", "Telefone", false, "Opcional"), campoTexto("foto", "Foto (URL)", false, "Opcional"),
        campoEscolha("papeis", "Papel", listOf("MORADOR", "PORTARIA", "SINDICO", "ADMIN"))
    ),
    camposLista = listOf(CampoLista("nome", "Nome"), CampoLista("email", "E-mail"), CampoLista("papeis", "Papel"), CampoLista("cpf", "CPF"))
)
