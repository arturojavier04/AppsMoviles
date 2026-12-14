package com.example.explora2.viewmodel

import androidx.lifecycle.ViewModel
import com.example.explora2.model.RolUsuario
import com.example.explora2.model.UsuarioErrores
import com.example.explora2.model.UsuarioUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class PerfilRegistrado(
    val correo: String,
    val nombre: String,
    val direccion: String,
    val rol: RolUsuario
)

class UsuarioViewModel : ViewModel() {
    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado

    private val _perfiles = MutableStateFlow(
        listOf(
            PerfilRegistrado(
                correo = "soporte@marcelapaz.cl",
                nombre = "Soporte Institucional",
                direccion = "Escuela Marcela Paz",
                rol = RolUsuario.ADMINISTRADOR
            ),
            PerfilRegistrado(
                correo = "docente@marcelapaz.cl",
                nombre = "Docente 2.° Básico",
                direccion = "Escuela Marcela Paz",
                rol = RolUsuario.DOCENTE
            ),
            PerfilRegistrado(
                correo = "utp@marcelapaz.cl",
                nombre = "Jefatura UTP",
                direccion = "Escuela Marcela Paz",
                rol = RolUsuario.UTP
            ),
            PerfilRegistrado(
                correo = "alumno@marcelapaz.cl",
                nombre = "Estudiante 2.° Básico",
                direccion = "Escuela Marcela Paz",
                rol = RolUsuario.ALUMNO
            )
        )
    )
    val perfiles: StateFlow<List<PerfilRegistrado>> = _perfiles

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombre = valor,
                mensajeEstado = null,
                errores = it.errores.copy(nombre = null)
            )
        }
    }

    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(
                correo = valor,
                mensajeEstado = null,
                errores = it.errores.copy(correo = null)
            )
        }
    }

    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(
                clave = valor,
                mensajeEstado = null,
                errores = it.errores.copy(clave = null)
            )
        }
    }

    fun onDireccionChange(valor: String) {
        _estado.update {
            it.copy(
                direccion = valor,
                mensajeEstado = null,
                errores = it.errores.copy(direccion = null)
            )
        }
    }

    fun onRolChange(rol: RolUsuario) {
        _estado.update {
            it.copy(rol = rol, mensajeEstado = null)
        }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update {
            it.copy(aceptaTerminos = valor, mensajeEstado = null)
        }
    }

    fun onCorreoRecuperacionChange(valor: String) {
        _estado.update {
            it.copy(
                correoRecuperacion = valor,
                mensajeEstado = null,
                errores = it.errores.copy(recuperacion = null)
            )
        }
    }

    fun onNuevaClaveRecuperacionChange(valor: String) {
        _estado.update {
            it.copy(
                nuevaClaveRecuperacion = valor,
                mensajeEstado = null,
                errores = it.errores.copy(recuperacion = null)
            )
        }
    }

    private fun registrarEnListaSiValido(estadoActual: UsuarioUiState) {
        val correoNormalizado = estadoActual.correo.trim().lowercase()
        if (correoNormalizado.isBlank() || !correoNormalizado.contains("@")) return

        val perfilActualizado = PerfilRegistrado(
            correo = correoNormalizado,
            nombre = estadoActual.nombre.trim().ifBlank { "Usuario sin nombre" },
            direccion = estadoActual.direccion.trim().ifBlank { "Sin dirección" },
            rol = estadoActual.rol
        )

        _perfiles.update { lista ->
            val existe = lista.any { it.correo.equals(correoNormalizado, ignoreCase = true) }
            if (existe) {
                lista.map {
                    if (it.correo.equals(correoNormalizado, ignoreCase = true)) perfilActualizado else it
                }
            } else {
                lista + perfilActualizado
            }
        }
    }

    fun cambiarRolPerfil(correo: String, nuevoRol: RolUsuario) {
        val correoNormalizado = correo.trim().lowercase()
        _perfiles.update { lista ->
            lista.map { perfil ->
                if (perfil.correo.equals(correoNormalizado, ignoreCase = true)) {
                    perfil.copy(rol = nuevoRol)
                } else {
                    perfil
                }
            }
        }

        if (_estado.value.correo.trim().equals(correoNormalizado, ignoreCase = true)) {
            _estado.update {
                it.copy(
                    rol = nuevoRol,
                    mensajeEstado = "Rol actualizado a ${nuevoRol.etiqueta}"
                )
            }
        }
    }

    fun eliminarPerfil(correo: String) {
        val correoNormalizado = correo.trim().lowercase()
        _perfiles.update { lista ->
            lista.filterNot { it.correo.equals(correoNormalizado, ignoreCase = true) }
        }

        if (_estado.value.correo.trim().equals(correoNormalizado, ignoreCase = true)) {
            _estado.update {
                it.copy(
                    nombre = "",
                    correo = "",
                    direccion = "",
                    sesionIniciada = false,
                    mensajeEstado = "Perfil eliminado"
                )
            }
        }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val errores = UsuarioErrores(
            nombre = if (estadoActual.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!estadoActual.correo.contains("@")) "Correo inválido" else null,
            clave = if (estadoActual.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (estadoActual.direccion.isBlank()) "Campo obligatorio" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.clave,
            errores.direccion
        ).isNotEmpty()

        val esValido = !hayErrores && estadoActual.aceptaTerminos
        if (esValido) {
            registrarEnListaSiValido(estadoActual)
        }

        _estado.update { it.copy(errores = errores) }
        return esValido
    }

    fun iniciarSesion(onExito: (RolUsuario) -> Unit) {
        val actual = _estado.value
        val errorCorreo = if (!actual.correo.contains("@")) "Correo inválido" else null
        val errorClave = if (actual.clave.length < 6) "Debe tener al menos 6 caracteres" else null

        if (errorCorreo != null || errorClave != null) {
            _estado.update {
                it.copy(
                    errores = it.errores.copy(correo = errorCorreo, clave = errorClave),
                    mensajeEstado = null
                )
            }
            return
        }

        registrarEnListaSiValido(actual)

        _estado.update {
            it.copy(
                sesionIniciada = true,
                errores = it.errores.copy(correo = null, clave = null),
                mensajeEstado = "Sesión iniciada como ${actual.rol.etiqueta}"
            )
        }
        onExito(actual.rol)
    }

    fun restablecerContrasena() {
        val actual = _estado.value
        val errorRec = when {
            !actual.correoRecuperacion.contains("@") -> "Correo inválido"
            actual.nuevaClaveRecuperacion.length < 6 -> "Debe tener al menos 6 caracteres"
            else -> null
        }

        if (errorRec != null) {
            _estado.update {
                it.copy(
                    errores = it.errores.copy(recuperacion = errorRec),
                    mensajeEstado = null
                )
            }
            return
        }

        _estado.update {
            it.copy(
                correo = actual.correoRecuperacion,
                clave = actual.nuevaClaveRecuperacion,
                errores = it.errores.copy(recuperacion = null),
                mensajeEstado = "Contraseña restablecida correctamente"
            )
        }
    }

    fun guardarPerfilActualizado() {
        val actual = _estado.value
        val errores = UsuarioErrores(
            nombre = if (actual.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!actual.correo.contains("@")) "Correo inválido" else null,
            direccion = if (actual.direccion.isBlank()) "Campo obligatorio" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.direccion
        ).isNotEmpty()

        if (hayErrores) {
            _estado.update { it.copy(errores = errores, mensajeEstado = null) }
            return
        }

        registrarEnListaSiValido(actual)

        _estado.update {
            it.copy(
                errores = errores,
                mensajeEstado = "Perfil actualizado (${actual.rol.etiqueta})"
            )
        }
    }

    fun cargarCredencialesSoporteAdmin() {
        val soporte = UsuarioUiState(
            nombre = "Soporte Institucional",
            correo = "soporte@marcelapaz.cl",
            clave = "123456",
            direccion = "Escuela Marcela Paz",
            rol = RolUsuario.ADMINISTRADOR,
            errores = UsuarioErrores(),
            mensajeEstado = "Credenciales de soporte cargadas"
        )
        registrarEnListaSiValido(soporte)
        _estado.value = soporte
    }
}