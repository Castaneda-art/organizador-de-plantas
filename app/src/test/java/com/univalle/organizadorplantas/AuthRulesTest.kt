package com.univalle.organizadorplantas

import com.univalle.organizadorplantas.domain.AuthRules
import org.junit.Assert.*
import org.junit.Test

class AuthRulesTest {
    @Test
    fun nombreValidoEInvalido() {
        assertNull(AuthRules.validarNombre("Jhoan"))
        assertNotNull(AuthRules.validarNombre(""))
        assertNotNull(AuthRules.validarNombre("A"))
    }

    @Test
    fun correoValidoEInvalido() {
        assertNull(AuthRules.validarCorreo("jhoan@univalle.edu.co"))
        assertNotNull(AuthRules.validarCorreo(""))
        assertNotNull(AuthRules.validarCorreo("correo-invalido"))
    }

    @Test
    fun contrasenaMinimoSeisCaracteres() {
        assertNull(AuthRules.validarContrasena("123456"))
        assertNotNull(AuthRules.validarContrasena("12345"))
    }

    @Test
    fun hashContrasenaEsDeterministaYNoTextoPlano() {
        val hash1 = AuthRules.hashContrasena("clave123")
        val hash2 = AuthRules.hashContrasena("clave123")
        val otro = AuthRules.hashContrasena("otraClave")
        assertEquals(hash1, hash2)
        assertNotEquals("clave123", hash1)
        assertNotEquals(hash1, otro)
    }
}
