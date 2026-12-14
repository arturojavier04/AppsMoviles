package com.example.explora2.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.explora2.model.RolUsuario
import com.example.explora2.model.UsuarioUiState
import com.example.explora2.viewmodel.PerfilRegistrado

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAdminScreen(
    estadoUsuario: UsuarioUiState,
    perfiles: List<PerfilRegistrado> = emptyList(),
    onCambiarRolActivo: (RolUsuario) -> Unit,
    onCambiarRolPerfil: (String, RolUsuario) -> Unit = { _, _ -> },
    onEliminarPerfil: (String) -> Unit = {},
    onIrEditarPerfil: () -> Unit,
    onIrAvatar: () -> Unit = {},
    onIrPanelDocente: () -> Unit = {},
    onIrPanelUtp: () -> Unit = {},
    onIrPanelEstudiante: () -> Unit = {},
    onVolverPerfiles: () -> Unit
) {
    PanelAdminContent(
        estadoUsuario = estadoUsuario,
        perfiles = perfiles,
        onCambiarRolActivo = onCambiarRolActivo,
        onCambiarRolPerfil = onCambiarRolPerfil,
        onEliminarPerfil = onEliminarPerfil,
        onIrEditarPerfil = onIrEditarPerfil,
        onIrAvatar = onIrAvatar,
        onIrPanelDocente = onIrPanelDocente,
        onIrPanelUtp = onIrPanelUtp,
        onIrPanelEstudiante = onIrPanelEstudiante,
        onVolverPerfiles = onVolverPerfiles
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PanelAdminContent(
    estadoUsuario: UsuarioUiState,
    perfiles: List<PerfilRegistrado>,
    onCambiarRolActivo: (RolUsuario) -> Unit,
    onCambiarRolPerfil: (String, RolUsuario) -> Unit,
    onEliminarPerfil: (String) -> Unit,
    onIrEditarPerfil: () -> Unit,
    onIrAvatar: () -> Unit,
    onIrPanelDocente: () -> Unit,
    onIrPanelUtp: () -> Unit,
    onIrPanelEstudiante: () -> Unit,
    onVolverPerfiles: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Administrador · Explora 2") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Administración de Cuentas y Roles",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF4527A0)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Estado de cuenta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF311B92)
                    )
                    Text("Nombre: ${estadoUsuario.nombre.ifBlank { "No registrado" }}")
                    Text("Correo: ${estadoUsuario.correo.ifBlank { "No ingresado" }}")
                    Text("Rol activo: ${estadoUsuario.rol.etiqueta}")
                    Text("Sesión: ${if (estadoUsuario.sesionIniciada) "Iniciada" else "Sin iniciar"}")
                }
            }

            Text(
                text = "Perfiles registrados (${perfiles.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (perfiles.isEmpty()) {
                Text(
                    text = "No hay perfiles registrados en la lista.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                perfiles.forEach { perfil ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = perfil.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Correo: ${perfil.correo}")
                            Text("Dirección: ${perfil.direccion}")
                            Text("Rol actual: ${perfil.rol.etiqueta}")

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                RolUsuario.entries.forEach { rol ->
                                    FilterChip(
                                        selected = perfil.rol == rol,
                                        onClick = { onCambiarRolPerfil(perfil.correo, rol) },
                                        label = { Text(rol.etiqueta) }
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onEliminarPerfil(perfil.correo) },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Eliminar perfil")
                            }
                        }
                    }
                }
            }

            Text(
                text = "Asignar rol institucional",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            RolUsuario.entries.forEach { rol ->
                val seleccionado = estadoUsuario.rol == rol
                Button(
                    onClick = { onCambiarRolActivo(rol) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (seleccionado) Color(0xFF5E35B1) else Color(0xFFD1C4E9),
                        contentColor = if (seleccionado) Color.White else Color(0xFF311B92)
                    )
                ) {
                    Text(
                        text = if (seleccionado) "Rol activo: ${rol.etiqueta}" else "Cambiar a: ${rol.etiqueta}",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Gestión de perfil y módulos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Button(
                onClick = onIrEditarPerfil,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
            ) {
                Text("Modificar Perfil", color = Color.White, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onIrAvatar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Personalizar Foto / Avatar")
            }

            OutlinedButton(
                onClick = onIrPanelDocente,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Supervisar Panel Docente")
            }

            OutlinedButton(
                onClick = onIrPanelUtp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Supervisar Panel Jefatura UTP")
            }

            OutlinedButton(
                onClick = onIrPanelEstudiante,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Supervisar Panel Estudiante")
            }

            OutlinedButton(
                onClick = onVolverPerfiles,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver a Selector de Perfiles")
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820)
@Composable
fun PanelAdminScreenPreview() {
    MaterialTheme {
        PanelAdminContent(
            estadoUsuario = UsuarioUiState(
                nombre = "Camila Soto",
                correo = "admin@marcelapaz.cl",
                rol = RolUsuario.ADMINISTRADOR,
                sesionIniciada = true
            ),
            perfiles = listOf(
                PerfilRegistrado(
                    correo = "docente@marcelapaz.cl",
                    nombre = "Docente 2.° Básico",
                    direccion = "Escuela Marcela Paz",
                    rol = RolUsuario.DOCENTE
                )
            ),
            onCambiarRolActivo = {},
            onCambiarRolPerfil = { _, _ -> },
            onEliminarPerfil = {},
            onIrEditarPerfil = {},
            onIrAvatar = {},
            onIrPanelDocente = {},
            onIrPanelUtp = {},
            onIrPanelEstudiante = {},
            onVolverPerfiles = {}
        )
    }
}