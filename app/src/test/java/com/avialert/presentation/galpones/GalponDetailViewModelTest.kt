package com.avialert.presentation.galpones

import androidx.lifecycle.SavedStateHandle
import com.avialert.device.VerificadorEstados
import com.avialert.domain.model.Clima
import com.avialert.domain.model.Galpon
import com.avialert.domain.model.Rol
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.ClimaRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.presentation.navigation.Rutas
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class GalponDetailViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<GalponRepository>(relaxed = true)
    private val climaRepo = mockk<ClimaRepository>()
    private val auth = mockk<AuthRepository>()
    private val verificador = mockk<VerificadorEstados>(relaxed = true)
    private val climaEsperado = Clima(30.0, 40.0, 10.0, 0, "2026-11-26T12:00")

    @Before
    fun setUp() {
        every { auth.sesionActual() } returns Datos.supervisor
        every { repo.observarMediciones(1) } returns flowOf(emptyList())
        every { repo.observarGalpones() } returns flowOf(listOf(Datos.galpon(1)))
        coEvery { repo.refrescarDetalle(1) } returns Result.success(Unit)
        coEvery { climaRepo.climaActual(any(), any()) } returns Result.success(climaEsperado)
    }

    private fun crearVm(galpon: Galpon? = Datos.galpon(1)): GalponDetailViewModel {
        every { repo.observarGalpon(1) } returns flowOf(galpon)
        return GalponDetailViewModel(SavedStateHandle(mapOf(Rutas.ARG_GALPON_ID to 1L)), repo, climaRepo, auth, verificador)
    }

    @Test
    fun `carga galpon, refresca desde el microservicio y pide clima con su ubicacion`() {
        val vm = crearVm()
        with(vm.state.value) {
            assertEquals("Galpón 1", galpon?.nombre)
            assertEquals(Rol.SUPERVISOR, rol)
            assertEquals(climaEsperado, clima)
            assertFalse(climaUbicacionPorDefecto)
        }
        coVerify { repo.refrescarDetalle(1) }
        coVerify { climaRepo.climaActual(-33.6, -71.2) }
    }

    @Test
    fun `sin ubicacion usa la ubicacion por defecto`() {
        val vm = crearVm(Datos.galpon(1, lat = null, lon = null))
        assertTrue(vm.state.value.climaUbicacionPorDefecto)
        coVerify {
            climaRepo.climaActual(GalponDetailViewModel.LATITUD_POR_DEFECTO, GalponDetailViewModel.LONGITUD_POR_DEFECTO)
        }
    }

    @Test
    fun `error de la API externa no afecta los datos del galpon`() {
        coEvery { climaRepo.climaActual(any(), any()) } returns Result.failure(IOException())
        val vm = crearVm()
        assertNotNull(vm.state.value.climaError)
        assertNotNull(vm.state.value.galpon)
    }

    @Test
    fun `sin conexion con el microservicio muestra aviso`() {
        coEvery { repo.refrescarDetalle(1) } returns Result.failure(IOException())
        val vm = crearVm()
        assertNotNull(vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertEquals(null, vm.state.value.mensaje)
    }

    @Test
    fun `medicion invalida no se envia`() {
        val vm = crearVm()
        vm.onTemperaturaChange("abc")
        vm.onHumedadChange("150")
        vm.registrarMedicion()
        assertNotNull(vm.state.value.temperaturaError)
        assertNotNull(vm.state.value.humedadError)
        coVerify(exactly = 0) { repo.registrarMedicion(any(), any(), any()) }
    }

    @Test
    fun `medicion critica se registra y avisa la alerta`() {
        val vm = crearVm()
        vm.onTemperaturaChange("33,5")
        vm.onHumedadChange("70")
        vm.registrarMedicion()
        coVerify { repo.registrarMedicion(1, 33.5, 70.0) }
        // Se revisa si el galpon cambio de estado para enviar la notificacion de color
        io.mockk.verify { verificador.procesar(any()) }
        with(vm.state.value) {
            assertTrue(medicionRegistrada)
            assertEquals("", temperatura)
            assertTrue(mensaje!!.contains("crítica"))
        }
        vm.medicionConfirmada()
        assertFalse(vm.state.value.medicionRegistrada)
    }

    @Test
    fun `medicion de advertencia y normal muestran su mensaje`() {
        val vm = crearVm()
        vm.onTemperaturaChange("29"); vm.onHumedadChange("60"); vm.registrarMedicion()
        assertTrue(vm.state.value.mensaje!!.contains("advertencia"))
        vm.onTemperaturaChange("22"); vm.onHumedadChange("60"); vm.registrarMedicion()
        assertEquals("Medición registrada correctamente.", vm.state.value.mensaje)
    }

    @Test
    fun `error al registrar medicion muestra mensaje`() {
        coEvery { repo.registrarMedicion(any(), any(), any()) } throws IOException()
        val vm = crearVm()
        vm.onTemperaturaChange("25"); vm.onHumedadChange("60"); vm.registrarMedicion()
        assertEquals("No se pudo registrar la medición", vm.state.value.mensaje)
        assertFalse(vm.state.value.guardando)
    }

    @Test
    fun `eliminar pide confirmacion y luego hace DELETE`() {
        val vm = crearVm()
        vm.pedirEliminacion()
        assertTrue(vm.state.value.confirmandoEliminacion)
        vm.cancelarEliminacion()
        assertFalse(vm.state.value.confirmandoEliminacion)
        vm.pedirEliminacion()
        vm.eliminar()
        coVerify { repo.eliminarGalpon(1) }
        assertTrue(vm.state.value.eliminado)
    }

    @Test
    fun `error al eliminar muestra mensaje`() {
        coEvery { repo.eliminarGalpon(1) } throws IOException()
        val vm = crearVm()
        vm.eliminar()
        assertFalse(vm.state.value.eliminado)
        assertEquals("No se pudo eliminar el galpón", vm.state.value.mensaje)
    }

    @Test
    fun `reintentar clima sin galpon no hace nada`() {
        val vm = crearVm(galpon = null)
        vm.cargarClima()
        coVerify(exactly = 0) { climaRepo.climaActual(any(), any()) }
    }
}
