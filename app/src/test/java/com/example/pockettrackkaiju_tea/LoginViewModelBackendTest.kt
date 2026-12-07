package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.Usuario
import com.example.pockettrackkaiju_tea.repository.UsuarioRepositoryRemoto
import com.example.pockettrackkaiju_tea.viewmodel.LoginViewModel
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class LoginViewModelBackendTest {

    @get:Rule
    val reglaMain = ReglaDispatcherPrincipal()

    private val api = FakeKaijuApi()
    private val viewModel = LoginViewModel(UsuarioRepositoryRemoto(api, FakeAlmacenSesion()))

    private fun errorHttp(codigo: Int, cuerpo: String = "") = HttpException(
        Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType()))
    )

    private fun completarFormulario() {
        viewModel.actualizarEmail("andres@kaiju.cl")
        viewModel.actualizarPassword("12345678")
    }

    @Test
    fun conElBackendEntregaElUsuarioYElRecordarme() {
        var usuarioRecibido: Usuario? = null
        var recordarRecibido = false
        completarFormulario()
        viewModel.actualizarRecordarme(true)

        viewModel.iniciarSesion { usuario, recordar ->
            usuarioRecibido = usuario
            recordarRecibido = recordar
        }

        assertEquals("andres@kaiju.cl", usuarioRecibido?.correo)
        assertEquals(true, recordarRecibido)
    }

    @Test
    fun sinConexionMuestraQueNoSePudoConectar() {
        api.fallo = IOException("sin red")
        completarFormulario()

        viewModel.iniciarSesion { _, _ -> }

        val estado = viewModel.estadoFormulario.value
        assertEquals("No se pudo conectar con el servidor.", estado.errores.errorPassword)
        assertFalse(estado.cargando)
    }

    @Test
    fun credencialesInvalidasMuestranElMensajeGenerico() {
        api.fallo = errorHttp(401)
        completarFormulario()

        viewModel.iniciarSesion { _, _ -> }

        assertEquals(
            "Correo o contraseña incorrectos.",
            viewModel.estadoFormulario.value.errores.errorPassword
        )
    }

    @Test
    fun otroErrorMuestraElMensajeQueEnviaElServidor() {
        api.fallo = errorHttp(500, """{"status":500,"message":"Servidor en mantenimiento"}""")
        completarFormulario()

        viewModel.iniciarSesion { _, _ -> }

        assertEquals(
            "Servidor en mantenimiento",
            viewModel.estadoFormulario.value.errores.errorPassword
        )
    }

    @Test
    fun siFallaElFormularioConservaLoEscrito() {
        api.fallo = errorHttp(401)
        completarFormulario()

        viewModel.iniciarSesion { _, _ -> }

        assertEquals("andres@kaiju.cl", viewModel.estadoFormulario.value.email)
        assertNull(viewModel.estadoFormulario.value.errores.errorEmail)
    }
}