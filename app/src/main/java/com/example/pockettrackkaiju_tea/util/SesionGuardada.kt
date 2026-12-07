package com.example.pockettrackkaiju_tea.util

import android.content.Context
import androidx.core.content.edit

class SesionGuardada(contexto: Context) : AlmacenSesion {

    private val preferencias =
        contexto.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    override fun guardar(usuarioId: Int) {
        preferencias.edit { putInt(CLAVE_USUARIO_ID, usuarioId) }
    }

    override fun obtenerUsuarioId(): Int? =
        if (preferencias.contains(CLAVE_USUARIO_ID)) {
            preferencias.getInt(CLAVE_USUARIO_ID, 0)
        } else null

    /** Token JWT del backend. Se guarda al iniciar sesión y se borra junto con la sesión. */
    override fun guardarToken(token: String) {
        preferencias.edit { putString(CLAVE_TOKEN, token) }
    }

    override fun obtenerToken(): String? = preferencias.getString(CLAVE_TOKEN, null)

    override fun borrar() {
        preferencias.edit {
            remove(CLAVE_USUARIO_ID)
            remove(CLAVE_TOKEN)
        }
    }

    private companion object {
        const val CLAVE_USUARIO_ID = "usuario_id"
        const val CLAVE_TOKEN = "token"
    }
}