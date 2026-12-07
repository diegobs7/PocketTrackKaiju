package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.CategoriaProducto
import com.example.pockettrackkaiju_tea.model.TipoMovimiento
import com.example.pockettrackkaiju_tea.util.CalculadoraVentas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraVentasTest {

    private val poleraAsian = productoDePrueba(codigo = "A-1")
    private val comicAnime = productoDePrueba(codigo = "B-1")
        .copy(categoria = CategoriaProducto.ANIME)
    private val mangaAnime = productoDePrueba(codigo = "C-1")
        .copy(categoria = CategoriaProducto.ANIME)

    private fun venta(codigo: String, cantidad: Int) =
        movimientoDePrueba(codigo, TipoMovimiento.SALIDA_VENTA, cantidad)

    // ---- Ventas por producto ----

    @Test
    fun soloLasSalidasPorVentaCuentanComoVentas() {
        val movimientos = listOf(
            venta("A-1", 3),
            movimientoDePrueba("A-1", TipoMovimiento.ENTRADA, 10),
            movimientoDePrueba("A-1", TipoMovimiento.SALIDA_CONSUMO, 2),
            movimientoDePrueba("A-1", TipoMovimiento.AJUSTE, 4)
        )

        val ventas = CalculadoraVentas.ventasPorProducto(listOf(poleraAsian), movimientos)

        assertEquals(3, ventas[0].unidades)
    }

    @Test
    fun sumaVariasVentasDelMismoProducto() {
        val movimientos = listOf(venta("A-1", 2), venta("A-1", 5))

        val ventas = CalculadoraVentas.ventasPorProducto(listOf(poleraAsian), movimientos)

        assertEquals(7, ventas[0].unidades)
    }

    @Test
    fun unProductoSinVentasApareceConCeroUnidades() {
        val ventas = CalculadoraVentas.ventasPorProducto(
            listOf(poleraAsian, comicAnime),
            listOf(venta("A-1", 4))
        )

        val sinVentas = ventas.first { it.producto.codigo == "B-1" }
        assertEquals(0, sinVentas.unidades)
        assertEquals(2, ventas.size)
    }

    @Test
    fun ordenaLosProductosDeMasAMenosVendido() {
        val movimientos = listOf(venta("A-1", 1), venta("B-1", 5), venta("C-1", 3))

        val ventas = CalculadoraVentas.ventasPorProducto(
            listOf(poleraAsian, comicAnime, mangaAnime),
            movimientos
        )

        assertEquals(listOf("B-1", "C-1", "A-1"), ventas.map { it.producto.codigo })
    }

    @Test
    fun ignoraLasVentasDeProductosQueNoEstanEnLaLista() {
        val ventas = CalculadoraVentas.ventasPorProducto(
            listOf(poleraAsian),
            listOf(venta("NO-EXISTE", 9))
        )

        assertEquals(1, ventas.size)
        assertEquals(0, ventas[0].unidades)
    }

    @Test
    fun sinProductosNoHayVentas() {
        val ventas = CalculadoraVentas.ventasPorProducto(emptyList(), listOf(venta("A-1", 2)))

        assertTrue(ventas.isEmpty())
    }

    // ---- Ventas por categoría ----

    @Test
    fun sumaLasUnidadesDeCadaCategoriaYLasOrdenaDeMayorAMenor() {
        val movimientos = listOf(venta("A-1", 2), venta("B-1", 4), venta("C-1", 3))
        val porProducto = CalculadoraVentas.ventasPorProducto(
            listOf(poleraAsian, comicAnime, mangaAnime),
            movimientos
        )

        val porCategoria = CalculadoraVentas.ventasPorCategoria(porProducto)

        assertEquals(2, porCategoria.size)
        assertEquals(CategoriaProducto.ANIME, porCategoria[0].categoria)
        assertEquals(7, porCategoria[0].unidades)
        assertEquals(CategoriaProducto.ASIAN_KAIJU, porCategoria[1].categoria)
        assertEquals(2, porCategoria[1].unidades)
    }

    @Test
    fun unaCategoriaSinVentasApareceConCeroUnidades() {
        val porProducto = CalculadoraVentas.ventasPorProducto(listOf(poleraAsian), emptyList())

        val porCategoria = CalculadoraVentas.ventasPorCategoria(porProducto)

        assertEquals(1, porCategoria.size)
        assertEquals(0, porCategoria[0].unidades)
    }

    @Test
    fun sinVentasPorProductoNoHayCategorias() {
        val porCategoria = CalculadoraVentas.ventasPorCategoria(emptyList())

        assertTrue(porCategoria.isEmpty())
    }
}