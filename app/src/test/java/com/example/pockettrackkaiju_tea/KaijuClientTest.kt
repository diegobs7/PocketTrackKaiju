package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.remote.kaiju.KaijuClient
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class `KaijuClientTest.kt` {

    private val servidorWeb = MockWebServer()
    private val otroServidorWeb = MockWebServer()

    @Before
    fun iniciar() {
        servidorWeb.start()
        otroServidorWeb.start()
    }

    @After
    fun cerrar() {
        servidorWeb.shutdown()
        otroServidorWeb.shutdown()
    }

    private fun direccionDe(servidor: MockWebServer) =
        FakeDireccionServidor(porDefecto = servidor.url("/").toString())

    private fun respuestaVacia() = MockResponse().setResponseCode(200)

    @Test
    fun laPeticionVaAlServidorGuardadoEnLaConfiguracion() = runBlocking {
        servidorWeb.enqueue(respuestaVacia())
        val cliente = KaijuClient(direccionDe(servidorWeb)) { null }

        cliente.api.desactivar(5)

        val peticion = servidorWeb.takeRequest(5, TimeUnit.SECONDS)
        assertNotNull(peticion)
        assertEquals("DELETE", peticion!!.method)
        assertEquals("/api/v1/usuarios/5", peticion.path)
    }

    @Test
    fun conSesionAgregaElTokenEnLaCabeceraAuthorization() = runBlocking {
        servidorWeb.enqueue(respuestaVacia())
        val cliente = KaijuClient(direccionDe(servidorWeb)) { "abc123" }

        cliente.api.desactivar(5)

        val peticion = servidorWeb.takeRequest(5, TimeUnit.SECONDS)
        assertEquals("Bearer abc123", peticion!!.getHeader("Authorization"))
    }

    @Test
    fun sinSesionNoAgregaCabeceraAuthorization() = runBlocking {
        servidorWeb.enqueue(respuestaVacia())
        val cliente = KaijuClient(direccionDe(servidorWeb)) { null }

        cliente.api.desactivar(5)

        val peticion = servidorWeb.takeRequest(5, TimeUnit.SECONDS)
        assertNull(peticion!!.getHeader("Authorization"))
    }

    @Test
    fun cambiarLaDireccionTieneEfectoSinCrearOtroCliente() = runBlocking {
        servidorWeb.enqueue(respuestaVacia())
        otroServidorWeb.enqueue(respuestaVacia())
        val direccion = direccionDe(servidorWeb)
        val cliente = KaijuClient(direccion) { null }

        cliente.api.desactivar(1)
        direccion.guardar(otroServidorWeb.url("/").toString())
        cliente.api.desactivar(2)

        assertEquals("/api/v1/usuarios/1", servidorWeb.takeRequest(5, TimeUnit.SECONDS)!!.path)
        assertEquals("/api/v1/usuarios/2", otroServidorWeb.takeRequest(5, TimeUnit.SECONDS)!!.path)
    }
}