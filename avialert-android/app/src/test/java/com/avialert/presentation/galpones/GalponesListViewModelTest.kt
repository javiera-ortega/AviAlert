package com.avialert.presentation.galpones

import com.avialert.device.VerificadorEstados
import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class GalponesListViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<GalponRepository>()
    private val auth = mockk<AuthRepository>(relaxed = true)
    private val verificador = mockk<VerificadorEstados>(relaxed = true)

    private fun crearVm(): GalponesListViewModel {
        every { auth.sesionActual() } returns Datos.supervisor
        every { repo.observarGalpones() } returns flowOf(
            listOf(Datos.galpon(1, 25.0), Datos.galpon(2, 29.0), Datos.galpon(3, 33.0))
        )
        return GalponesListViewModel(repo, auth, verificador)
    }

    @Test
    fun `al iniciar sincroniza con el microservicio y cuenta estados`() {
        coEvery { repo.refrescarGalpones() } returns Result.success(Unit)
        val vm = crearVm()
        with(vm.state.value) {
            assertEquals(3, galpones.size)
            assertEquals(1, normales); assertEquals(1, advertencias); assertEquals(1, criticos)
            assertEquals("Ana Pérez", nombreUsuario)
            assertFalse(cargando); assertFalse(sincronizando)
            assertNull(error)
        }
        coVerify(exactly = 1) { repo.refrescarGalpones() }
        // Con la sincronizacion exitosa se revisan los cambios de estado para notificar
        verify { verificador.procesar(match { it.size == 3 }) }
    }

    @Test
    fun `sin conexion muestra aviso y conserva los datos de la cache`() {
        coEvery { repo.refrescarGalpones() } returns Result.failure(IOException())
        val vm = crearVm()
        assertEquals(GalponesListViewModel.MENSAJE_SIN_CONEXION, vm.state.value.error)
        assertEquals(3, vm.state.value.galpones.size)
        vm.errorMostrado()
        assertNull(vm.state.value.error)
    }

    @Test
    fun `refrescar manual y cerrar sesion`() {
        coEvery { repo.refrescarGalpones() } returns Result.success(Unit)
        val vm = crearVm()
        vm.refrescar()
        coVerify(exactly = 2) { repo.refrescarGalpones() }
        vm.cerrarSesion()
        verify { auth.cerrarSesion() }
    }
}
