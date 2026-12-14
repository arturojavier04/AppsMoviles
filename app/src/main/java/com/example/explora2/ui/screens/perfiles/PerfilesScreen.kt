package com.example.explora2.ui.screens.perfiles

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.explora2.model.RolUsuario
import com.example.explora2.navigation.Screen

@Composable
fun PerfilesScreen(
    navController: NavController,
    onSeleccionarRol: (RolUsuario) -> Unit = {}
) {
    PerfilesContent(
        onDocenteClick = {
            onSeleccionarRol(RolUsuario.DOCENTE)
            navController.navigate(Screen.LoginUsuario.route)
        },
        onUtpClick = {
            onSeleccionarRol(RolUsuario.UTP)
            navController.navigate(Screen.LoginUsuario.route)
        },
        onEstudianteClick = {
            onSeleccionarRol(RolUsuario.ALUMNO)
            navController.navigate(Screen.LoginUsuario.route)
        },
        onAdminClick = {
            onSeleccionarRol(RolUsuario.ADMINISTRADOR)
            navController.navigate(Screen.LoginUsuario.route)
        },
        onLoginClick = { navController.navigate(Screen.LoginUsuario.route) },
        onRegistroClick = { navController.navigate(Screen.RegistroAcceso.route) }
    )
}

@Composable
fun PerfilesContent(
    onDocenteClick: () -> Unit,
    onUtpClick: () -> Unit,
    onEstudianteClick: () -> Unit,
    onAdminClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    onRegistroClick: () -> Unit = {}
) {
    val fondoPantalla = Color(0xFFF8FAFC)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = fondoPantalla
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "📖", fontSize = 32.sp)
                    Text(
                        text = "EXPLORA 2",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0)
                    )
                    Text(
                        text = "Escuela Marcela Paz · 2.° Básico",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF424242)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onLoginClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Iniciar sesión")
                }
                OutlinedButton(
                    onClick = onRegistroClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Registrarse")
                }
            }

            // 1. Docente
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("👩‍🏫 Docente", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                    Text("Organiza contenidos, evaluaciones y actividades", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onDocenteClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ingresar como Docente", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. Jefatura UTP
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("👩‍💼 Jefatura UTP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
                    Text("Supervisa Objetivos de Aprendizaje y autorizaciones", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onUtpClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ingresar como Jefatura UTP", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3. Estudiante
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("👦 Estudiante", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF004D40))
                    Text("Aprende, rinde tus pruebas y suma estrellas", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onEstudianteClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("¡Comenzar a Explorar!", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 4. Administrador
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🛠️ Administrador", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF4527A0))
                    Text("Administra cuentas, roles y acceso institucional", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onAdminClick,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E35B1)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Panel Administrador", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 820)
@Composable
fun PerfilesScreenPreview() {
    MaterialTheme {
        PerfilesContent(
            onDocenteClick = {},
            onUtpClick = {},
            onEstudianteClick = {},
            onAdminClick = {}
        )
    }
}