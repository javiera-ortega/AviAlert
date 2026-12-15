package com.avialert.presentation.navigation

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val GALPONES = "galpones"
    const val ALERTAS = "alertas"
    const val MAS = "mas"
    const val REPORTE = "reporte"
    const val NOTIFICACIONES = "notificaciones"
    const val PERFIL = "perfil"
    const val ADMIN = "admin"

    const val ARG_GALPON_ID = "galponId"
    const val DETALLE = "galpon/{galponId}"
    const val FORMULARIO = "galpon_form/{galponId}"

    const val ARG_USUARIO_ID = "usuarioId"
    const val USUARIO_FORM = "usuario_form/{usuarioId}"

    const val ARG_ROL_ID = "rolId"
    const val ROL_FORM = "rol_form/{rolId}"

    fun detalle(id: Long) = "galpon/$id"

    /** id = -1 significa "crear galpón nuevo". */
    fun formulario(id: Long = -1L) = "galpon_form/$id"

    /** id = -1 significa "crear usuario nuevo". */
    fun usuarioForm(id: Long = -1L) = "usuario_form/$id"

    /** id = -1 significa "crear rol nuevo". */
    fun rolForm(id: Long = -1L) = "rol_form/$id"
}
