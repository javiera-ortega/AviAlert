package com.avialert.domain.validation

import com.avialert.domain.model.Permiso
import com.avialert.domain.model.Rol

/**
 * Reglas de validacion centralizadas. Son funciones puras (sin Compose ni Android):
 * devuelven el mensaje de error o null si el valor es valido. Las usan los ViewModels
 * y la UI solo muestra el resultado.
 */
object Validadores {

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val TELEFONO_REGEX = Regex("^(\\+?56)?9\\d{8}$")
    private val CODIGO_REGEX = Regex("^\\d{6}$")

    const val TEMP_MIN = -10.0
    const val TEMP_MAX = 60.0

    fun parsearDecimal(valor: String): Double? = valor.trim().replace(',', '.').toDoubleOrNull()

    fun nombrePersona(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 40 -> "Máximo 40 caracteres"
        valor.any { it.isDigit() } -> "No debe contener números"
        else -> null
    }

    fun email(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !EMAIL_REGEX.matches(valor.trim()) -> "Ingresa un correo válido (ej: nombre@dominio.cl)"
        else -> null
    }

    /** Contraseña al iniciar sesion: solo se exige que no este vacia. */
    fun passwordLogin(valor: String): String? =
        if (valor.isEmpty()) "La contraseña es obligatoria" else null

    /** Contraseña al registrarse: reglas de seguridad completas. */
    fun passwordRegistro(valor: String): String? = when {
        valor.isEmpty() -> "La contraseña es obligatoria"
        valor.length < 8 -> "Mínimo 8 caracteres"
        valor.none { it.isUpperCase() } -> "Debe incluir una mayúscula"
        valor.none { it.isDigit() } -> "Debe incluir un número"
        else -> null
    }

    fun confirmacionPassword(password: String, confirmacion: String): String? = when {
        confirmacion.isEmpty() -> "Confirma tu contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun rol(valor: Rol?): String? = if (valor == null) "Selecciona un rol" else null

    fun nombreGalpon(valor: String): String? = when {
        valor.isBlank() -> "El nombre del galpón es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 30 -> "Máximo 30 caracteres"
        else -> null
    }

    fun granja(valor: String): String? = when {
        valor.isBlank() -> "La granja es obligatoria"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        else -> null
    }

    fun temperatura(valor: String): String? {
        if (valor.isBlank()) return "La temperatura es obligatoria"
        val numero = parsearDecimal(valor) ?: return "Ingresa un número válido"
        return if (numero < TEMP_MIN || numero > TEMP_MAX) "Debe estar entre $TEMP_MIN y $TEMP_MAX °C" else null
    }

    fun humedad(valor: String): String? {
        if (valor.isBlank()) return "La humedad es obligatoria"
        val numero = parsearDecimal(valor) ?: return "Ingresa un número válido"
        return if (numero < 0 || numero > 100) "Debe estar entre 0 y 100 %" else null
    }

    fun observacion(valor: String): String? = when {
        valor.isBlank() -> "Describe la acción realizada"
        valor.trim().length < 10 -> "Escribe al menos 10 caracteres"
        valor.trim().length > 200 -> "Máximo 200 caracteres"
        else -> null
    }

    // ---------- Usuarios, perfil y roles ----------

    /** Telefono opcional: vacio es valido; si se escribe, debe ser un celular chileno. */
    fun telefono(valor: String): String? {
        val limpio = valor.replace(" ", "").replace("-", "")
        return when {
            limpio.isEmpty() -> null
            !TELEFONO_REGEX.matches(limpio) -> "Formato: +56 9 1234 5678"
            else -> null
        }
    }

    fun codigoRecuperacion(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el código que recibiste"
        !CODIGO_REGEX.matches(valor.trim()) -> "El código tiene 6 dígitos"
        else -> null
    }

    /** La nueva contraseña debe cumplir las reglas y ser distinta a la actual. */
    fun passwordNueva(actual: String, nueva: String): String? =
        passwordRegistro(nueva) ?: if (actual.isNotEmpty() && actual == nueva) "Debe ser distinta a la actual" else null

    /** Al editar un usuario la contraseña es opcional (vacia = no se cambia). */
    fun passwordOpcional(valor: String): String? = if (valor.isEmpty()) null else passwordRegistro(valor)

    fun nombreRol(valor: String): String? = when {
        valor.isBlank() -> "El nombre del rol es obligatorio"
        valor.trim().length < 3 -> "Debe tener al menos 3 caracteres"
        valor.trim().length > 30 -> "Máximo 30 caracteres"
        valor.none { it.isLetter() } -> "Debe contener letras"
        else -> null
    }

    fun descripcionRol(valor: String): String? =
        if (valor.trim().length > 120) "Máximo 120 caracteres" else null

    fun permisos(valor: Set<Permiso>): String? =
        if (valor.isEmpty()) "Selecciona al menos un permiso" else null
}
