package com.example.pockettrackkaiju_tea

import com.example.pockettrackkaiju_tea.remote.kaiju.ActualizarUsuarioRequest
import com.example.pockettrackkaiju_tea.remote.kaiju.CambiarRolRequest
import com.example.pockettrackkaiju_tea.remote.kaiju.CrearUsuarioRequest
import com.example.pockettrackkaiju_tea.remote.kaiju.KaijuApi
import com.example.pockettrackkaiju_tea.remote.kaiju.LoginRequest
import com.example.pockettrackkaiju_tea.remote.kaiju.RegistroRequest
import com.example.pockettrackkaiju_tea.remote.kaiju.TokenResponse
import com.example.pockettrackkaiju_tea.remote.kaiju.UsuarioResponse
import com.example.pockettrackkaiju_tea.util.AlmacenSesion

/** Sesión guardada en memoria, para probar sin SharedPreferences. */
class FakeAlmacenSesion : AlmacenSesion {
    var usuarioId: Int? = null
    var token: String? = null
    var vecesBorrada = 0

    override fun guardar(usuarioId: Int) {
        this.usuarioId = usuarioId
    }

    override fun obtenerUsuarioId(): Int? = usuarioId

    override fun guardarToken(token: String) {
        this.token = token
    }

    override fun obtenerToken(): String? = token

    override fun borrar() {
        usuarioId = null
        token = null
        vecesBorrada++
    }
}

fun usuarioResponseDePrueba(
    id: Long = 1,
    nombre: String = "Andrés Marín",
    email: String = "andres@kaiju.cl",
    rol: String = "ADMINISTRADOR",
    activo: Boolean = true,
    creadoEn: String? = "2026-12-01T10:30:00"
) = UsuarioResponse(
    id = id,
    nombre = nombre,
    email = email,
    rol = rol,
    activo = activo,
    creadoEn = creadoEn
)

/**
 * API del backend falsa: devuelve lo que se configure y recuerda lo último que recibió.
 * [fallo] hace que cualquier llamada lance esa excepción; [falloPerfil] solo la de perfil.
 */
class FakeKaijuApi : KaijuApi {
    var respuestaLogin = TokenResponse(accessToken = "token-abc")
    var usuarioPerfil = usuarioResponseDePrueba()
    var usuarioCompleto = usuarioResponseDePrueba()
    var usuarios: List<UsuarioResponse> = emptyList()
    var fallo: Exception? = null
    var falloPerfil: Exception? = null

    var ultimoLogin: LoginRequest? = null
    var ultimoRegistro: RegistroRequest? = null
    var ultimoCrear: CrearUsuarioRequest? = null
    var ultimaActualizacion: ActualizarUsuarioRequest? = null
    var idActualizado: Long? = null
    var ultimoCambioDeRol: CambiarRolRequest? = null
    var idDesactivado: Long? = null
    var idReactivado: Long? = null
    var idEliminado: Long? = null

    private fun fallarSiCorresponde() {
        fallo?.let { throw it }
    }

    override suspend fun login(body: LoginRequest): TokenResponse {
        fallarSiCorresponde()
        ultimoLogin = body
        return respuestaLogin
    }

    override suspend fun registrar(body: RegistroRequest): UsuarioResponse {
        fallarSiCorresponde()
        ultimoRegistro = body
        return usuarioResponseDePrueba(nombre = body.nombre, email = body.email, rol = "VENDEDOR")
    }

    override suspend fun perfil(): UsuarioResponse {
        fallarSiCorresponde()
        falloPerfil?.let { throw it }
        return usuarioPerfil
    }

    override suspend fun listar(): List<UsuarioResponse> {
        fallarSiCorresponde()
        return usuarios
    }

    override suspend fun obtener(id: Long): UsuarioResponse {
        fallarSiCorresponde()
        return usuarioCompleto
    }

    override suspend fun crear(body: CrearUsuarioRequest): UsuarioResponse {
        fallarSiCorresponde()
        ultimoCrear = body
        return usuarioResponseDePrueba(nombre = body.nombre, email = body.email, rol = body.rol)
    }

    override suspend fun actualizar(id: Long, body: ActualizarUsuarioRequest): UsuarioResponse {
        fallarSiCorresponde()
        idActualizado = id
        ultimaActualizacion = body
        return usuarioResponseDePrueba(id = id, nombre = body.nombre, email = body.email)
    }

    override suspend fun cambiarRol(id: Long, body: CambiarRolRequest): UsuarioResponse {
        fallarSiCorresponde()
        ultimoCambioDeRol = body
        return usuarioResponseDePrueba(id = id, rol = body.rol)
    }

    override suspend fun desactivar(id: Long) {
        fallarSiCorresponde()
        idDesactivado = id
    }

    override suspend fun reactivar(id: Long): UsuarioResponse {
        fallarSiCorresponde()
        idReactivado = id
        return usuarioResponseDePrueba(id = id, activo = true)
    }

    override suspend fun eliminar(id: Long) {
        fallarSiCorresponde()
        idEliminado = id
    }
}