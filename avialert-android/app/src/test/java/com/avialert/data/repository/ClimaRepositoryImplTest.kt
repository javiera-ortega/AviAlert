package com.avialert.data.repository

import com.avialert.data.remote.api.OpenMeteoApi
import com.avialert.data.remote.dto.ClimaActualDto
import com.avialert.data.remote.dto.ClimaResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ClimaRepositoryImplTest {

    private val api = mockk<OpenMeteoApi>()
    private val repo = ClimaRepositoryImpl(api)

    @Test
    fun `devuelve el clima actual cuando la API responde`() = runTest {
        coEvery { api.climaActual(-33.0, -71.0, any(), any()) } returns
            ClimaResponseDto(ClimaActualDto("2026-11-26T12:00", 27.0, 35.0, 8.0, 0))

        val clima = repo.climaActual(-33.0, -71.0).getOrThrow()

        assertEquals(27.0, clima.temperatura, 0.0)
        assertEquals("Despejado", clima.descripcion)
    }

    @Test
    fun `falla si la respuesta no trae datos actuales`() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns ClimaResponseDto(null)
        assertTrue(repo.climaActual(0.0, 0.0).isFailure)
    }

    @Test
    fun `falla sin conexion`() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } throws IOException()
        assertTrue(repo.climaActual(0.0, 0.0).isFailure)
    }
}
