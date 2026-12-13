package com.example.pockettrackkaiju_tea.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pockettrackkaiju_tea.model.CategoriaProducto
import com.example.pockettrackkaiju_tea.model.TipoProducto
import com.example.pockettrackkaiju_tea.ui.components.CamaraNativa
import com.example.pockettrackkaiju_tea.ui.components.FotoProducto
import com.example.pockettrackkaiju_tea.ui.components.ModoCamara
import com.example.pockettrackkaiju_tea.ui.components.OpcionMenu
import com.example.pockettrackkaiju_tea.ui.components.TextoApoyoCampo
import com.example.pockettrackkaiju_tea.util.FotosProducto
import com.example.pockettrackkaiju_tea.viewmodel.AppViewModelFactory
import com.example.pockettrackkaiju_tea.viewmodel.ProductoViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaRegistroProducto(
    productoId: Int? = null,
    viewModel: ProductoViewModel = viewModel(factory = AppViewModelFactory(LocalContext.current)),
    onRegistroExitoso: () -> Unit = {}
) {
    val estado by viewModel.estadoFormulario.collectAsStateWithLifecycle()

    val esEdicion = productoId != null

    LaunchedEffect(productoId) {
        if (productoId != null) viewModel.cargarParaEditar(productoId)
    }

    var menuCategoriaExpandido by remember { mutableStateOf(false) }
    var menuTipoExpandido by remember { mutableStateOf(false) }

    var mostrarMensajeExito by remember { mutableStateOf(false) }

    val contexto = LocalContext.current
    var modoCamara by remember { mutableStateOf<ModoCamara?>(null) }
    var versionFoto by remember { mutableStateOf(0) }
    var errorGaleria by remember { mutableStateOf<String?>(null) }

    val selectorGaleria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            if (FotosProducto.guardarDesdeUri(contexto, uri, estado.codigo)) {
                errorGaleria = null
                versionFoto++
            } else {
                errorGaleria = "No se pudo guardar la imagen elegida."
            }
        }
    }

    val intentarRegistrar: () -> Unit = {
        val exito = if (esEdicion) viewModel.guardarCambios() else viewModel.crearProducto()
        if (exito) mostrarMensajeExito = true
    }

    modoCamara?.let { modo ->
        CamaraNativa(
            modo = modo,
            onCerrar = { modoCamara = null },
            onCodigoEscaneado = { codigo ->
                viewModel.actualizarCodigo(codigo.trim())
                modoCamara = null
            },
            archivoDestino = FotosProducto.archivo(contexto, estado.codigo),
            onFotoCapturada = {
                errorGaleria = null
                versionFoto++
                modoCamara = null
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (esEdicion) "Editar producto" else "Registrar producto",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = estado.codigo,
                onValueChange = viewModel::actualizarCodigo,
                label = { Text("Código") },
                isError = estado.errores.errorCodigo != null,
                readOnly = esEdicion,
                supportingText = {
                    TextoApoyoCampo(
                        error = estado.errores.errorCodigo,
                        ayuda = if (esEdicion) "El código no se puede cambiar." else null
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!esEdicion) {
                    OutlinedButton(
                        onClick = { modoCamara = ModoCamara.ESCANEAR_CODIGO },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Escanear")
                    }
                }
                OutlinedButton(
                    onClick = { if (viewModel.puedeTomarFoto()) modoCamara = ModoCamara.TOMAR_FOTO },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tomar foto")
                }
            }

            OutlinedButton(
                onClick = {
                    if (viewModel.puedeTomarFoto()) {
                        selectorGaleria.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Elegir de galería")
            }

            estado.errores.errorFoto?.let { TextoApoyoCampo(error = it) }
            errorGaleria?.let { TextoApoyoCampo(error = it) }
            FotoProducto(
                codigo = estado.codigo,
                version = versionFoto,
                escala= ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = viewModel::actualizarNombre,
                label = { Text("Nombre") },
                isError = estado.errores.errorNombre != null,
                supportingText = { TextoApoyoCampo(estado.errores.errorNombre) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.descripcion,
                onValueChange = viewModel::actualizarDescripcion,
                label = { Text("Descripción") },
                isError = estado.errores.errorDescripcion != null,
                supportingText = { TextoApoyoCampo(estado.errores.errorDescripcion) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = menuCategoriaExpandido,
                onExpandedChange = { menuCategoriaExpandido = !menuCategoriaExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = estado.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría (Colección)") },
                    isError = estado.errores.errorCategoria != null,
                    supportingText = { TextoApoyoCampo(estado.errores.errorCategoria) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoriaExpandido)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuCategoriaExpandido,
                    onDismissRequest = { menuCategoriaExpandido = false }
                ) {
                    CategoriaProducto.entries.forEach { categoria ->
                        OpcionMenu(
                            texto = categoria.displayName,
                            seleccionada = estado.categoria == categoria.displayName,
                            onClick = {
                                viewModel.actualizarCategoria(categoria.displayName)
                                menuCategoriaExpandido = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = menuTipoExpandido,
                onExpandedChange = { menuTipoExpandido = !menuTipoExpandido },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = estado.tipo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Prenda") },
                    isError = estado.errores.errorTipo != null,
                    supportingText = { TextoApoyoCampo(estado.errores.errorTipo) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoExpandido)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuTipoExpandido,
                    onDismissRequest = { menuTipoExpandido = false }
                ) {
                    TipoProducto.entries.forEach { tipo ->
                        OpcionMenu(
                            texto = tipo.displayName,
                            seleccionada = estado.tipo == tipo.displayName,
                            onClick = {
                                viewModel.actualizarTipo(tipo.displayName)
                                menuTipoExpandido = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = estado.precio,
                onValueChange = viewModel::actualizarPrecio,
                label = { Text("Precio") },
                prefix = { Text("$") },
                isError = estado.errores.errorPrecio != null,
                supportingText = { TextoApoyoCampo(estado.errores.errorPrecio) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.stockActual,
                onValueChange = viewModel::actualizarStockActual,
                label = { Text("Stock actual") },
                isError = estado.errores.errorStockActual != null,
                readOnly = esEdicion,
                supportingText = {
                    TextoApoyoCampo(
                        error = estado.errores.errorStockActual,
                        ayuda = if (esEdicion) "El stock solo cambia con movimientos." else null
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = estado.stockMinimo,
                onValueChange = viewModel::actualizarStockMinimo,
                label = { Text("Stock mínimo") },
                isError = estado.errores.errorStockMinimo != null,
                supportingText = {
                    TextoApoyoCampo(
                        error = estado.errores.errorStockMinimo,
                        ayuda = "Se mostrará una alerta cuando el stock llegue a este número."
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.detalle,
                onValueChange = viewModel::actualizarDetalle,
                label = { Text("Detalle (opcional)") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { intentarRegistrar() }),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = intentarRegistrar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (esEdicion) "Guardar cambios" else "Registrar producto")
            }
        }


        AnimatedVisibility(
            visible = mostrarMensajeExito,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp, start = 16.dp, end = 16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (esEdicion) "¡Producto actualizado con éxito!" else "¡Producto registrado con éxito!",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (mostrarMensajeExito) {
        LaunchedEffect(Unit) {
            delay(2.seconds)
            mostrarMensajeExito = false
            onRegistroExitoso()
        }
    }
}