package com.example.pockettrackkaiju_tea

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlujoLoginEmulacionTest {

    @get:Rule
    val regla = createAndroidComposeRule<MainActivity>()

    @Before
    fun sinSesionGuardada() {
        val contexto = ApplicationProvider.getApplicationContext<Context>()
        contexto.getSharedPreferences("sesion", Context.MODE_PRIVATE).edit().clear().commit()
        regla.activityRule.scenario.recreate()
    }

    @Test
    fun alAbrirLaAppSeVeElLoginConSusCampos() {
        regla.onNodeWithText("Iniciar sesión").assertIsDisplayed()
        regla.onNodeWithText("Correo electrónico").assertIsDisplayed()
        regla.onNodeWithText("Contraseña").assertIsDisplayed()
        regla.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun ingresarConCamposVaciosMuestraLosErroresDeValidacion() {
        regla.onNodeWithText("Ingresar").performClick()

        regla.onNodeWithText("El correo es obligatorio.").assertIsDisplayed()
        regla.onNodeWithText("La contraseña es obligatoria.").assertIsDisplayed()
    }

    @Test
    fun conCorreoInvalidoYClaveCortaMuestraMensajesDeFormato() {
        regla.onNodeWithText("Correo electrónico").performTextInput("esto-no-es-un-correo")
        regla.onNodeWithText("Contraseña").performTextInput("123")
        regla.onNodeWithText("Ingresar").performClick()

        regla.onNodeWithText("Ingresa un correo valido.").assertIsDisplayed()
        regla.onNodeWithText("La contraseña debe tener minimo 8 caracteres").assertIsDisplayed()
    }
}