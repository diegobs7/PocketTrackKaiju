package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.Rol
import com.example.pockettrackkaiju_tea.remote.ErrorBackend
import com.example.pockettrackkaiju_tea.repository.UsuarioRepositoryRemoto
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryRemotoTest {

    private val api = FakeKaijuApi()
    private val almacen = FakeAlmacenSesion()
    private val repository = UsuarioRepositoryRemoto(api, almacen)

    private fun errorHttp(codigo: Int, cuerpo: String = "") = HttpException(
        Response.error<Any>(codigo, cuerpo.toResponseBody("application/json".toMediaType()))
    )

    private suspend fun capturarError(bloque: suspend () -> Unit): ErrorBackend {
        try {
            bloque()
        } catch (e: ErrorBackend) {
            return e
        }
        throw AssertionError("Se esperaba un ErrorBackend")
    }

    // ---- Sesión ----

    @Test
    fun iniciarSesionGuardaElTokenYDevuelveElUsuario() = runTest {
        val usuario = repository.iniciarSesion("andres@kaiju.cl", "1234")

        assertEquals("token-abc", almacen.token)
        assertEquals("token-abc", repository.tokenActual())
        assertEquals("andres@kaiju.cl", usuario.correo)
        assertEquals(Rol.ADMINISTRADOR, usuario.rol)
        assertEquals("2026-12-01T10:30:00", usuario.creadoEn)
    }

    @Test
    fun iniciarSesionNormalizaElCorreoYEnviaLaAplicacion() = runTest {
        repository.iniciarSesion("  ANDRES@Kaiju.CL ", "1234")

        assertEquals("andres@kaiju.cl", api.ultimoLogin?.email)
        assertEquals("KAIJU", api.ultimoLogin?.aplicacion)
    }

    @Test
    fun iniciarSesionConPerfilFallidoCierraLaSesionYPropagaElError() = runTest {
        api.falloPerfil = errorHttp(403)

        val e = capturarError { repository.iniciarSesion("andres@kaiju.cl", "1234") }

        assertEquals(403, e.codigo)
        assertNull(almacen.token)
        assertNull(repository.tokenActual())
    }

    @Test
    fun obtenerPerfilDevuelveElUsuarioDelBackend() = runTest {
        api.usuarioPerfil = usuarioResponseDePrueba(nombre = "Diego Bergeret", rol = "ENCARGADO_INVENTARIO")

        val usuario = repository.obtenerPerfil()

        assertEquals("Diego Bergeret", usuario.nombre)
        assertEquals(Rol.ENCARGADO_INVENTARIO, usuario.rol)
    }

    @Test
    fun cerrarSesionBorraElTokenYLaSesionGuardada() = runTest {
        repository.iniciarSesion("andres@kaiju.cl", "1234")

        repository.cerrarSesion()

        assertNull(repository.tokenActual())
        assertNull(almacen.token)
        assertEquals(1, almacen.vecesBorrada)
    }

    @Test
    fun tokenActualRecuperaElTokenGuardadoSiNoHayUnoEnMemoria() {
        almacen.guardarToken("token-guardado")

        assertEquals("token-guardado", repository.tokenActual())

        // Queda en memoria: aunque se borre el almacén, el repositorio lo conserva.
        almacen.borrar()
        assertEquals("token-guardado", repository.tokenActual())
    }

    @Test
    fun tokenActualEsNuloSinSesion() {
        assertNull(repository.tokenActual())
    }

    // ---- Operaciones sobre usuarios ----

    @Test
    fun registrarNormalizaNombreYCorreo() = runTest {
        repository.registrar("  Thomas Araya ", " THOMAS@Kaiju.cl ", "12345678")

        assertEquals("Thomas Araya", api.ultimoRegistro?.nombre)
        assertEquals("thomas@kaiju.cl", api.ultimoRegistro?.email)
        assertEquals("12345678", api.ultimoRegistro?.password)
        assertEquals("KAIJU", api.ultimoRegistro?.aplicacion)
    }

    @Test
    fun listarConvierteLasRespuestasEnUsuarios() = runTest {
        api.usuarios = listOf(
            usuarioResponseDePrueba(id = 1, rol = "ADMINISTRADOR"),
            usuarioResponseDePrueba(id = 2, rol = "VENDEDOR", activo = false, creadoEn = null)
        )

        val usuarios = repository.listar()

        assertEquals(2, usuarios.size)
        assertEquals(1, usuarios[0].id)
        assertEquals(Rol.VENDEDOR, usuarios[1].rol)
        assertFalse(usuarios[1].activo)
        assertNull(usuarios[1].creadoEn)
    }

    @Test
    fun crearEnviaElRolYNormalizaLosDatos() = runTest {
        val usuario = repository.crear(" Thomas ", "THOMAS@kaiju.cl", "1234", Rol.VENDEDOR)

        assertEquals("Thomas", api.ultimoCrear?.nombre)
        assertEquals("thomas@kaiju.cl", api.ultimoCrear?.email)
        assertEquals("VENDEDOR", api.ultimoCrear?.rol)
        assertEquals(Rol.VENDEDOR, usuario.rol)
    }

    @Test
    fun editarConservaLosDatosDelPerfilActual() = runTest {
        api.usuarioCompleto = usuarioResponseDePrueba().copy(
            rut = "12.345.678-9",
            apellidos = "Marín",
            telefono = "+56911112222",
            fechaNacimiento = "2000-01-01",
            region = "Metropolitana",
            direccion = "Calle 1"
        )

        val usuario = repository.editar(7, "  Nuevo Nombre ", " NUEVO@Kaiju.cl ")

        val enviado = api.ultimaActualizacion
        assertEquals(7L, api.idActualizado)
        assertEquals("Nuevo Nombre", enviado?.nombre)
        assertEquals("nuevo@kaiju.cl", enviado?.email)
        assertEquals("12.345.678-9", enviado?.rut)
        assertEquals("Marín", enviado?.apellidos)
        assertEquals("+56911112222", enviado?.telefono)
        assertEquals("2000-01-01", enviado?.fechaNacimiento)
        assertEquals("Metropolitana", enviado?.region)
        assertEquals("Calle 1", enviado?.direccion)
        assertEquals("Nuevo Nombre", usuario.nombre)
    }

    @Test
    fun cambiarRolEnviaElNombreDelRol() = runTest {
        val usuario = repository.cambiarRol(5, Rol.ENCARGADO_INVENTARIO)

        assertEquals("ENCARGADO_INVENTARIO", api.ultimoCambioDeRol?.rol)
        assertEquals(5, usuario.id)
        assertEquals(Rol.ENCARGADO_INVENTARIO, usuario.rol)
    }

    @Test
    fun desactivarLlamaALaApiConElId() = runTest {
        repository.desactivar(3)

        assertEquals(3L, api.idDesactivado)
    }

    @Test
    fun reactivarDevuelveElUsuarioActivo() = runTest {
        val usuario = repository.reactivar(4)

        assertEquals(4L, api.idReactivado)
        assertEquals(4, usuario.id)
        assertTrue(usuario.activo)
    }

    @Test
    fun eliminarLlamaALaApiConElId() = runTest {
        repository.eliminar(9)

        assertEquals(9L, api.idEliminado)
    }

    // ---- Traducción de errores ----

    @Test
    fun sinConexionSeTraduceAUnErrorSinCodigo() = runTest {
        api.fallo = IOException("sin red")

        val e = capturarError { repository.listar() }

        assertTrue(e.esSinConexion)
        assertNull(e.codigo)
        assertEquals("No se pudo conectar con el servidor.", e.message)
    }

    @Test
    fun unErrorHttpUsaElMensajeQueEnviaElServidor() = runTest {
        api.fallo = errorHttp(409, """{"status":409,"message":"El correo ya está registrado"}""")

        val e = capturarError { repository.registrar("Thomas", "thomas@kaiju.cl", "1234") }

        assertEquals(409, e.codigo)
        assertTrue(e.esCorreoRepetido)
        assertEquals("El correo ya está registrado", e.message)
    }

    @Test
    fun sinMensajeDelServidorUsaElTextoPorDefectoSegunElCodigo() = runTest {
        val esperados = mapOf(
            401 to "Correo o contraseña incorrectos.",
            403 to "No tienes permiso para hacer esto.",
            404 to "Usuario no encontrado.",
            409 to "Ya existe una cuenta con ese correo.",
            500 to "El servidor respondió con un error (500)."
        )

        esperados.forEach { (codigo, mensaje) ->
            api.fallo = errorHttp(codigo)

            val e = capturarError { repository.listar() }

            assertEquals(codigo, e.codigo)
            assertEquals(mensaje, e.message)
        }
    }

    @Test
    fun uncuerpoDeErrorQueNoEsJsonUsaElTextoPorDefecto() = runTest {
        api.fallo = errorHttp(401, "esto no es json")

        val e = capturarError { repository.iniciarSesion("andres@kaiju.cl", "mala") }

        assertTrue(e.esCredencialesInvalidas)
        assertEquals("Correo o contraseña incorrectos.", e.message)
    }
}