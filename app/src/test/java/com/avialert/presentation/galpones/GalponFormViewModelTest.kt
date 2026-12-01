package com.avialert.presentation.galpones

import androidx.lifecycle.SavedStateHandle
import com.avialert.device.UbicacionProvider
import com.avialert.domain.model.EstadoGalpon
import com.avialert.domain.model.Galpon
import com.avialert.domain.repository.GalponRepository
import com.avialert.presentation.navigation.Rutas
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class GalponFormViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<GalponRepository>()
    private val ubicacion = mockk<UbicacionProvider>()

    private fun vmNuevo() = GalponFormViewModel(SavedStateHandle(mapOf(Rutas.ARG_GALPON_ID to -1L)), repo, ubicacion)

    @Test
    fun `crear con campos vacios muestra errores`() {
        val vm = vmNuevo()
        vm.guardar()
        with(vm.state.value) {
            assertNotNull(nombreError); assertNotNull(granjaError)
            assertNotNull(temperaturaError); assertNotNull(humedadError)
        }
        coVerify(exactly = 0) { repo.guardarGalpon(any()) }
    }

    @Test
    fun `crear galpon valido envia estado calculado`() {
        val enviado = slot<Galpon>()
        coEvery { repo.guardarGalpon(capture(enviado)) } returns 10L
        val vm = vmNuevo()
        vm.onNombreChange("Galpón 9"); vm.onGranjaChange("Los Aromos")
        vm.onTemperaturaChange("30"); vm.onHumedadChange("65")
        vm.onFotoCapturada("content://foto")
        vm.guardar()
        assertTrue(vm.state.value.guardado)
        assertEquals(0L, enviado.captured.id)
        assertEquals(EstadoGalpon.ADVERTENCIA, enviado.captured.estado)
        assertEquals("content://foto", enviado.captured.fotoUri)
    }

    @Test
    fun `editar carga los datos y no exige temperatura`() {
        coEvery { repo.obtenerGalpon(5) } returns Datos.galpon(5)
        val enviado = slot<Galpon>()
        coEvery { repo.guardarGalpon(capture(enviado)) } returns 5L
        val vm = GalponFormViewModel(SavedStateHandle(mapOf(Rutas.ARG_GALPON_ID to 5L)), repo, ubicacion)
        assertTrue(vm.state.value.esEdicion)
        assertEquals("Galpón 5", vm.state.value.nombre)
        vm.onNombreChange("Galpón Editado")
        vm.guardar()
        assertEquals(5L, enviado.captured.id)
        assertEquals("Galpón Editado", enviado.captured.nombre)
    }

    @Test
    fun `error del servidor al guardar`() {
        coEvery { repo.guardarGalpon(any()) } throws IOException()
        val vm = vmNuevo()
        vm.onNombreChange("Galpón 9"); vm.onGranjaChange("Los Aromos")
        vm.onTemperaturaChange("25"); vm.onHumedadChange("60")
        vm.guardar()
        assertFalse(vm.state.value.guardado)
        assertEquals("No se pudo guardar el galpón", vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertEquals(null, vm.state.value.mensaje)
    }

    @Test
    fun `ubicacion obtenida y fallida`() {
        coEvery { ubicacion.obtenerActual() } returns Result.success(-33.5 to -71.1)
        coEvery { ubicacion.obtenerDireccion(-33.5, -71.1) } returns "Calle Ortúzar 345, Melipilla"
        val vm = vmNuevo()
        vm.obtenerUbicacion()
        assertTrue(vm.state.value.tieneUbicacion)
        assertEquals("Calle Ortúzar 345, Melipilla", vm.state.value.direccion)
        assertFalse(vm.state.value.obteniendoUbicacion)

        coEvery { ubicacion.obtenerActual() } returns Result.failure(SecurityException("Permiso de ubicación no concedido"))
        vm.obtenerUbicacion()
        assertEquals("Permiso de ubicación no concedido", vm.state.value.mensaje)
    }

    @Test
    fun `ubicacion sin direccion disponible igual se registra`() {
        coEvery { ubicacion.obtenerActual() } returns Result.success(-33.5 to -71.1)
        coEvery { ubicacion.obtenerDireccion(any(), any()) } returns null
        val vm = vmNuevo()
        vm.obtenerUbicacion()
        assertTrue(vm.state.value.tieneUbicacion)
        assertEquals(null, vm.state.value.direccion)
        assertEquals("Ubicación registrada (sin dirección disponible)", vm.state.value.mensaje)
    }

    @Test
    fun `la direccion se envia al guardar`() {
        val enviado = slot<Galpon>()
        coEvery { repo.guardarGalpon(capture(enviado)) } returns 11L
        coEvery { ubicacion.obtenerActual() } returns Result.success(-33.5 to -71.1)
        coEvery { ubicacion.obtenerDireccion(any(), any()) } returns "Calle Ortúzar 345, Melipilla"
        val vm = vmNuevo()
        vm.onNombreChange("Galpón 9"); vm.onGranjaChange("Los Aromos")
        vm.onTemperaturaChange("25"); vm.onHumedadChange("60")
        vm.obtenerUbicacion()
        vm.guardar()
        assertEquals("Calle Ortúzar 345, Melipilla", enviado.captured.direccion)
    }

    @Test
    fun `permiso denegado muestra mensaje`() {
        val vm = vmNuevo()
        vm.onPermisoDenegado("cámara")
        assertTrue(vm.state.value.mensaje!!.contains("cámara"))
    }
}
