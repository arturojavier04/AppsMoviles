package com.example.explora2.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAdminScreen(
    estadoUsuario: UsuarioUiState,
    onCambiarRolActivo: (RolUsuario) -> Unit,
    onIrEditarPerfil: () -> Unit,
    onIrAvatar: () -> Unit = {},
    onIrPanelDocente: () -> Unit = {},
    onIrPanelUtp: () -> Unit = {},
    onIrPanelEstudiante: () -> Unit = {},
    onVolverPerfiles: () -> Unit
) {
    PanelAdminContent(
        estadoUsuario = estadoUsuario,
        onCambiarRolActivo = onCambiarRolActivo,
        onIrEditarPerfil = onIrEditarPerfil,
        onIrAvatar = onIrAvatar,
        onIrPanelDocente = onIrPanelDocente,
        onIrPanelUtp = onIrPanelUtp,
        onIrPanelEstudiante = onIrPanelEstudiante,
        onVolverPerfiles = onVolverPerfiles
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAdminContent(
    estadoUsuario: UsuarioUiState,
    onCambiarRolActivo: (RolUsuario) -> Unit,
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
            onCambiarRolActivo = {},
            onIrEditarPerfil = {},
            onIrAvatar = {},
            onIrPanelDocente = {},
            onIrPanelUtp = {},
            onIrPanelEstudiante = {},
            onVolverPerfiles = {}
        )
    }
}