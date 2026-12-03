package org.example.condominio.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val senha: String
)

@Serializable
data class RegistroRequest(
    val nome: String,
    val cpf: String,
    val email: String,
    val senha: String,
    val telefone: String? = null
)
