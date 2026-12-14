package com.example.explora2.ui.screens.docentes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.explora2.model.GestionErrores
import com.example.explora2.model.GestionUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioGestionScreen(
    navController: NavController? = null,
    uiState: GestionUiState,
    errores: GestionErrores,
    onAsignaturaChange: (String) -> Unit,
    onUnidadChange: (String) -> Unit,
    onObjetivoChange: (String) -> Unit,
    onTipoRecursoChange: (String) -> Unit,
    onTituloChange: (String) -> Unit,
    onDescripcionChange: (String) -> Unit,
    onGuardarClick: () -> Unit,
    onEnviarClick: () -> Unit,
    onEditarClick: () -> Unit = {},
    onActualizarClick: () -> Unit = {},
    onEnviarUtpClick: () -> Unit = {},
    onNuevaPlanificacionClick: () -> Unit = {},
    onEliminarClick: () -> Unit = {},
    mostrarEliminar: Boolean = false
) {
    var confirmarEliminacion by remember { mutableStateOf(false) }
    val modoEdicion = uiState.idRemoto != null && !uiState.enviadoUtp
    val guardadaSinEnviarAUtp = uiState.idRemoto != null && uiState.validado && !uiState.enviadoUtp && uiState.errorEnvio == null && !uiState.enviando

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Planificación Docente") },
                navigationIcon = {
                    if (navController != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.asignatura,
                onValueChange = onAsignaturaChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Asignatura") },
                isError = errores.asignatura != null,
                supportingText = { errores.asignatura?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.unidad,
                onValueChange = onUnidadChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Unidad") },
                isError = errores.unidad != null,
                supportingText = { errores.unidad?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.objetivo,
                onValueChange = onObjetivoChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Objetivo (OA)") },
                isError = errores.objetivo != null,
                supportingText = { errores.objetivo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.tipoRecurso,
                onValueChange = onTipoRecursoChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Tipo de recurso") },
                isError = errores.tipoRecurso != null,
                supportingText = { errores.tipoRecurso?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.titulo,
                onValueChange = onTituloChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Título") },
                isError = errores.titulo != null,
                supportingText = { errores.titulo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.descripcion,
                onValueChange = onDescripcionChange,
                enabled = !uiState.enviadoUtp && !uiState.enviando,
                label = { Text("Instrucción") },
                isError = errores.descripcion != null,
                supportingText = { errores.descripcion?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            if (!uiState.enviadoUtp) {
                Button(
                    onClick = {
                        onGuardarClick()
                        if (uiState.idRemoto != null) onActualizarClick() else onEnviarClick()
                    },
                    enabled = !uiState.enviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            uiState.enviando -> "Guardando..."
                            modoEdicion -> "Actualizar tarea"
                            else -> "Crear tarea"
                        }
                    )
                }
            }

            uiState.errorEnvio?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            if (uiState.enviando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (uiState.idRemoto != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tarea #${uiState.idRemoto} · ${uiState.titulo}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Asignatura: ${uiState.asignatura}")
                        Text("Unidad: ${uiState.unidad}")
                        Text("Objetivo: ${uiState.objetivo}")
                        Text("Recurso: ${uiState.tipoRecurso}")
                        Text("Instrucción: ${uiState.descripcion}")
                        Text(
                            text = when {
                                uiState.autorizado -> "Estado: Autorizada por UTP"
                                uiState.enviadoUtp -> "Estado: Enviada a UTP (pendiente de autorización)"
                                else -> "Estado: Creada / lista para enviar a UTP"
                            },
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onEditarClick,
                                enabled = !uiState.enviando && !uiState.autorizado,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Editar")
                            }

                            if (mostrarEliminar) {
                                OutlinedButton(
                                    onClick = { confirmarEliminacion = true },
                                    enabled = !uiState.enviando && !uiState.autorizado,
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }

                        if (!uiState.enviadoUtp && guardadaSinEnviarAUtp) {
                            Button(
                                onClick = onEnviarUtpClick,
                                enabled = !uiState.enviando,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enviar a UTP")
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onNuevaPlanificacionClick,
                    enabled = !uiState.enviando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear nueva")
                }
            }
        }

        if (confirmarEliminacion) {
            AlertDialog(
                onDismissRequest = { confirmarEliminacion = false },
                title = { Text("Eliminar tarea") },
                text = { Text("¿Deseas eliminar esta tarea?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            confirmarEliminacion = false
                            onEliminarClick()
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { confirmarEliminacion = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Preview(name = "Vista Celular - Formulario Gestión", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun FormularioGestionScreenPreview() {
    MaterialTheme {
        FormularioGestionScreen(
            navController = null,
            uiState = GestionUiState(
                asignatura = "Lenguaje",
                unidad = "Unidad 1",
                objetivo = "OA 03",
                tipoRecurso = "Texto",
                titulo = "Lectura 2.° Básico",
                descripcion = "Lectura guiada"
            ),
            errores = GestionErrores(),
            onAsignaturaChange = {},
            onUnidadChange = {},
            onObjetivoChange = {},
            onTipoRecursoChange = {},
            onTituloChange = {},
            onDescripcionChange = {},
            onGuardarClick = {},
            onEnviarClick = {},
            onEditarClick = {},
            onActualizarClick = {},
            onEnviarUtpClick = {},
            onNuevaPlanificacionClick = {},
            onEliminarClick = {},
            mostrarEliminar = true
        )
    }
}