package com.avialert.util

import com.avialert.domain.model.Alerta
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Rol
import com.avialert.domain.model.Usuario

/** Datos de prueba reutilizables. */
object Datos {
    val supervisor = Usuario(1, "Ana Pérez", "ana@avialert.cl", Rol.SUPERVISOR)
    val operario = Usuario(2, "Luis Soto", "luis@avialert.cl", Rol.OPERARIO)
    val jefatura = Usuario(3, "Javiera Ortega", "jefa@avialert.cl", Rol.JEFATURA)
    val admin = Usuario(4, "Admin AviAlert", "admin@avialert.cl", Rol.ADMINISTRADOR, telefono = "+56912345678")

    fun galpon(id: Long = 1, temp: Double = 25.0, lat: Double? = -33.6, lon: Double? = -71.2) = Galpon(
        id = id, nombre = "Galpón $id", granja = "Granja Test", temperatura = temp, humedad = 60.0,
        estado = EstadoGalpon.desdeTemperatura(temp), latitud = lat, longitud = lon, ultimaActualizacion = 1000
    )

    fun alerta(id: Long = 1) = Alerta(
        id = id, galponId = 1, galponNombre = "Galpón 1", severidad = EstadoGalpon.CRITICO,
        mensaje = "Temperatura crítica", fechaHora = 1000, atendida = false, observacion = null
    )
}
