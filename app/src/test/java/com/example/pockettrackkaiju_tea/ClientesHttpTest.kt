package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.remote.DolarApiClient
import com.example.pockettrackkaiju_tea.remote.PokeApiClient
import org.junit.Assert.assertNotNull
import org.junit.Test

class ClientesHttpTest {

    @Test
    fun elClienteDelDolarSeConstruyeConSuApi() {
        assertNotNull(DolarApiClient.api)
    }

    @Test
    fun elClienteDePokeApiSeConstruyeConSuApi() {
        assertNotNull(PokeApiClient.api)
    }
}