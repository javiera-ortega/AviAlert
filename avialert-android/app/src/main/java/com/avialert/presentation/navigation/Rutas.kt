package com.avialert.presentation.navigation

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val GALPONES = "galpones"
    const val ALERTAS = "alertas"
    const val MAS = "mas"
    const val REPORTE = "reporte"
    const val NOTIFICACIONES = "notificaciones"

    const val ARG_GALPON_ID = "galponId"
    const val DETALLE = "galpon/{galponId}"
    const val FORMULARIO = "galpon_form/{galponId}"

    fun detalle(id: Long) = "galpon/$id"

    /** id = -1 significa "crear galpón nuevo". */
    fun formulario(id: Long = -1L) = "galpon_form/$id"
}
