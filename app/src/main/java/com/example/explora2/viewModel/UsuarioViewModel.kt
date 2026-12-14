package com.example.explora2.viewmodel

import androidx.lifecycle.ViewModel
import com.example.explora2.model.RolUsuario
import com.example.explora2.model.UsuarioErrores
import com.example.explora2.model.UsuarioUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class UsuarioViewModel : ViewModel() {
    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado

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

        _estado.update { it.copy(errores = errores) }
        return !hayErrores && estadoActual.aceptaTerminos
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

        _estado.update {
            it.copy(
                errores = errores,
                mensajeEstado = "Perfil actualizado (${actual.rol.etiqueta})"
            )
        }
    }

    fun cargarCredencialesSoporteAdmin() {
        _estado.update {
            it.copy(
                nombre = "Soporte Institucional",
                correo = "soporte@marcelapaz.cl",
                clave = "123456",
                direccion = "Escuela Marcela Paz",
                rol = RolUsuario.ADMINISTRADOR,
                errores = UsuarioErrores(),
                mensajeEstado = "Credenciales de soporte cargadas"
            )
        }
    }
}