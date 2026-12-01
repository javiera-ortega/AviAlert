package com.avialert.presentation.mas

import android.net.Uri
import com.avialert.device.ArchivoExportado
import com.avialert.device.ExportadorReporte
import com.avialert.domain.model.Medicion
import com.avialert.domain.repository.GalponRepository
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ReporteViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()
    private val repo = mockk<GalponRepository>()
    private val exportador = mockk<ExportadorReporte>()
    private val archivo = ArchivoExportado(mockk<Uri>(), "application/pdf", "reporte.pdf")

    @Before
    fun setUp() {
        coEvery { repo.refrescarGalpones() } returns Result.success(Unit)
        coEvery { repo.refrescarAlertas() } returns Result.success(Unit)
        every { repo.observarGalpones() } returns flowOf(listOf(Datos.galpon(1, 25.0), Datos.galpon(2, 33.0)))
        every { repo.observarAlertasActivas() } returns flowOf(listOf(Datos.alerta(1).copy(galponId = 2)))
        coEvery { repo.obtenerMediciones(1) } returns listOf(Medicion(1, 1, 25.0, 60.0, 10))
        coEvery { repo.obtenerMediciones(2) } returns emptyList()
    }

    @Test
    fun `al abrir genera el reporte con datos del microservicio`() {
        val vm = ReporteViewModel(repo, exportador)
        val reporte = vm.state.value.reporte!!
        assertFalse(vm.state.value.cargando)
        assertFalse(vm.state.value.sinConexion)
        assertEquals(2, reporte.totalGalpones)
        assertEquals(1, reporte.criticos)
        assertEquals(1, reporte.alertasActivas)
        coVerify { repo.obtenerMediciones(1) }
        coVerify { repo.obtenerMediciones(2) }
    }

    @Test
    fun `sin conexion igual genera el reporte con la cache`() {
        coEvery { repo.refrescarGalpones() } returns Result.failure(IOException())
        val vm = ReporteViewModel(repo, exportador)
        assertTrue(vm.state.value.sinConexion)
        assertNotNull(vm.state.value.reporte)
    }

    @Test
    fun `error al leer datos muestra mensaje`() {
        every { repo.observarGalpones() } returns flowOf()
        val vm = ReporteViewModel(repo, exportador)
        assertNull(vm.state.value.reporte)
        assertEquals("No se pudo generar el reporte", vm.state.value.mensaje)
        vm.mensajeMostrado()
        assertNull(vm.state.value.mensaje)
    }

    @Test
    fun `exportar pdf y csv deja el archivo listo para compartir`() {
        coEvery { exportador.exportarPdf(any()) } returns Result.success(archivo)
        coEvery { exportador.exportarCsv(any()) } returns Result.success(archivo.copy(mime = "text/csv"))
        val vm = ReporteViewModel(repo, exportador)

        vm.exportarPdf()
        assertEquals("application/pdf", vm.state.value.archivoParaCompartir?.mime)
        vm.archivoCompartido()
        assertNull(vm.state.value.archivoParaCompartir)

        vm.exportarCsv()
        assertEquals("text/csv", vm.state.value.archivoParaCompartir?.mime)
        assertFalse(vm.state.value.exportando)
    }

    @Test
    fun `error al exportar muestra mensaje`() {
        coEvery { exportador.exportarPdf(any()) } returns Result.failure(IOException())
        val vm = ReporteViewModel(repo, exportador)
        vm.exportarPdf()
        assertEquals("No se pudo crear el archivo", vm.state.value.mensaje)
        assertNull(vm.state.value.archivoParaCompartir)
    }

    @Test
    fun `sin reporte no exporta`() {
        every { repo.observarGalpones() } returns flowOf()
        val vm = ReporteViewModel(repo, exportador)
        vm.exportarCsv()
        coVerify(exactly = 0) { exportador.exportarCsv(any()) }
    }
}
