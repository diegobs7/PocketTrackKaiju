package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.repository.UsuarioRepositoryRemoto
import com.example.pockettrackkaiju_tea.viewmodel.SesionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class SesionViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val api = FakeKaijuApi()
    private val almacen = FakeAlmacenSesion()
    private val repository = UsuarioRepositoryRemoto(api, almacen)

    private fun crearViewModel() = SesionViewModel(repository, almacen)

    // ---- Al abrir la app ----

    @Test
    fun sinSesionGuardadaTerminaDeCargarYNoHayUsuario() {
        val vm = crearViewModel()

        assertFalse(vm.cargando.value)
        assertNull(vm.usuarioActual.value)
    }

    @Test
    fun conSesionGuardadaRestauraElUsuarioDesdeElBackend() {
        almacen.guardar(1)
        api.usuarioPerfil = usuarioResponseDePrueba(nombre = "Andrés Marín")

        val vm = crearViewModel()

        assertFalse(vm.cargando.value)
        assertEquals("Andrés Marín", vm.usuarioActual.value?.nombre)
    }

    @Test
    fun siElPerfilFallaSeBorraLaSesionGuardada() {
        almacen.guardar(1)
        api.falloPerfil = IOException("sin red")

        val vm = crearViewModel()

        assertFalse(vm.cargando.value)
        assertNull(vm.usuarioActual.value)
        assertNull(almacen.usuarioId)
    }

    // ---- Iniciar y cerrar sesión ----

    @Test
    fun iniciarSesionRecordandoGuardaElIdDelUsuario() {
        val vm = crearViewModel()

        vm.iniciarSesion(usuarioDePrueba(id = 5), recordar = true)

        assertEquals(5, vm.usuarioActual.value?.id)
        assertEquals(5, almacen.usuarioId)
    }

    @Test
    fun iniciarSesionSinRecordarBorraLaSesionGuardada() {
        val vm = crearViewModel()
        almacen.guardar(9)

        vm.iniciarSesion(usuarioDePrueba(id = 5), recordar = false)

        assertEquals(5, vm.usuarioActual.value?.id)
        assertNull(almacen.usuarioId)
    }

    @Test
    fun cerrarSesionLimpiaElUsuarioYLaSesionGuardada() {
        val vm = crearViewModel()
        vm.iniciarSesion(usuarioDePrueba(id = 5), recordar = true)
        almacen.guardarToken("token-abc")

        vm.cerrarSesion()

        assertNull(vm.usuarioActual.value)
        assertNull(almacen.usuarioId)
        assertNull(almacen.token)
        assertTrue(almacen.vecesBorrada >= 1)
    }
}