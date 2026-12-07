package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.Rol
import com.example.pockettrackkaiju_tea.model.TipoMovimiento
import com.example.pockettrackkaiju_tea.model.puedeAgregarProductos
import com.example.pockettrackkaiju_tea.model.puedeGestionarProductos
import com.example.pockettrackkaiju_tea.model.puedeGestionarUsuarios
import com.example.pockettrackkaiju_tea.model.puedeVerAlertas
import com.example.pockettrackkaiju_tea.model.puedeVerVentas
import com.example.pockettrackkaiju_tea.model.tiposDeMovimientoPermitidos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisosTest {

    @Test
    fun soloElAdministradorPuedeAgregarYGestionarProductos() {
        assertTrue(Rol.ADMINISTRADOR.puedeAgregarProductos())
        assertTrue(Rol.ADMINISTRADOR.puedeGestionarProductos())

        listOf(Rol.ENCARGADO_INVENTARIO, Rol.VENDEDOR).forEach { rol ->
            assertFalse(rol.puedeAgregarProductos())
            assertFalse(rol.puedeGestionarProductos())
        }
    }

    @Test
    fun soloElAdministradorPuedeVerVentasYGestionarUsuarios() {
        assertTrue(Rol.ADMINISTRADOR.puedeVerVentas())
        assertTrue(Rol.ADMINISTRADOR.puedeGestionarUsuarios())

        listOf(Rol.ENCARGADO_INVENTARIO, Rol.VENDEDOR).forEach { rol ->
            assertFalse(rol.puedeVerVentas())
            assertFalse(rol.puedeGestionarUsuarios())
        }
    }

    @Test
    fun elVendedorNoVeLasAlertasPeroLosDemasSi() {
        assertFalse(Rol.VENDEDOR.puedeVerAlertas())
        assertTrue(Rol.ADMINISTRADOR.puedeVerAlertas())
        assertTrue(Rol.ENCARGADO_INVENTARIO.puedeVerAlertas())
    }

    @Test
    fun elAdministradorPuedeRegistrarTodosLosTiposDeMovimiento() {
        assertEquals(
            TipoMovimiento.entries.toList(),
            Rol.ADMINISTRADOR.tiposDeMovimientoPermitidos()
        )
    }

    @Test
    fun elVendedorSoloPuedeRegistrarSalidasPorVenta() {
        assertEquals(
            listOf(TipoMovimiento.SALIDA_VENTA),
            Rol.VENDEDOR.tiposDeMovimientoPermitidos()
        )
    }

    @Test
    fun elEncargadoRegistraEntradasConsumosYAjustesPeroNoVentas() {
        val permitidos = Rol.ENCARGADO_INVENTARIO.tiposDeMovimientoPermitidos()

        assertEquals(
            listOf(TipoMovimiento.ENTRADA, TipoMovimiento.SALIDA_CONSUMO, TipoMovimiento.AJUSTE),
            permitidos
        )
        assertFalse(permitidos.contains(TipoMovimiento.SALIDA_VENTA))
    }
}