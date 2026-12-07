package com.example.pockettrackkaiju_tea.util

/** Lo que el resto de la app necesita saber de la sesión guardada en el teléfono. */
interface AlmacenSesion {
    fun guardar(usuarioId: Int)
    fun obtenerUsuarioId(): Int?

    /** Token JWT del backend. Se guarda al iniciar sesión y se borra junto con la sesión. */
    fun guardarToken(token: String)
    fun obtenerToken(): String?

    fun borrar()
}