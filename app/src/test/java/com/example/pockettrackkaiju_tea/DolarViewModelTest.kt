package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.DolarDto
import com.example.pockettrackkaiju_tea.model.ValorDolarDto
import com.example.pockettrackkaiju_tea.remote.DolarApi
import com.example.pockettrackkaiju_tea.repository.DolarRepository
import com.example.pockettrackkaiju_tea.viewmodel.DolarViewModel
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class DolarApiFalsa(var respuesta: () -> DolarDto) : DolarApi {
    var llamadas = 0
    override suspend fun obtenerDolar(): DolarDto {
        llamadas++
        return respuesta()
    }
}

private fun dolarDto(vararg valores: Double) = DolarDto(
    codigo = "dolar",
    nombre = "Dólar observado",
    serie = valores.mapIndexed { i, v -> ValorDolarDto("2026-11-2${7 - i}T03:00:00.000Z", v) }
)

class DolarViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    @Test
    fun alCrearseCargaElDolarMasReciente() {
        val api = DolarApiFalsa { dolarDto(935.5, 930.0) }
        val vm = DolarViewModel(DolarRepository(api))

        val estado = vm.uiState.value
        assertFalse(estado.cargando)
        assertNull(estado.error)
        assertEquals(935.5, estado.dolar!!.pesos, 0.001)
        assertEquals("2026-11-27", estado.dolar.fecha)
    }

    @Test
    fun sinConexionMuestraErrorYNoHayDolar() {
        val api = DolarApiFalsa { throw IOException("sin red") }
        val vm = DolarViewModel(DolarRepository(api))

        val estado = vm.uiState.value
        assertNull(estado.dolar)
        assertNotNull(estado.error)
        assertFalse(estado.cargando)
    }

    @Test
    fun serieVaciaMuestraError() {
        val api = DolarApiFalsa { dolarDto() }
        val vm = DolarViewModel(DolarRepository(api))

        assertNull(vm.uiState.value.dolar)
        assertNotNull(vm.uiState.value.error)
    }

    @Test
    fun reintentarDespuesDeUnErrorRecuperaElValor() {
        var falla = true
        val api = DolarApiFalsa { if (falla) throw IOException("sin red") else dolarDto(940.0) }
        val vm = DolarViewModel(DolarRepository(api))
        assertNotNull(vm.uiState.value.error)

        falla = false
        vm.cargar(forzar = true)

        assertNull(vm.uiState.value.error)
        assertEquals(940.0, vm.uiState.value.dolar!!.pesos, 0.001)
    }

    @Test
    fun elRepositorioReutilizaElValorSiNoSeFuerza() {
        val api = DolarApiFalsa { dolarDto(930.0) }
        val vm = DolarViewModel(DolarRepository(api))

        vm.cargar()
        vm.cargar()
        assertEquals(1, api.llamadas)

        vm.cargar(forzar = true)
        assertEquals(2, api.llamadas)
        assertTrue(vm.uiState.value.dolar != null)
    }
}
