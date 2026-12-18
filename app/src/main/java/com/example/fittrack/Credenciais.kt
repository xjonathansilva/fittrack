package com.example.fittrack

/**
 * Credenciais de TESTE definidas pela dupla (dados fictícios, só para a demonstração).
 * Map<String, String>: usuário -> senha.
 */
object Credenciais {
    private val usuariosTeste: Map<String, String> = mapOf(
        "jonathan" to "1234",
        "visitante" to "1234"
    )

    /** Confere usuário (sem diferenciar maiúsculas) e senha. */
    fun valida(usuario: String, senha: String): Boolean =
        usuariosTeste[usuario.trim().lowercase()] == senha

    /** "jonathan" -> "Jonathan", para a saudação do menu. */
    fun nomeParaExibir(usuario: String): String =
        usuario.trim().lowercase().replaceFirstChar { it.uppercase() }
}
