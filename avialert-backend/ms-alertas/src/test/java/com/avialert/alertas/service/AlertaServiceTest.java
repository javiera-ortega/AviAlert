package com.avialert.alertas.service;

import com.avialert.alertas.dto.AlertaRequest;
import com.avialert.alertas.exception.RecursoNoEncontradoException;
import com.avialert.alertas.model.Alerta;
import com.avialert.alertas.repository.AlertaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertaServiceTest {

    @Mock AlertaRepository repo;
    @InjectMocks AlertaService service;

    private Alerta alertaActiva() {
        Alerta a = new Alerta();
        a.setId(1L);
        a.setGalponId(5L);
        a.setGalponNombre("Galpón 5");
        a.setSeveridad("CRITICO");
        a.setMensaje("Temperatura crítica");
        return a;
    }

    @Test
    void crearQuedaActivaYUsaFechaActualSiNoViene() {
        when(repo.save(any(Alerta.class))).thenAnswer(inv -> inv.getArgument(0));

        Alerta a = service.crear(new AlertaRequest(5L, "Galpón 5", "ADVERTENCIA", "Temp elevada", null));

        assertFalse(a.isAtendida());
        assertTrue(a.getFechaHora() > 0);
        assertEquals("ADVERTENCIA", a.getSeveridad());
    }

    @Test
    void atenderMarcaAtendidaYGuardaObservacion() {
        Alerta a = alertaActiva();
        when(repo.findById(1L)).thenReturn(Optional.of(a));
        when(repo.save(a)).thenReturn(a);

        Alerta resultado = service.atender(1L, "  Se encendieron ventiladores  ");

        assertTrue(resultado.isAtendida());
        assertEquals("Se encendieron ventiladores", resultado.getObservacion());
    }

    @Test
    void noSePuedeAtenderDosVeces() {
        Alerta a = alertaActiva();
        a.setAtendida(true);
        when(repo.findById(1L)).thenReturn(Optional.of(a));

        assertThrows(IllegalStateException.class, () -> service.atender(1L, "Otra observación"));
        verify(repo, never()).save(any());
    }

    @Test
    void listarFiltraPorEstado() {
        when(repo.findByAtendidaOrderByFechaHoraDesc(false)).thenReturn(List.of(alertaActiva()));

        assertEquals(1, service.listar(false).size());
        verify(repo, never()).findAllByOrderByFechaHoraDesc();
    }

    @Test
    void alertaInexistenteLanza404() {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.eliminar(99L));
    }
}
