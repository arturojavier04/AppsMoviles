package com.example.explora2.viewmodel

import com.example.explora2.data.model.PlanificacionDto
import com.example.explora2.data.remote.ExploraApiService
import com.example.explora2.model.RolUsuario
import com.example.explora2.repository.PlanificacionRepository
import io.kotest.core.spec.style.FunSpec
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.net.ConnectException
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class CoberturaComplementariaTest : FunSpec({

    lateinit var api: ExploraApiService
    lateinit var vmGestion: GestionViewModel

    val planBase = PlanificacionDto(
        id = 47L,
        asignatura = "Lenguaje",
        unidad = "Unidad 1",
        objetivo = "Comprender",
        tipoRecurso = "Texto",
        titulo = "Lectura",
        descripcion = "Leer una fábula",
        validado = true,
        enviadoUtp = true,
        autorizado = true,
        asignadoAlumno = false,
        respuestaAlumno = "",
        respuestaEntregada = false
    )

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = mockk()
        vmGestion = GestionViewModel(PlanificacionRepository(api))
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // --- USUARIO VIEWMODEL ---

    test("iniciar sesion valida activa sesion y entrega el rol") {
        val vm = UsuarioViewModel()
        vm.onCorreoChange("utp@marcelapaz.cl")
        vm.onClaveChange("123456")
        vm.onRolChange(RolUsuario.UTP)

        var rolEntregado: RolUsuario? = null
        vm.iniciarSesion { rolEntregado = it }

        assertTrue(vm.estado.value.sesionIniciada)
        assertEquals(RolUsuario.UTP, rolEntregado)
        assertNull(vm.estado.value.errores.correo)
        assertNull(vm.estado.value.errores.clave)
    }

    test("iniciar sesion con correo o clave invalidos no inicia sesion") {
        val vm = UsuarioViewModel()
        vm.onCorreoChange("correo_invalido")
        vm.onClaveChange("123")

        var llamado = false
        vm.iniciarSesion { llamado = true }

        assertFalse(vm.estado.value.sesionIniciada)
        assertFalse(llamado)
        assertNotNull(vm.estado.value.errores.correo)
        assertNotNull(vm.estado.value.errores.clave)
    }

    test("restablecer contrasena actualiza correo y clave cuando es valido") {
        val vm = UsuarioViewModel()
        vm.onCorreoRecuperacionChange("docente@marcelapaz.cl")
        vm.onNuevaClaveRecuperacionChange("claveNueva123")

        vm.restablecerContrasena()

        assertEquals("docente@marcelapaz.cl", vm.estado.value.correo)
        assertEquals("claveNueva123", vm.estado.value.clave)
        assertNull(vm.estado.value.errores.recuperacion)
        assertNotNull(vm.estado.value.mensajeEstado)
    }

    test("restablecer contrasena falla por correo invalido o clave corta") {
        val vm = UsuarioViewModel()
        vm.onCorreoRecuperacionChange("sin_arroba")
        vm.onNuevaClaveRecuperacionChange("123456")
        vm.restablecerContrasena()
        assertNotNull(vm.estado.value.errores.recuperacion)

        vm.onCorreoRecuperacionChange("docente@marcelapaz.cl")
        vm.onNuevaClaveRecuperacionChange("123")
        vm.restablecerContrasena()
        assertNotNull(vm.estado.value.errores.recuperacion)
    }

    test("guardar perfil actualizado valida errores y confirma cambio") {
        val vm = UsuarioViewModel()
        vm.onNombreChange("")
        vm.onCorreoChange("sin_arroba")
        vm.onDireccionChange("")
        vm.guardarPerfilActualizado()

        assertNotNull(vm.estado.value.errores.nombre)
        assertNotNull(vm.estado.value.errores.correo)
        assertNotNull(vm.estado.value.errores.direccion)

        vm.onNombreChange("Sofía Rojas")
        vm.onCorreoChange("sofia@marcelapaz.cl")
        vm.onDireccionChange("Colegio Central 45")
        vm.onRolChange(RolUsuario.ALUMNO)
        vm.guardarPerfilActualizado()

        assertNull(vm.estado.value.errores.nombre)
        assertNull(vm.estado.value.errores.correo)
        assertNull(vm.estado.value.errores.direccion)
        assertEquals(RolUsuario.ALUMNO, vm.estado.value.rol)
        assertNotNull(vm.estado.value.mensajeEstado)
    }

    test("cargar credenciales soporte admin deja datos fijos y rol administrador") {
        val vm = UsuarioViewModel()
        vm.cargarCredencialesSoporteAdmin()

        assertEquals("soporte@marcelapaz.cl", vm.estado.value.correo)
        assertEquals("123456", vm.estado.value.clave)
        assertEquals(RolUsuario.ADMINISTRADOR, vm.estado.value.rol)
        assertNull(vm.estado.value.errores.correo)
        assertNull(vm.estado.value.errores.clave)
    }

    // --- GESTION VIEWMODEL: EDICION Y ACTUALIZACION ---

    test("cargar para editar y habilitar edicion actual preparan el formulario") {
        vmGestion.cargarParaEditar(planBase.copy(enviadoUtp = true))
        assertEquals(47L, vmGestion.estado.value.idRemoto)
        assertEquals("Lectura", vmGestion.estado.value.titulo)
        assertFalse(vmGestion.estado.value.enviadoUtp)

        vmGestion.habilitarEdicionActual()
        assertTrue(vmGestion.estado.value.validado)
        assertNull(vmGestion.estado.value.errorEnvio)
    }

    test("actualizar planificacion envia PUT y actualiza estado en exito") {
        vmGestion.cargarParaEditar(planBase)
        vmGestion.onTituloChange("Lectura comprensiva")

        val actualizado = planBase.copy(titulo = "Lectura comprensiva", enviadoUtp = true)
        coEvery { api.obtenerPorId(47L) } returns planBase
        coEvery { api.actualizar(47L, any()) } returns Response.success(actualizado)
        coEvery { api.listar() } returns listOf(actualizado)

        vmGestion.actualizarPlanificacion()

        assertTrue(vmGestion.estado.value.enviadoUtp)
        assertFalse(vmGestion.estado.value.enviando)
        assertNull(vmGestion.estado.value.errorEnvio)
        coVerify(exactly = 1) { api.actualizar(47L, any()) }
    }

    test("actualizar planificacion maneja error de red y 404") {
        vmGestion.cargarParaEditar(planBase)
        coEvery { api.obtenerPorId(47L) } throws ConnectException()

        vmGestion.actualizarPlanificacion()
        assertFalse(vmGestion.estado.value.enviando)
        assertNotNull(vmGestion.estado.value.errorEnvio)

        coEvery { api.obtenerPorId(47L) } throws HttpException(
            Response.error<PlanificacionDto>(404, "".toResponseBody())
        )
        vmGestion.actualizarPlanificacion()
        assertTrue(vmGestion.estado.value.errorEnvio.orEmpty().contains("ya no existe"))
    }

    // --- GESTION VIEWMODEL: ELIMINAR ACTUAL ---

    test("eliminar planificacion actual sin id remoto limpia estado sin llamar a la API") {
        vmGestion.onTituloChange("Borrador local")
        vmGestion.eliminarPlanificacionActual()

        assertEquals("", vmGestion.estado.value.titulo)
        assertNull(vmGestion.estado.value.idRemoto)
        coVerify(exactly = 0) { api.eliminar(any()) }
    }

    test("eliminar planificacion actual bloquea si esta asignada o entregada") {
        vmGestion.cargarParaEditar(planBase.copy(asignadoAlumno = true))
        coEvery { api.obtenerPorId(47L) } returns planBase.copy(asignadoAlumno = true)

        vmGestion.eliminarPlanificacionActual()

        assertNotNull(vmGestion.estado.value.errorEnvio)
        assertFalse(vmGestion.estado.value.enviando)
        coVerify(exactly = 0) { api.eliminar(any()) }
    }

    test("eliminar planificacion actual eliminable borra en servidor y limpia estado") {
        vmGestion.cargarParaEditar(planBase.copy(asignadoAlumno = false, respuestaEntregada = false))
        coEvery { api.obtenerPorId(47L) } returns planBase
        coEvery { api.eliminar(47L) } returns Response.success(204, Unit)

        vmGestion.eliminarPlanificacionActual()

        assertNull(vmGestion.estado.value.idRemoto)
        assertFalse(vmGestion.estado.value.enviando)
        assertNull(vmGestion.estado.value.errorEnvio)
        coVerify(exactly = 1) { api.eliminar(47L) }
    }

    // --- GESTION VIEWMODEL: FLUJOS LOCALES Y ABRIR ACTIVIDAD ---

    test("aprobar contenido, asignar al alumno y entregar respuesta local") {
        vmGestion.aprobarContenido()
        assertTrue(vmGestion.estado.value.autorizado)
        assertTrue(vmGestion.estado.value.asignadoAlumno)

        vmGestion.asignarAlAlumno()
        assertTrue(vmGestion.estado.value.asignadoAlumno)

        vmGestion.onRespuestaAlumnoChange("   ")
        vmGestion.entregarRespuesta()
        assertNotNull(vmGestion.estado.value.errorRespuesta)
        assertFalse(vmGestion.estado.value.respuestaEntregada)

        vmGestion.onRespuestaAlumnoChange("El zorro y las uvas")
        vmGestion.entregarRespuesta()
        assertNull(vmGestion.estado.value.errorRespuesta)
        assertTrue(vmGestion.estado.value.respuestaEntregada)
    }

    test("abrir actividad alumno maneja no autorizada, id distinto o error de conexion") {
        coEvery { api.obtenerPorId(47L) } returns planBase.copy(autorizado = false, asignadoAlumno = true)
        vmGestion.abrirActividadAlumno(47L)
        assertNull(vmGestion.consultaAlumno.value.detalle)
        assertNotNull(vmGestion.consultaAlumno.value.errorDetalle)

        coEvery { api.obtenerPorId(47L) } throws ConnectException()
        vmGestion.abrirActividadAlumno(47L)
        assertNull(vmGestion.consultaAlumno.value.detalle)
        assertNotNull(vmGestion.consultaAlumno.value.errorDetalle)
    }
})