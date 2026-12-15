package com.avialert.presentation.alertas

import com.avialert.domain.repository.AuthRepository
import com.avialert.domain.repository.GalponRepository
import com.avialert.util.Datos
import com.avialert.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class AlertasViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<GalponRepository>(relaxed = true)
    private val auth = mockk<AuthRepository>()

    @Before
    fun setUp() {
        every { repo.observarAlertasActivas() } returns flowOf(listOf(Datos.alerta(1)))
        coEvery { repo.refrescarAlertas() } returns Result.success(Unit)
        every { auth.sesionActual() } returns Datos.supervisor
    }

    @Test
    fun `operario no puede atender alertas`() {
        every { auth.sesionActual() } returns Datos.operario
        val vm = AlertasViewModel(repo, auth)
        assertEquals(false, vm.state.value.rol.puedeAtenderAlertas)
        vm.abrirConfirmacion(Datos.alerta(1))
        vm.onObservacionChange("Se encendieron los ventiladores")
        vm.confirmarAccion()
        coVerify(exactly = 0) { repo.confirmarAlerta(any(), any()) }
        assertEquals("Tu rol no puede atender alertas", vm.state.value.mensaje)
    }

    @Test
    fun `al iniciar muestra alertas y sincroniza con ms-alertas`() {
        val vm = AlertasViewModel(repo, auth)
        assertEquals(1, vm.state.value.alertas.size)
        coVerify { repo.refrescarAlertas() }
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `sin conexion avisa`() {
        coEvery { repo.refrescarAlertas() } returns Result.failure(IOException())
        val vm = AlertasViewModel(repo, auth)
        assertNotNull(vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `observacion corta no se envia`() {
        val vm = AlertasViewModel(repo, auth)
        vm.abrirConfirmacion(Datos.alerta(1))
        vm.onObservacionChange("corta")
        vm.confirmarAccion()
        assertNotNull(vm.state.value.observacionError)
        coVerify(exactly = 0) { repo.confirmarAlerta(any(), any()) }
    }

    @Test
    fun `confirmar alerta valida hace PUT y cierra el dialogo`() {
        val vm = AlertasViewModel(repo, auth)
        vm.abrirConfirmacion(Datos.alerta(1))
        vm.onObservacionChange("Se activaron los nebulizadores")
        vm.confirmarAccion()
        coVerify { repo.confirmarAlerta(1, "Se activaron los nebulizadores") }
        assertNull(vm.state.value.alertaEnConfirmacion)
        assertEquals("Acción confirmada en Galpón 1", vm.state.value.mensaje)
    }

    @Test
    fun `error al confirmar mantiene el dialogo abierto`() {
        coEvery { repo.confirmarAlerta(any(), any()) } throws IOException()
        val vm = AlertasViewModel(repo, auth)
        vm.abrirConfirmacion(Datos.alerta(1))
        vm.onObservacionChange("Se activaron los nebulizadores")
        vm.confirmarAccion()
        assertNotNull(vm.state.value.alertaEnConfirmacion)
        assertNotNull(vm.state.value.mensaje)
    }

    @Test
    fun `confirmar sin alerta abierta no hace nada y cerrar dialogo`() {
        val vm = AlertasViewModel(repo, auth)
        vm.confirmarAccion()
        vm.abrirConfirmacion(Datos.alerta(1))
        vm.cerrarConfirmacion()
        assertNull(vm.state.value.alertaEnConfirmacion)
        coVerify(exactly = 0) { repo.confirmarAlerta(any(), any()) }
    }
}
