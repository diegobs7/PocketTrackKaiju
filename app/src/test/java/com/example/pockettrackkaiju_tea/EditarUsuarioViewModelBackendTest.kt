package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.remote.ErrorBackend
import com.example.pockettrackkaiju_tea.repository.UsuarioRepositoryRemoto
import com.example.pockettrackkaiju_tea.viewmodel.EditarUsuarioViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class EditarUsuarioViewModelBackendTest {

    @get:Rule
    val reglaMain = ReglaDispatcherPrincipal()

    private val api = FakeKaijuApi().apply {
        usuarios = listOf(
            usuarioResponseDePrueba(
                id = 1,
                nombre = "Thomas Araya",
                email = "thomas@kaiju.cl",
                rol = "VENDEDOR"
            )
        )
    }
    private val viewModel =
        EditarUsuarioViewModel(UsuarioRepositoryRemoto(api, FakeAlmacenSesion()))

    @Test
    fun sinConexionAlCargarMuestraUnErrorGeneral() {
        api.fallo = ErrorBackend(null, "sin red")

        viewModel.cargarUsuario(1)

        assertEquals(
            "No se pudo conectar con el servidor.",
            viewModel.estadoFormulario.value.errores.errorGeneral
        )
    }

    @Test
    fun sinPermisoAlGuardarMuestraElMensajeDePermiso() {
        viewModel.cargarUsuario(1)
        api.fallo = ErrorBackend(403, "Forbidden")

        var guardado = false
        viewModel.guardarCambios { guardado = true }

        assertFalse(guardado)
        val estado = viewModel.estadoFormulario.value
        assertEquals("No tienes permiso para editar usuarios.", estado.errores.errorGeneral)
        assertFalse(estado.cargando)
    }

    @Test
    fun otroErrorAlGuardarMuestraElMensajeDelBackend() {
        viewModel.cargarUsuario(1)
        api.fallo = ErrorBackend(500, "Servidor en mantenimiento")

        viewModel.guardarCambios { }

        assertEquals(
            "Servidor en mantenimiento",
            viewModel.estadoFormulario.value.errores.errorGeneral
        )
    }

    @Test
    fun sinConexionAlGuardarMuestraQueNoSePudoConectar() {
        viewModel.cargarUsuario(1)
        api.fallo = ErrorBackend(null, "sin red")

        viewModel.guardarCambios { }

        assertEquals(
            "No se pudo conectar con el servidor.",
            viewModel.estadoFormulario.value.errores.errorGeneral
        )
    }

    @Test
    fun limpiarElErrorGeneralLoQuita() {
        api.fallo = ErrorBackend(null, "sin red")
        viewModel.cargarUsuario(1)

        viewModel.limpiarErrorGeneral()

        assertNull(viewModel.estadoFormulario.value.errores.errorGeneral)
    }
}