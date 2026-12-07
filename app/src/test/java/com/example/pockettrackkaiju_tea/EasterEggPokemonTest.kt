package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.model.PokemonDto
import com.example.pockettrackkaiju_tea.model.PokemonTypeDto
import com.example.pockettrackkaiju_tea.model.SpritesDto
import com.example.pockettrackkaiju_tea.model.TypeDto
import com.example.pockettrackkaiju_tea.remote.PokeApi
import com.example.pockettrackkaiju_tea.repository.PokemonRepository
import com.example.pockettrackkaiju_tea.viewmodel.EasterEggUiState
import com.example.pockettrackkaiju_tea.viewmodel.EasterEggViewModel
import com.google.gson.JsonParseException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/** PokeAPI falsa: responde lo que se configure y recuerda qué se consultó. */
class PokeApiFalsa : PokeApi {
    var respuesta: suspend (String) -> PokemonDto = { pokemonDePrueba() }
    val consultas = mutableListOf<String>()

    override suspend fun obtenerPokemon(nombre: String): PokemonDto {
        consultas.add(nombre)
        return respuesta(nombre)
    }
}

fun pokemonDePrueba(id: Int = 25, nombre: String = "pikachu") = PokemonDto(
    id = id,
    name = nombre,
    height = 4,
    weight = 60,
    sprites = SpritesDto(frontDefault = "https://imagen.test/$nombre.png"),
    types = listOf(PokemonTypeDto(slot = 1, type = TypeDto(name = "electric")))
)

private fun errorHttpDePokeApi(codigo: Int) = HttpException(
    Response.error<Any>(codigo, "".toResponseBody("application/json".toMediaType()))
)

class EasterEggViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val api = PokeApiFalsa()
    private var ahora = 0L
    private val vm = EasterEggViewModel(PokemonRepository(api)) { ahora }

    private fun tocarTresVeces() {
        repeat(3) {
            vm.registrarToque()
            ahora += 500
        }
    }

    // ---- Toques en el logo ----

    @Test
    fun tresToquesSeguidosAbrenElDialogoYConsultanUnPokemon() {
        tocarTresVeces()

        val estado = vm.uiState.value
        assertTrue(estado.visible)
        assertFalse(estado.cargando)
        assertNotNull(estado.pokemon)
        assertEquals(1, api.consultas.size)
        assertTrue(api.consultas[0].toInt() in 1..151)
    }

    @Test
    fun dosToquesNoAbrenElDialogo() {
        vm.registrarToque()
        ahora += 500
        vm.registrarToque()

        assertFalse(vm.uiState.value.visible)
        assertTrue(api.consultas.isEmpty())
    }

    @Test
    fun toquesLentosNoSeAcumulan() {
        repeat(3) {
            vm.registrarToque()
            ahora += 2000
        }

        assertFalse(vm.uiState.value.visible)
    }

    @Test
    fun tocarConElDialogoAbiertoNoHaceNada() {
        tocarTresVeces()

        tocarTresVeces()

        assertEquals(1, api.consultas.size)
    }

    // ---- Búsqueda ----

    @Test
    fun buscarPorNombreMuestraElPokemon() {
        vm.actualizarConsulta("Pikachu")

        vm.buscar()

        assertEquals("pikachu", vm.uiState.value.pokemon?.name)
        assertEquals(listOf("pikachu"), api.consultas)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun buscarConLaConsultaVaciaMuestraUnErrorYNoLlamaALaApi() {
        vm.actualizarConsulta("   ")

        vm.buscar()

        assertEquals("Escribe un nombre o número.", vm.uiState.value.error)
        assertTrue(api.consultas.isEmpty())
    }

    @Test
    fun actualizarLaConsultaLimpiaElErrorYElPokemon() {
        vm.actualizarConsulta("")
        vm.buscar()

        vm.actualizarConsulta("pikachu")

        assertNull(vm.uiState.value.error)
        assertNull(vm.uiState.value.pokemon)
        assertEquals("pikachu", vm.uiState.value.consulta)
    }

    @Test
    fun noSeLanzanDosBusquedasAlMismoTiempo() {
        val espera = CompletableDeferred<PokemonDto>()
        api.respuesta = { espera.await() }
        vm.actualizarConsulta("pikachu")

        vm.buscar()
        assertTrue(vm.uiState.value.cargando)
        vm.buscar()

        assertEquals(1, api.consultas.size)
        espera.complete(pokemonDePrueba())
        assertFalse(vm.uiState.value.cargando)
        assertNotNull(vm.uiState.value.pokemon)
    }

    @Test
    fun otroAleatorioPideUnPokemonNuevo() {
        tocarTresVeces()

        vm.otroAleatorio()

        assertEquals(2, api.consultas.size)
    }

    @Test
    fun cerrarRestableceElEstado() {
        tocarTresVeces()

        vm.cerrar()

        assertEquals(EasterEggUiState(), vm.uiState.value)
    }

    // ---- Errores ----

    @Test
    fun unPokemonQueNoExisteMuestraElMensajeDeNoEncontrado() {
        api.respuesta = { throw errorHttpDePokeApi(404) }
        vm.actualizarConsulta("noexiste")

        vm.buscar()

        assertEquals(
            "No encontré ese Pokémon. Revisa el nombre o número.",
            vm.uiState.value.error
        )
        assertNull(vm.uiState.value.pokemon)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test
    fun otroErrorHttpMuestraElCodigoDelServidor() {
        api.respuesta = { throw errorHttpDePokeApi(500) }
        vm.actualizarConsulta("pikachu")

        vm.buscar()

        assertEquals(
            "El servidor respondió con error 500. Intenta nuevamente.",
            vm.uiState.value.error
        )
    }

    @Test
    fun sinConexionMuestraUnMensajeDeRed() {
        api.respuesta = { throw IOException("sin red") }
        vm.actualizarConsulta("pikachu")

        vm.buscar()

        assertEquals(
            "No pude conectar. Revisa internet e intenta nuevamente.",
            vm.uiState.value.error
        )
    }

    @Test
    fun unaRespuestaInvalidaMuestraUnMensajeDeFormato() {
        api.respuesta = { throw JsonParseException("json roto") }
        vm.actualizarConsulta("pikachu")

        vm.buscar()

        assertEquals("La respuesta no tiene el formato esperado.", vm.uiState.value.error)
    }
}

class PokemonRepositoryTest {

    private val api = PokeApiFalsa()
    private val repository = PokemonRepository(api)

    @Test
    fun buscarNormalizaLaEntrada() = runTest {
        repository.buscar("  PIKACHU ")

        assertEquals(listOf("pikachu"), api.consultas)
    }

    @Test
    fun laSegundaBusquedaIgualUsaLaCache() = runTest {
        repository.buscar("pikachu")
        repository.buscar("pikachu")

        assertEquals(1, api.consultas.size)
    }

    @Test
    fun elPokemonTambienSeGuardaPorNombreYPorNumero() = runTest {
        repository.buscar("25")

        val porNombre = repository.buscar("pikachu")
        val porNumero = repository.buscar("25")

        assertEquals(1, api.consultas.size)
        assertEquals("pikachu", porNombre.name)
        assertEquals(25, porNumero.id)
    }

    @Test
    fun unErrorNoSeGuardaEnLaCache() = runTest {
        var falla = true
        api.respuesta = { if (falla) throw IOException("sin red") else pokemonDePrueba() }

        try {
            repository.buscar("pikachu")
        } catch (e: IOException) {
            // esperado
        }
        falla = false
        repository.buscar("pikachu")

        assertEquals(2, api.consultas.size)
    }
}