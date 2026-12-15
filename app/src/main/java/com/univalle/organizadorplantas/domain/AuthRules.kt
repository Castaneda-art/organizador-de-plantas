package com.univalle.organizadorplantas.domain

import java.security.MessageDigest

/**
 * Reglas de validación y hash local para el inicio de sesión y registro.
 */
object AuthRules {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validarNombre(nombre: String): String? =
        if (nombre.trim().length < 2) "Escribe tu nombre (mínimo 2 caracteres)" else null

    fun validarCorreo(correo: String): String? {
        val limpio = correo.trim()
        return when {
            limpio.isEmpty() -> "Escribe tu correo electrónico"
            !EMAIL_REGEX.matches(limpio) -> "Introduce un correo electrónico válido"
            else -> null
        }
    }

    fun validarContrasena(contrasena: String): String? =
        if (contrasena.length < 6) "La contraseña debe tener al menos 6 caracteres" else null

    /** Genera un hash SHA-256 en hexadecimal para evitar almacenar contraseñas en texto plano. */
    fun hashContrasena(contrasena: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(contrasena.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
