package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.util.ConfigServidor
import com.example.pockettrackkaiju_tea.util.DireccionServidor

/** Dirección de servidor en memoria: guarda con la misma regla que la real, sin Context. */
class FakeDireccionServidor(
    private val porDefecto: String = "http://10.0.2.2:8080/"
) : DireccionServidor {

    var url: String = porDefecto
    var vecesRestablecida = 0

    override fun urlBase(): String = url

    override fun guardar(texto: String): Boolean {
        val normalizada = ConfigServidor.normalizar(texto) ?: return false
        url = normalizada
        return true
    }

    override fun restablecer() {
        vecesRestablecida++
        url = porDefecto
    }
}