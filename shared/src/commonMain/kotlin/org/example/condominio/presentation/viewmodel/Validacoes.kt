package org.example.condominio.presentation.viewmodel

private val EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

internal fun emailValido(email: String) = EMAIL.matches(email)
