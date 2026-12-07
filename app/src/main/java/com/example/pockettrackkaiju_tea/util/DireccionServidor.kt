package com.example.pockettrackkaiju_tea.util

/**
 * Dirección del backend de Kaiju. Es una interfaz para poder cambiarla por un doble
 * en las pruebas, sin necesitar el Context de Android.
 */
interface DireccionServidor {

    /** URL base vigente, siempre con "http://" o "https://" y barra final. */
    fun urlBase(): String

    /** Guarda la URL si es válida y devuelve true; si no lo es, no cambia nada. */
    fun guardar(texto: String): Boolean

    /** Vuelve a la dirección por defecto. */
    fun restablecer()
}