package com.example.explora2.model

data class UsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val direccion: String = "",
    val rol: RolUsuario = RolUsuario.DOCENTE,
    val aceptaTerminos: Boolean = false,
    val sesionIniciada: Boolean = false,
    val correoRecuperacion: String = "",
    val nuevaClaveRecuperacion: String = "",
    val mensajeEstado: String? = null,
    val errores: UsuarioErrores = UsuarioErrores()
)