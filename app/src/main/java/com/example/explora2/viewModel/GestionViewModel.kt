package com.example.explora2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.explora2.data.model.PlanificacionDto
import com.example.explora2.model.ConsultaUtpUiState
import com.example.explora2.repository.PlanificacionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.example.explora2.model.GestionErrores
import com.example.explora2.model.GestionUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import com.example.explora2.model.ConsultaDocenteUiState
import com.example.explora2.model.ConsultaAlumnoUiState
import com.example.explora2.model.RevisionEntregasUiState

class GestionViewModel(
    private val repositorio: PlanificacionRepository = PlanificacionRepository()
) : ViewModel() {

    private var siguienteIdLocal = 1L

    private val _consulta = MutableStateFlow(ConsultaUtpUiState())
    val consulta: StateFlow<ConsultaUtpUiState> = _consulta
    private var consultaActiva: Job? = null

    private val _consultaDocente = MutableStateFlow(ConsultaDocenteUiState())
    val consultaDocente: StateFlow<ConsultaDocenteUiState> = _consultaDocente
    private var consultaDocenteActiva: Job? = null

    private val _consultaAlumno = MutableStateFlow(ConsultaAlumnoUiState())
    val consultaAlumno: StateFlow<ConsultaAlumnoUiState> = _consultaAlumno
    private var consultaAlumnoActiva: Job? = null
    private var detalleAlumnoActivo: Job? = null

    private val _revisionEntregas = MutableStateFlow(RevisionEntregasUiState())
    val revisionEntregas: StateFlow<RevisionEntregasUiState> = _revisionEntregas
    private var revisionEntregasActiva: Job? = null

    private val _estado = MutableStateFlow(GestionUiState())
    val estado: StateFlow<GestionUiState> = _estado

    // Cambios de los campos del docente

    fun onAsignaturaChange(valor: String) {
        _estado.update {
            it.copy(
                asignatura = valor,
                errores = it.errores.copy(asignatura = null),
                validado = false
            )
        }
    }

    fun onUnidadChange(valor: String) {
        _estado.update {
            it.copy(
                unidad = valor,
                errores = it.errores.copy(unidad = null),
                validado = false
            )
        }
    }

    fun onObjetivoChange(valor: String) {
        _estado.update {
            it.copy(
                objetivo = valor,
                errores = it.errores.copy(objetivo = null),
                validado = false
            )
        }
    }

    fun onTipoRecursoChange(valor: String) {
        _estado.update {
            it.copy(
                tipoRecurso = valor,
                errores = it.errores.copy(tipoRecurso = null),
                validado = false
            )
        }
    }

    fun onTituloChange(valor: String) {
        _estado.update {
            it.copy(
                titulo = valor,
                errores = it.errores.copy(titulo = null),
                validado = false
            )
        }
    }

    fun onDescripcionChange(valor: String) {
        _estado.update {
            it.copy(
                descripcion = valor,
                errores = it.errores.copy(descripcion = null),
                validado = false
            )
        }
    }

    // Validaciones del formulario docente

    fun validarFormulario(): Boolean {
        val actual = _estado.value

        val errores = GestionErrores(
            asignatura = if (actual.asignatura.isBlank()) "Campo obligatorio" else null,
            unidad = if (actual.unidad.isBlank()) "Campo obligatorio" else null,
            objetivo = if (actual.objetivo.isBlank()) "Campo obligatorio" else null,
            tipoRecurso = if (actual.tipoRecurso.isBlank()) "Campo obligatorio" else null,
            titulo = if (actual.titulo.isBlank()) "Campo obligatorio" else null,
            descripcion = if (actual.descripcion.isBlank()) "Campo obligatorio" else null
        )

        val hayErrores = listOfNotNull(
            errores.asignatura,
            errores.unidad,
            errores.objetivo,
            errores.tipoRecurso,
            errores.titulo,
            errores.descripcion
        ).isNotEmpty()

        _estado.update {
            it.copy(
                errores = errores,
                validado = !hayErrores
            )
        }

        return !hayErrores
    }

    // CREAR tarea localmente (sin servidor)
    fun enviarAUtp() {
        if (_estado.value.enviando || _estado.value.idRemoto != null || !validarFormulario()) return
        val borrador = _estado.value
        val nuevoId = siguienteIdLocal++

        val nuevaPlanificacion = PlanificacionDto(
            id = nuevoId,
            asignatura = borrador.asignatura,
            unidad = borrador.unidad,
            objetivo = borrador.objetivo,
            tipoRecurso = borrador.tipoRecurso,
            titulo = borrador.titulo,
            descripcion = borrador.descripcion,
            validado = true,
            enviadoUtp = false,
            autorizado = false,
            asignadoAlumno = false,
            respuestaAlumno = "",
            respuestaEntregada = false
        )

        _estado.update {
            it.copy(
                idRemoto = nuevoId,
                validado = true,
                enviadoUtp = false,
                enviando = false,
                errorEnvio = null
            )
        }

        _consultaDocente.update { anterior ->
            anterior.copy(
                cargando = false,
                planificaciones = anterior.planificaciones.filter { it.id != nuevoId } + nuevaPlanificacion,
                error = null
            )
        }
    }

    // ENVIAR A UTP localmente (sin servidor)
    fun enviarTareaAUtp() {
        val actual = _estado.value
        val id = actual.idRemoto ?: return
        if (!validarFormulario()) return

        val planActualizado = PlanificacionDto(
            id = id,
            asignatura = actual.asignatura,
            unidad = actual.unidad,
            objetivo = actual.objetivo,
            tipoRecurso = actual.tipoRecurso,
            titulo = actual.titulo,
            descripcion = actual.descripcion,
            validado = true,
            enviadoUtp = true,
            autorizado = actual.autorizado,
            asignadoAlumno = actual.asignadoAlumno,
            respuestaAlumno = actual.respuestaAlumno,
            respuestaEntregada = actual.respuestaEntregada
        )

        _estado.update {
            it.copy(
                validado = true,
                enviadoUtp = true,
                errorEnvio = null
            )
        }

        _consulta.update { consultaActual ->
            consultaActual.copy(
                cargando = false,
                solicitudes = consultaActual.solicitudes.filter { it.id != id } + planActualizado,
                error = null
            )
        }

        _consultaDocente.update { docenteActual ->
            docenteActual.copy(
                planificaciones = docenteActual.planificaciones.map {
                    if (it.id == id) planActualizado else it
                }
            )
        }
    }

    // Habilita edición sobre el registro recién creado
    fun habilitarEdicionActual() {
        _estado.update {
            it.copy(
                enviadoUtp = false,
                validado = true,
                errorEnvio = null
            )
        }
    }

    // Carga una planificación existente desde la lista del docente para editarla
    fun cargarParaEditar(plan: PlanificacionDto) {
        _estado.value = GestionUiState(
            asignatura = plan.asignatura.orEmpty(),
            unidad = plan.unidad.orEmpty(),
            objetivo = plan.objetivo.orEmpty(),
            tipoRecurso = plan.tipoRecurso.orEmpty(),
            titulo = plan.titulo.orEmpty(),
            descripcion = plan.descripcion.orEmpty(),
            idRemoto = plan.id,
            validado = true,
            enviadoUtp = false,
            autorizado = plan.autorizado,
            asignadoAlumno = plan.asignadoAlumno,
            respuestaAlumno = plan.respuestaAlumno.orEmpty(),
            respuestaEntregada = plan.respuestaEntregada
        )
    }

    // ACTUALIZAR tarea localmente (sin servidor)
    fun actualizarPlanificacion() {
        val id = _estado.value.idRemoto ?: return
        if (!validarFormulario()) return

        val borrador = _estado.value
        val planActualizado = PlanificacionDto(
            id = id,
            asignatura = borrador.asignatura,
            unidad = borrador.unidad,
            objetivo = borrador.objetivo,
            tipoRecurso = borrador.tipoRecurso,
            titulo = borrador.titulo,
            descripcion = borrador.descripcion,
            validado = true,
            enviadoUtp = false,
            autorizado = borrador.autorizado,
            asignadoAlumno = borrador.asignadoAlumno,
            respuestaAlumno = borrador.respuestaAlumno,
            respuestaEntregada = borrador.respuestaEntregada
        )

        _estado.update {
            it.copy(
                validado = true,
                enviadoUtp = false,
                enviando = false,
                errorEnvio = null
            )
        }

        _consultaDocente.update { docenteActual ->
            docenteActual.copy(
                planificaciones = docenteActual.planificaciones.map {
                    if (it.id == id) planActualizado else it
                }
            )
        }

        _consulta.update { consultaActual ->
            consultaActual.copy(
                solicitudes = consultaActual.solicitudes.map {
                    if (it.id == id) planActualizado else it
                }
            )
        }
    }

    // UTP: Cargar solicitudes enviadas (mantiene las creadas localmente)
    fun cargarSolicitudes() {
        _consulta.update {
            it.copy(cargando = false, error = null)
        }
    }

    fun consultarDetalle(id: Long) {
        val plan = _consulta.value.solicitudes.firstOrNull { it.id == id }
        _consulta.update {
            it.copy(
                cargando = false,
                detalle = plan,
                error = if (plan == null) "Solicitud no encontrada." else null
            )
        }
    }

    // UTP: Autorizar planificación localmente
    fun autorizarPlanificacion(id: Long) {
        _consulta.update { estado ->
            val actualizadas = estado.solicitudes.map {
                if (it.id == id) it.copy(autorizado = true) else it
            }
            estado.copy(
                solicitudes = actualizadas,
                detalle = actualizadas.firstOrNull { it.id == id },
                autorizando = false,
                error = null
            )
        }

        _consultaDocente.update { docenteActual ->
            docenteActual.copy(
                planificaciones = docenteActual.planificaciones.map {
                    if (it.id == id) it.copy(autorizado = true) else it
                }
            )
        }

        if (_estado.value.idRemoto == id) {
            _estado.update { it.copy(autorizado = true) }
        }
    }

    fun aprobarContenido() {
        _estado.update {
            it.copy(
                enviadoUtp = true,
                autorizado = true,
                asignadoAlumno = true
            )
        }
    }

    // READ - Lista las planificaciones creadas por el docente
    fun cargarPlanificacionesDocente() {
        _consultaDocente.update {
            it.copy(cargando = false, error = null)
        }
    }

    fun asignarPlanificacion(id: Long) {
        _consultaDocente.update { estado ->
            estado.copy(
                planificaciones = estado.planificaciones.map {
                    if (it.id == id && it.autorizado) it.copy(asignadoAlumno = true) else it
                },
                asignandoId = null,
                error = null
            )
        }

        val asignadas = _consultaDocente.value.planificaciones.filter { it.asignadoAlumno }
        _consultaAlumno.update { it.copy(actividades = asignadas) }

        if (_estado.value.idRemoto == id) {
            _estado.update { it.copy(asignadoAlumno = true) }
        }
    }

    // DELETE - Elimina una planificación desde el listado docente
    fun eliminarPlanificacion(id: Long) {
        _consultaDocente.update { anterior ->
            anterior.copy(
                planificaciones = anterior.planificaciones.filter { it.id != id },
                mensaje = "Planificación #$id eliminada correctamente.",
                eliminandoId = null,
                error = null
            )
        }

        _consulta.update { consultaActual ->
            consultaActual.copy(
                solicitudes = consultaActual.solicitudes.filter { it.id != id }
            )
        }

        if (_estado.value.idRemoto == id) {
            _estado.value = GestionUiState()
        }
    }

    // DELETE - Elimina la planificación actual desde el formulario
    fun eliminarPlanificacionActual() {
        val id = _estado.value.idRemoto ?: run {
            nuevaPlanificacion()
            return
        }

        _consultaDocente.update { anterior ->
            anterior.copy(
                planificaciones = anterior.planificaciones.filter { it.id != id },
                mensaje = "Planificación #$id eliminada correctamente."
            )
        }

        _consulta.update { consultaActual ->
            consultaActual.copy(
                solicitudes = consultaActual.solicitudes.filter { it.id != id }
            )
        }

        _estado.value = GestionUiState()
    }

    fun asignarAlAlumno() {
        _estado.update {
            it.copy(autorizado = true, asignadoAlumno = true)
        }
    }

    fun cargarActividadesAlumno() {
        val asignadas = _consultaDocente.value.planificaciones.filter { it.asignadoAlumno }
        _consultaAlumno.update {
            it.copy(cargando = false, actividades = asignadas, error = null)
        }
    }

    fun abrirActividadAlumno(id: Long) {
        val plan = _consultaAlumno.value.actividades.firstOrNull { it.id == id }
        _consultaAlumno.update {
            it.copy(
                cargandoDetalle = false,
                detalle = plan,
                respuesta = plan?.respuestaAlumno.orEmpty(),
                errorDetalle = if (plan == null) "Esta actividad no está disponible." else null,
                errorRespuesta = null
            )
        }
    }

    fun onRespuestaAlumnoChange(valor: String) {
        _estado.update {
            it.copy(respuestaAlumno = valor, errorRespuesta = null)
        }
    }

    fun entregarRespuesta() {
        val actual = _estado.value

        if (actual.respuestaAlumno.isBlank()) {
            _estado.update {
                it.copy(errorRespuesta = "Debes escribir una respuesta")
            }
        } else {
            _estado.update {
                it.copy(respuestaEntregada = true, errorRespuesta = null)
            }
        }
    }

    fun cambiarRespuestaRemota(valor: String) {
        val actual = _consultaAlumno.value
        if (actual.enviando || actual.detalle == null || actual.detalle.respuestaEntregada) return

        _consultaAlumno.update {
            it.copy(respuesta = valor, errorRespuesta = null)
        }
    }

    fun entregarRespuestaRemota() {
        val estado = _consultaAlumno.value
        val detalle = estado.detalle ?: return
        val id = detalle.id ?: return
        val respuesta = estado.respuesta.trim()

        if (respuesta.isBlank()) {
            _consultaAlumno.update {
                it.copy(errorRespuesta = "Debes escribir una respuesta.")
            }
            return
        }

        val actualizado = detalle.copy(
            respuestaAlumno = respuesta,
            respuestaEntregada = true
        )

        _consultaAlumno.update { anterior ->
            anterior.copy(
                detalle = actualizado,
                respuesta = respuesta,
                actividades = anterior.actividades.map { if (it.id == id) actualizado else it },
                enviando = false,
                errorRespuesta = null
            )
        }

        _consultaDocente.update { docenteActual ->
            docenteActual.copy(
                planificaciones = docenteActual.planificaciones.map {
                    if (it.id == id) actualizado else it
                }
            )
        }
    }

    fun cargarEntregasDocente() {
        val entregadas = _consultaDocente.value.planificaciones.filter { it.respuestaEntregada }
        _revisionEntregas.update {
            it.copy(cargando = false, entregas = entregadas, error = null)
        }
    }

    fun nuevaPlanificacion() {
        _estado.update {
            GestionUiState()
        }
    }
}