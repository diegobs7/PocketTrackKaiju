# PocketTrackKaiju — Grupo TDA

**Integrantes:**
Andres Marin · andr.marin@duocuc.cl
Thomas Araya · thom.araya@duocuc.cl
Diego Bergeret · di.bergeret@duocuc.cl

**Caso:** Gestión y trazabilidad de inventario para Kaiju. La tienda llevaba el control de stock en registros manuales y planillas, lo que provocaba diferencias entre el stock registrado y el real, olvidos de entradas o salidas y poca visibilidad de los productos por reponer. PocketTrackKaiju es una app Android que permite consultar productos, registrar movimientos de inventario y ventas, y avisar cuando un producto llega a su stock mínimo, con acceso según el rol de cada persona.

**Arquitectura:** Kotlin + Jetpack Compose (Material 3), patrón MVVM con Room para la persistencia local de productos y movimientos. Los **usuarios** viven en un backend Spring Boot propio, al que la app se conecta con Retrofit.

**Repositorios:**
- App móvil (este repositorio): https://github.com/diegobs7/PocketTrackKaiju
- Backend de usuarios (compartido con DSY1104): https://github.com/diegobs7/veterinaria-san-marcos-backend

## Documentación y entregables
- Carpeta de entregables (Drive): <ENLACE_DRIVE_ENTREGABLES>
- Documentación técnica (PDF): <ENLACE_PDF_DOCUMENTACION_TECNICA>
- Informe de cobertura y pruebas (PDF): <ENLACE_PDF_INFORME_COBERTURA>
- Reporte HTML de cobertura: [`docs/cobertura/index.html`](docs/cobertura/index.html)
- Video de demostración (enlace directo): <ENLACE_DIRECTO_VIDEO>

## Diseño y planificación
- Sketch, wireframe, mockup y demás material de diseño del equipo: [Carpeta de Drive](https://drive.google.com/drive/folders/1V6GZy7kpqRMFlPZa9oV5EDltnO8Kaddy?usp=sharing)
- Planificación en Trello: [Aplicacion Movil Para Kaiju](https://trello.com/b/I1EDK3JD/aplicacion-movil-para-kaiju)

## Funcionalidades implementadas
- **Inicio de sesión contra el backend** con correo y contraseña (el backend entrega un token JWT que la app envía en cada petición). Opción "Recordarme": se guarda el id del usuario y el token en SharedPreferences, y al reabrir la app se restaura la sesión consultando `/auth/me`. **Registro** de usuarios nuevos, que quedan con rol Vendedor.
- **Engranaje en el login** para cambiar la dirección del servidor (IP del backend) sin recompilar. Por defecto apunta al servidor de cada compilación: el computador (`10.0.2.2:8080`) en debug y el backend en AWS en release.
- **Roles y permisos:** el menú y las acciones cambian según el rol.
- **Catálogo** de productos con búsqueda y filtro por categoría, y **detalle del producto** con foto, stock, indicador de stock bajo e historial de movimientos.
- **Gestión de productos** (administrador): agregar, editar y eliminar con confirmación. No se puede eliminar un producto que ya tiene movimientos.
- **Movimientos de inventario:** entrada, salida por venta, salida por consumo y ajuste. Actualizan el stock y no permiten sacar más unidades de las que hay. Cada movimiento queda con fecha y responsable.
- **Ventas** (administrador): productos más y menos vendidos y categorías más vendidas.
- **Alertas de stock bajo:** pestaña con los productos que están en su stock mínimo o por debajo.
- **Gestión de usuarios conectada al backend** (administrador): crear, listar, editar, cambiar rol, desactivar, reactivar y eliminar definitivamente. Se muestra la fecha de creación de cada usuario.
- **Valor del dólar (API externa):** banner en el catálogo con el dólar del día y precio en USD en cada producto (mindicador.cl).
- **Formularios validados** (login, registro, producto y movimiento) con mensajes de error por campo. Las reglas viven en los ViewModels, no en las pantallas.
- **Animaciones** de retroalimentación en los formularios y splash de inicio.
- **Pruebas:** 196 pruebas unitarias de ViewModels, repositorios, modelos y configuración (`app/src/test`), con 86,5 % de cobertura de líneas del código lógico (ver `docs/cobertura/index.html`), y pruebas de emulación del flujo de login (`app/src/androidTest`).

### Permisos por rol
| Rol | Qué puede hacer |
|---|---|
| Administrador | Todo: productos, todos los tipos de movimiento, alertas, ventas y usuarios. |
| Encargado de inventario | Registrar entradas, salidas por consumo y ajustes; ver alertas. |
| Vendedor | Consultar el catálogo y registrar salidas por venta. |

## Recursos nativos
| Recurso | Permiso y tipo | RF / necesidad del caso que cumple | Qué pasa si el usuario dice que no |
|---|---|---|---|
| Cámara (CameraX + ML Kit) | `CAMERA`, permiso peligroso: se pide en tiempo de ejecución al abrir el escáner o la foto | Leer códigos de barras o QR para registrar movimientos y productos más rápido, y tomar la foto del producto | Se explica para qué se usa el permiso y se ofrece abrir los ajustes. La app sigue funcionando: los códigos se pueden escribir a mano. |
| Selector de fotos del sistema (Photo Picker) | No requiere permisos: el propio sistema muestra la galería y la app solo recibe la imagen elegida | Elegir una foto ya hecha de la galería para el producto, sin tomarla con la cámara | No pide permiso, así que no hay nada que rechazar. Si no se elige ninguna imagen, la foto actual no cambia. Si la imagen no se puede guardar, se muestra un mensaje en el formulario. |
| Notificaciones | `POST_NOTIFICATIONS`, permiso peligroso desde Android 13: se pide en tiempo de ejecución. Antes de Android 13 no se pide. | Avisar cuando un producto llega a su stock mínimo | No se envían avisos, pero los productos con stock bajo se siguen viendo en la pestaña Alertas. |

## Endpoints utilizados

### Backend de usuarios (propio)
Repositorio: https://github.com/diegobs7/veterinaria-san-marcos-backend. La app envía `aplicacion = KAIJU`, y los roles son `ADMINISTRADOR`, `VENDEDOR` y `ENCARGADO_INVENTARIO`. Dirección por defecto: depende de la compilación. La versión debug (Android Studio) usa `http://10.0.2.2:8080/`, que es el computador visto desde el emulador; la versión release (el APK de `entrega/`) usa la dirección definida en `URL_BACKEND_RELEASE` de `gradle.properties`. En ambos casos se cambia desde el engranaje del login.

| Método | Ruta | Para qué la usa la app |
|---|---|---|
| POST | `/api/v1/auth/login` | Iniciar sesión (devuelve el token) |
| POST | `/api/v1/auth/register` | Registro de usuarios nuevos |
| GET | `/api/v1/auth/me` | Restaurar la sesión y datos del usuario |
| GET | `/api/v1/usuarios` | Listar usuarios |
| GET | `/api/v1/usuarios/{id}` | Leer un usuario antes de editarlo |
| POST | `/api/v1/usuarios` | Crear usuario con rol (administrador) |
| PUT | `/api/v1/usuarios/{id}` | Editar usuario |
| PATCH | `/api/v1/usuarios/{id}/rol` | Cambiar rol |
| DELETE | `/api/v1/usuarios/{id}` | Desactivar usuario |
| PATCH | `/api/v1/usuarios/{id}/activar` | Reactivar usuario |
| DELETE | `/api/v1/usuarios/{id}/eliminar` | Eliminar definitivamente |

### APIs externas (no se mezclan con el backend)
| API | Endpoint | Uso en la app |
|---|---|---|
| mindicador.cl (dólar) | `GET https://mindicador.cl/api/dolar` | Banner del dólar y precio en USD en el catálogo |
| PokéAPI | `GET https://pokeapi.co/api/v2/pokemon/{nombre o número}` | Easter egg (ver más abajo) |

## Cómo ejecutar el proyecto
**Requisitos:** Android Studio estable reciente (compatible con Android Gradle Plugin 9.x) y un celular Android 7.0 o superior (API 24+) o un emulador. La cámara se prueba mejor en un celular real.

1. Clonar el repositorio: `git clone https://github.com/diegobs7/PocketTrackKaiju.git`
2. Abrir la carpeta en Android Studio y esperar el *Gradle Sync*.
3. Conectar el celular (con depuración USB) o iniciar un emulador, y presionar **Run**.
4. Si ya había una versión anterior instalada, se actualiza sin perder los productos ni los movimientos: la base de datos tiene migraciones (ver `database/Migraciones.kt`). Se comprobó con una prueba manual: se instaló la versión con base v1, se creó un producto y un movimiento, y luego se actualizó a la v2 sin desinstalar. Los datos se conservaron y la app abrió sin errores.
5. **Backend:** la app necesita el backend en ejecución (ver el README del repositorio del backend). La dirección por defecto se define por entorno en `app/build.gradle.kts`: debug apunta a `http://10.0.2.2:8080/` (tu computador, desde el emulador) y release lee `URL_BACKEND_RELEASE` de `gradle.properties`. Para usar otro servidor sin recompilar, en el login el **engranaje** abre el diálogo del servidor: se escribe la IP o dirección (`http://IP:8080/`) y se guarda; **Restablecer** vuelve a la dirección por defecto. El teléfono o emulador debe tener acceso de red a esa dirección y al puerto 8080. El backend crea al arrancar un administrador con las variables `ADMIN_EMAIL` y `ADMIN_PASSWORD`; con él se entra y se crean los demás usuarios.
6. Para instalar sin compilar, usar el **APK firmado** de la carpeta `entrega/`.

**Usuarios:** viven en el backend. Se entra con el administrador que crea el backend al arrancar y desde la pantalla de usuarios se crean los demás. Roles de cada app: Administrador, Encargado de inventario y Vendedor.

**Catálogo inicial:** si el catálogo está vacío, la app carga 10 productos de prueba (KAI-001 a KAI-010) para poder probarla de inmediato. Como administrador se pueden agregar, editar o eliminar con el botón **+** y las opciones del detalle.

**Pruebas unitarias:** `./gradlew testDebugUnitTest` (o botón derecho sobre `app/src/test` y *Run Tests*).

**Pruebas de emulación:** con un emulador o celular conectado, `./gradlew connectedDebugAndroidTest` (o botón derecho sobre `app/src/androidTest` y *Run Tests*). Comprueban el login funcionando en pantalla.

## APK firmado y llave
- **APK firmado (release):** `entrega/PocketTrackKaiju-release.apk`, firmado con la llave de práctica del curso.
- **Llave:** la llave `.jks` es solo académica y no se publica en el repositorio. Se entrega al docente por el buzón del AVA. Para generar una propia: `keytool -genkeypair -v -keystore llaves/kaiju-release.jks -alias kaiju -keyalg RSA -keysize 2048 -validity 10000`, y luego completar `keystore.properties` (ver `keystore.properties.example`).
- **Configuración de firma:** `signingConfigs` en `app/build.gradle.kts`, que lee las credenciales desde `keystore.properties` en la raíz (archivo ignorado por Git). El formato está en `keystore.properties.example`.
- **Cómo generarlo de nuevo:** copiar `keystore.properties.example` a `keystore.properties`, completar las contraseñas de la llave y ejecutar `./gradlew assembleRelease`. El resultado queda en `app/build/outputs/apk/release/app-release.apk`.

| APK firmado | Llave `.jks` (solo local) |
|---|---|
| ![APK firmado](docs/apk-firmado.png) | ![Llave jks](docs/llave-jks.png) |

## Estructura del proyecto (`app/src/main/java/com/example/pockettrackkaiju_tea`)
- `model/`: modelos de la app (Producto y Movimiento son entidades de Room; Usuario es un modelo del backend), enums y reglas de permisos por rol.
- `database/`: base de datos Room (versión 2) con los DAOs de productos y movimientos, y las migraciones en `Migraciones.kt`. Los esquemas exportados están en `app/schemas/`.
- `repository/`: repositorios, los únicos que hablan con los DAOs o con el backend.
- `viewmodel/`: ViewModels con el estado (StateFlow) y las validaciones, más la fábrica que les entrega los repositorios.
- `ui/`: pantallas, componentes reutilizables y tema (colores y tipografía).
- `navigation/`: rutas y NavHost.
- `util/`: sesión guardada, notificaciones, manejo de fotos y cálculo de ventas.

## Créditos
- Tipografía **Unbounded** (solo en el encabezado), © The Unbounded Project Authors, licencia SIL Open Font License 1.1. Ver `LICENCIA_Unbounded_OFL.txt`.
- Logo de Kaiju Serigrafía, usado con fines académicos.

## Easter egg: Pokémon sorpresa (API externa)

Función oculta que consume una API REST real.

- **API:** [PokéAPI](https://pokeapi.co/) (pública, sin autenticación).
- **Endpoint:** `GET https://pokeapi.co/api/v2/pokemon/{nombre o número}`
- **Cómo activarlo:** tocar **3 veces seguidas el logo del encabezado** (máximo 1,5 segundos entre un toque y el siguiente). Funciona en cualquier pantalla, incluido el login. Se abre un diálogo con un Pokémon al azar (del 1 al 151).
- **Qué se puede hacer en el diálogo:** ver la ficha (imagen, tipos, altura y peso), pedir otro Pokémon con **Al azar**, o buscar por nombre o número (por ejemplo `pikachu` o `25`).
- **Estados:** carga, resultado y error con botón **Reintentar** (no encontrado, sin conexión, respuesta inválida).
- **Reutilización:** el `PokemonRepository` guarda en memoria las fichas ya consultadas para no repetir peticiones.

**Arquitectura:**

| Capa | Archivo | Responsabilidad |
|---|---|---|
| View | `EncabezadoKaiju`, `DialogoPokemon` | Detectar el toque en el logo y dibujar el estado. |
| ViewModel | `EasterEggViewModel` | Contar los toques, validar la entrada, ejecutar la consulta y publicar `EasterEggUiState`. |
| Repository | `PokemonRepository` | Normalizar la búsqueda y reutilizar respuestas (caché). |
| Datos remotos | `PokeApi`, `PokeApiClient`, `PokemonDto` | Retrofit + Gson: petición `GET` y conversión del JSON. |

**Cómo probarlo:**
1. Abrir la app y tocar 3 veces el logo del encabezado: aparece un Pokémon.
2. Buscar `pikachu` o su número #25, u otro pokemon por nombre o número.

![Pokémon sorpresa](docs/pokemon-sorpresa.jpeg)
