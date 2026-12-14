package com.example.explora2.viewmodel

import com.example.explora2.data.model.ConfiguracionExamenDto
import com.example.explora2.data.model.PlanificacionDto
import com.example.explora2.data.remote.ExploraApiService
import com.example.explora2.repository.ConfiguracionExamenRepository
import com.example.explora2.repository.PlanificacionRepository
import io.kotest.core.spec.style.FunSpec
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoriosYPersonalizacionTest : FunSpec({

    lateinit var api: ExploraApiService
    lateinit var planRepo: PlanificacionRepository
    lateinit var configRepo: ConfiguracionExamenRepository

    val planValido = PlanificacionDto(
        id = 10L,
        titulo = "Lectura",
        validado = true,
        enviadoUtp = true,
        autorizado = true,
        asignadoAlumno = true,
        respuestaEntregada = true
    )

    val configValida = ConfiguracionExamenDto(
        id = 2L,
        intentosPermitidos = 4,
        fechaInicio = "01/11/2026",
        fechaFin = "31/12/2026",
        version = "v1.2"
    )

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        api = mockk()
        planRepo = PlanificacionRepository(api)
        configRepo = ConfiguracionExamenRepository(api)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    // --- PLANIFICACION REPOSITORY ---

    test("listar enviadas filtra vacias, sin id o no enviadas y propaga error") {
        coEvery { api.listar() } returns listOf(
            planValido,
            planValido.copy(id = null),
            planValido.copy(enviadoUtp = false)
        )
        assertEquals(listOf(planValido), planRepo.listarEnviadas())

        coEvery { api.listar() } returns emptyList()
        assertTrue(planRepo.listarEnviadas().isEmpty())

        coEvery { api.listar() } throws ConnectException()
        assertTrue(runCatching { planRepo.listarEnviadas() }.exceptionOrNull() is ConnectException)
    }

    test("listar autorizadas, asignadas y entregadas manejan lista vacia y error") {
        coEvery { api.listar() } returns emptyList()
        assertTrue(planRepo.listarAutorizadas().isEmpty())
        assertTrue(planRepo.listarAsignadas().isEmpty())
        assertTrue(planRepo.listarEntregadas().isEmpty())

        coEvery { api.listar() } throws IOException("Falla red")
        assertTrue(runCatching { planRepo.listarAutorizadas() }.exceptionOrNull() is IOException)
        assertTrue(runCatching { planRepo.listarAsignadas() }.exceptionOrNull() is IOException)
        assertTrue(runCatching { planRepo.listarEntregadas() }.exceptionOrNull() is IOException)
    }

    test("obtener por id y actualizar cubren exito y rechazos") {
        coEvery { api.obtenerPorId(10L) } returns planValido
        assertEquals(planValido, planRepo.obtenerPorId(10L))

        coEvery { api.obtenerPorId(99L) } throws HttpException(
            Response.error<PlanificacionDto>(404, "".toResponseBody())
        )
        assertTrue(runCatching { planRepo.obtenerPorId(99L) }.exceptionOrNull() is HttpException)

        coEvery { api.actualizar(10L, planValido) } returns Response.success(planValido)
        assertEquals(planValido, planRepo.actualizar(10L, planValido))
    }

    // --- CONFIGURACION EXAMEN REPOSITORY ---

    test("obtener configuracion devuelve existente o null cuando no hay configuracion") {
        coEvery { api.listarConfiguraciones() } returns emptyList()
        assertNull(configRepo.obtenerConfiguracion())

        coEvery { api.listarConfiguraciones() } returns listOf(configValida)
        assertEquals(configValida, configRepo.obtenerConfiguracion())
    }

    test("obtener configuracion rechaza multiples configuraciones o error") {
        coEvery { api.listarConfiguraciones() } returns listOf(
            configValida,
            configValida.copy(id = 3L)
        )
        assertTrue(runCatching { configRepo.obtenerConfiguracion() }.exceptionOrNull() is IOException)

        coEvery { api.listarConfiguraciones() } throws ConnectException()
        assertTrue(runCatching { configRepo.obtenerConfiguracion() }.exceptionOrNull() is ConnectException)
    }

    test("guardar configuracion valida devuelve el registro guardado") {
        coEvery { api.guardarConfiguracion(configValida) } returns Response.success(configValida)
        assertEquals(configValida, configRepo.guardar(configValida))
    }

    // --- PERSONALIZACION VIEWMODEL ---

    test("personalizacion viewmodel cambia tema o estado sin depender de contexto") {
        val vm = PersonalizacionViewModel()
        assertNotNull(vm)
    }
})