package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.repository.UsuarioRepositoryRemoto
import com.example.pockettrackkaiju_tea.viewmodel.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelServidorTest {

    @get:Rule
    val reglaMain = ReglaDispatcherPrincipal()

    private val repositorio = UsuarioRepositoryRemoto(FakeKaijuApi(), FakeAlmacenSesion())
    private val servidor = FakeDireccionServidor()
    private val viewModel = LoginViewModel(repositorio, servidor)

    private val estado get() = viewModel.estadoFormulario.value

    @Test
    fun alAbrirMuestraLaDireccionVigente() {
        assertEquals("http://10.0.2.2:8080/", estado.urlServidor)
    }

    @Test
    fun guardarUnaDireccionValidaLaGuardaYLaMuestraNormalizada() {
        viewModel.actualizarUrlServidor("54.12.34.56:8080")

        assertTrue(viewModel.guardarServidor())

        assertEquals("http://54.12.34.56:8080/", servidor.url)
        assertEquals("http://54.12.34.56:8080/", estado.urlServidor)
        assertNull(estado.errores.errorServidor)
    }

    @Test
    fun guardarUnaDireccionInvalidaMuestraErrorYNoCambiaNada() {
        viewModel.actualizarUrlServidor("54.12 .34")

        assertFalse(viewModel.guardarServidor())

        assertEquals("http://10.0.2.2:8080/", servidor.url)
        assertNotNull(estado.errores.errorServidor)
    }

    @Test
    fun escribirEnElCampoLimpiaElErrorDelServidor() {
        viewModel.actualizarUrlServidor("54.12 .34")
        viewModel.guardarServidor()

        viewModel.actualizarUrlServidor("54.12.34.56")

        assertNull(estado.errores.errorServidor)
    }

    @Test
    fun restablecerVuelveALaDireccionPorDefecto() {
        viewModel.actualizarUrlServidor("54.12.34.56:8080")
        viewModel.guardarServidor()

        viewModel.restablecerServidor()

        assertEquals(1, servidor.vecesRestablecida)
        assertEquals("http://10.0.2.2:8080/", servidor.url)
        assertEquals("http://10.0.2.2:8080/", estado.urlServidor)
    }

    @Test
    fun cancelarDescartaLoEscritoSinGuardar() {
        viewModel.actualizarUrlServidor("otro.servidor:9000")

        viewModel.cancelarEdicionServidor()

        assertEquals("http://10.0.2.2:8080/", estado.urlServidor)
        assertEquals("http://10.0.2.2:8080/", servidor.url)
    }

    @Test
    fun sinServidorElEngranajeNoHaceNada() {
        val sinServidor = LoginViewModel(repositorio)
        sinServidor.actualizarUrlServidor("54.12.34.56:8080")

        assertFalse(sinServidor.guardarServidor())
        sinServidor.restablecerServidor()
        sinServidor.cancelarEdicionServidor()

        assertEquals("54.12.34.56:8080", sinServidor.estadoFormulario.value.urlServidor)
    }
}