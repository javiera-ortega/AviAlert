package com.avialert.data.repository

import com.avialert.data.local.dao.AlertaDao
import com.avialert.data.local.dao.GalponDao
import com.avialert.data.local.dao.MedicionDao
import com.avialert.data.local.entity.AlertaEntity
import com.avialert.data.local.entity.GalponEntity
import com.avialert.data.local.entity.MedicionEntity
import com.avialert.data.remote.api.AlertasApi
import com.avialert.data.remote.api.GalponesApi
import com.avialert.data.remote.dto.AlertaDto
import com.avialert.data.remote.dto.AtenderRequestDto
import com.avialert.data.remote.dto.GalponDto
import com.avialert.data.remote.dto.MedicionDto
import com.avialert.data.remote.dto.MedicionRequestDto
import com.avialert.domain.model.EstadoGalpon
import com.avialert.util.Datos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * Se prueba la logica del repositorio sin red ni base de datos:
 * las APIs Retrofit y los DAOs de Room se reemplazan por mocks (MockK).
 */
class GalponRepositoryImplTest {

    private val galponesApi = mockk<GalponesApi>()
    private val alertasApi = mockk<AlertasApi>()
    private val galponDao = mockk<GalponDao>(relaxed = true)
    private val medicionDao = mockk<MedicionDao>(relaxed = true)
    private val alertaDao = mockk<AlertaDao>(relaxed = true)
    private lateinit var repo: GalponRepositoryImpl

    private fun dto(id: Long = 1, temp: Double = 25.0) =
        GalponDto(id, "Galpón $id", "Granja", temp, 60.0, EstadoGalpon.desdeTemperatura(temp).name, null, null, null, 1000)

    private fun entidad(id: Long = 1) =
        GalponEntity(id, "Galpón $id", "Granja", 25.0, 60.0, "NORMAL", null, null, null, 1000)

    @Before
    fun setUp() {
        repo = GalponRepositoryImpl(galponesApi, alertasApi, galponDao, medicionDao, alertaDao)
        coEvery { alertasApi.listar(any()) } returns emptyList()
        coEvery { galponesApi.mediciones(any()) } returns emptyList()
    }

    @Test
    fun `observar galpones convierte entidades a dominio`() = runTest {
        every { galponDao.observarTodos() } returns flowOf(listOf(entidad(1), entidad(2)))
        val lista = repo.observarGalpones().first()
        assertEquals(2, lista.size)
        assertEquals(EstadoGalpon.NORMAL, lista[0].estado)
    }

    @Test
    fun `observar galpon, mediciones y alertas desde la cache`() = runTest {
        every { galponDao.observarPorId(1) } returns flowOf(null)
        every { medicionDao.observarPorGalpon(1) } returns flowOf(listOf(MedicionEntity(1, 1, 25.0, 60.0, 10)))
        every { alertaDao.observarActivas() } returns flowOf(listOf(AlertaEntity(1, 1, "G", "CRITICO", "m", 10)))
        coEvery { galponDao.obtenerPorId(1) } returns entidad(1)

        assertNull(repo.observarGalpon(1).first())
        assertEquals(1, repo.observarMediciones(1).first().size)
        assertEquals(EstadoGalpon.CRITICO, repo.observarAlertasActivas().first()[0].severidad)
        assertEquals("Galpón 1", repo.obtenerGalpon(1)?.nombre)
    }

    @Test
    fun `refrescar galpones guarda los remotos y borra los que ya no existen`() = runTest {
        coEvery { galponesApi.listar() } returns listOf(dto(1), dto(3))

        val resultado = repo.refrescarGalpones()

        assertTrue(resultado.isSuccess)
        coVerify { galponDao.guardarTodos(match { it.size == 2 }) }
        coVerify { galponDao.eliminarExcepto(listOf(1L, 3L)) }
    }

    @Test
    fun `refrescar galpones sin conexion devuelve failure y no toca la cache`() = runTest {
        coEvery { galponesApi.listar() } throws IOException("sin red")

        val resultado = repo.refrescarGalpones()

        assertTrue(resultado.isFailure)
        coVerify(exactly = 0) { galponDao.eliminarExcepto(any()) }
    }

    @Test
    fun `crear galpon hace POST y sincroniza detalle y alertas`() = runTest {
        coEvery { galponesApi.crear(any()) } returns dto(10, temp = 33.0)
        coEvery { galponesApi.obtener(10) } returns dto(10, temp = 33.0)

        val id = repo.guardarGalpon(Datos.galpon(id = 0, temp = 33.0))

        assertEquals(10L, id)
        coVerify { galponesApi.crear(any()) }
        coVerify { galponesApi.mediciones(10) }
        coVerify { alertasApi.listar(false) }
    }

    @Test
    fun `editar galpon hace PUT`() = runTest {
        coEvery { galponesApi.actualizar(5, any()) } returns dto(5)

        val id = repo.guardarGalpon(Datos.galpon(id = 5))

        assertEquals(5L, id)
        coVerify(exactly = 0) { galponesApi.crear(any()) }
        coVerify { galponDao.guardar(match { it.id == 5L }) }
    }

    @Test
    fun `eliminar galpon hace DELETE y limpia la cache`() = runTest {
        coEvery { galponesApi.eliminar(1) } returns Response.success(Unit)

        repo.eliminarGalpon(1)

        coVerify { medicionDao.eliminarPorGalpon(1) }
        coVerify { alertaDao.eliminarPorGalpon(1) }
        coVerify { galponDao.eliminar(1) }
    }

    @Test(expected = IllegalStateException::class)
    fun `eliminar galpon con error del servidor lanza excepcion`() = runTest {
        coEvery { galponesApi.eliminar(1) } returns Response.error(404, "".toResponseBody(null))
        repo.eliminarGalpon(1)
    }

    @Test
    fun `registrar medicion envia los valores y refresca`() = runTest {
        val cuerpo = slot<MedicionRequestDto>()
        coEvery { galponesApi.registrarMedicion(1, capture(cuerpo)) } returns MedicionDto(9, 1, 30.0, 65.0, 10)
        coEvery { galponesApi.obtener(1) } returns dto(1, temp = 30.0)
        coEvery { galponesApi.mediciones(1) } returns listOf(MedicionDto(9, 1, 30.0, 65.0, 10))

        repo.registrarMedicion(1, 30.0, 65.0)

        assertEquals(30.0, cuerpo.captured.temperatura, 0.0)
        coVerify { galponDao.guardar(match { it.estado == "ADVERTENCIA" }) }
        coVerify { medicionDao.guardarTodas(match { it.size == 1 }) }
        coVerify { alertasApi.listar(false) }
    }

    @Test
    fun `obtener mediciones descarga del servidor y lee la cache`() = runTest {
        coEvery { galponesApi.mediciones(1) } returns listOf(MedicionDto(9, 1, 30.0, 65.0, 10))
        coEvery { medicionDao.obtenerPorGalpon(1) } returns listOf(MedicionEntity(9, 1, 30.0, 65.0, 10))

        val mediciones = repo.obtenerMediciones(1)

        assertEquals(30.0, mediciones.single().temperatura, 0.0)
        coVerify { medicionDao.guardarTodas(match { it.size == 1 }) }
    }

    @Test
    fun `obtener mediciones sin conexion usa la cache`() = runTest {
        coEvery { galponesApi.mediciones(1) } throws IOException()
        coEvery { medicionDao.obtenerPorGalpon(1) } returns emptyList()

        assertTrue(repo.obtenerMediciones(1).isEmpty())
        coVerify(exactly = 0) { medicionDao.eliminarPorGalpon(1) }
    }

    @Test
    fun `refrescar alertas guarda solo las activas`() = runTest {
        coEvery { alertasApi.listar(false) } returns listOf(AlertaDto(4, 1, "G1", "CRITICO", "m", 10, false, null))

        assertTrue(repo.refrescarAlertas().isSuccess)

        coVerify { alertaDao.guardarTodas(match { it.single().id == 4L }) }
        coVerify { alertaDao.eliminarExcepto(listOf(4L)) }
    }

    @Test
    fun `confirmar alerta hace PUT con la observacion sin espacios`() = runTest {
        val cuerpo = slot<AtenderRequestDto>()
        coEvery { alertasApi.atender(4, capture(cuerpo)) } returns AlertaDto(4, 1, "G1", "CRITICO", "m", 10, true, "Ventiladores ON")

        repo.confirmarAlerta(4, "  Ventiladores ON  ")

        assertEquals("Ventiladores ON", cuerpo.captured.observacion)
        coVerify { alertaDao.guardar(match { it.atendida }) }
    }
}
