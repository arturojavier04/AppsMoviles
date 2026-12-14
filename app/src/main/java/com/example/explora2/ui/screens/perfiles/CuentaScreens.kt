package com.example.explora2.ui.screens.perfiles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.explora2.model.RolUsuario
import com.example.explora2.model.UsuarioUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginCuentaScreen(
    estado: UsuarioUiState,
    onCorreoChange: (String) -> Unit,
    onClaveChange: (String) -> Unit,
    onRolChange: (RolUsuario) -> Unit,
    onLoginClick: () -> Unit,
    onIrRecuperarClick: () -> Unit,
    onIrRegistroClick: () -> Unit,
    onCargarSoporteClick: () -> Unit = {}
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Iniciar Sesión") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = estado.correo,
                onValueChange = onCorreoChange,
                label = { Text("Correo institucional") },
                isError = estado.errores.correo != null,
                supportingText = { estado.errores.correo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.clave,
                onValueChange = onClaveChange,
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                isError = estado.errores.clave != null,
                supportingText = { estado.errores.clave?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Rol de acceso", style = MaterialTheme.typography.labelLarge)
            RolUsuario.entries.forEach { rol ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = estado.rol == rol,
                        onClick = { onRolChange(rol) }
                    )
                    Text(rol.etiqueta)
                }
            }

            estado.mensajeEstado?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ingresar")
            }

            TextButton(onClick = onIrRecuperarClick) {
                Text("¿Olvidaste tu contraseña? Recuperar aquí")
            }

            OutlinedButton(
                onClick = onIrRegistroClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Crear cuenta nueva")
            }

            TextButton(
                onClick = onCargarSoporteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Autocompletar cuenta Soporte (Admin)")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarContrasenaScreen(
    correo: String,
    nuevaClave: String,
    errorCorreo: String?,
    mensajeEstado: String?,
    onCorreoChange: (String) -> Unit,
    onNuevaClaveChange: (String) -> Unit,
    onRecuperarClick: () -> Unit,
    onVolverLoginClick: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Recuperar Contraseña") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ingresa tu correo registrado y define una nueva contraseña (mínimo 6 caracteres).")

            OutlinedTextField(
                value = correo,
                onValueChange = onCorreoChange,
                label = { Text("Correo registrado") },
                isError = errorCorreo != null,
                supportingText = { errorCorreo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = nuevaClave,
                onValueChange = onNuevaClaveChange,
                label = { Text("Nueva contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            mensajeEstado?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = onRecuperarClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Restablecer contraseña")
            }

            OutlinedButton(
                onClick = onVolverLoginClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver a Iniciar Sesión")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarPerfilScreen(
    estado: UsuarioUiState,
    onNombreChange: (String) -> Unit,
    onCorreoChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit,
    onRolChange: (RolUsuario) -> Unit,
    onGuardarCambiosClick: () -> Unit,
    onIrAvatarClick: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Modificar Perfil") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = estado.nombre,
                onValueChange = onNombreChange,
                label = { Text("Nombre completo") },
                isError = estado.errores.nombre != null,
                supportingText = { estado.errores.nombre?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.correo,
                onValueChange = onCorreoChange,
                label = { Text("Correo institucional") },
                isError = estado.errores.correo != null,
                supportingText = { estado.errores.correo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.direccion,
                onValueChange = onDireccionChange,
                label = { Text("Dirección / Colegio") },
                isError = estado.errores.direccion != null,
                supportingText = { estado.errores.direccion?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Rol activo: ${estado.rol.etiqueta}", style = MaterialTheme.typography.titleSmall)
            RolUsuario.entries.forEach { rol ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = estado.rol == rol,
                        onClick = { onRolChange(rol) }
                    )
                    Text(rol.etiqueta)
                }
            }

            estado.mensajeEstado?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            OutlinedButton(
                onClick = onIrAvatarClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cambiar Foto / Avatar")
            }

            Button(
                onClick = onGuardarCambiosClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios del perfil")
            }
        }
    }
}