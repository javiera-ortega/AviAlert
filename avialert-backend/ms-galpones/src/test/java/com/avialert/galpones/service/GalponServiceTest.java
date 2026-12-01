package com.avialert.galpones.service;

import com.avialert.galpones.client.AlertasClient;
import com.avialert.galpones.dto.AlertaRequest;
import com.avialert.galpones.dto.GalponRequest;
import com.avialert.galpones.dto.MedicionRequest;
import com.avialert.galpones.exception.RecursoNoEncontradoException;
import com.avialert.galpones.model.EstadoGalpon;
import com.avialert.galpones.model.Galpon;
import com.avialert.galpones.model.Medicion;
import com.avialert.galpones.repository.GalponRepository;
import com.avialert.galpones.repository.MedicionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas unitarias del servicio: los repositorios y el cliente HTTP se reemplazan por mocks. */
@ExtendWith(MockitoExtension.class)
class GalponServiceTest {

    @Mock GalponRepository galpones;
    @Mock MedicionRepository mediciones;
    @Mock AlertasClient alertasClient;
    @InjectMocks GalponService service;

    private Galpon galpon;

    @BeforeEach
    void setUp() {
        galpon = new Galpon();
        galpon.setId(1L);
        galpon.setNombre("Galpón 1");
        galpon.setGranja("Granja");
        galpon.setTemperatura(25);
        galpon.setHumedad(60);
        galpon.setEstado(EstadoGalpon.NORMAL);
    }

    @Test
    void estadoSeDerivaDeLaTemperatura() {
        assertEquals(EstadoGalpon.NORMAL, EstadoGalpon.desdeTemperatura(27.9));
        assertEquals(EstadoGalpon.ADVERTENCIA, EstadoGalpon.desdeTemperatura(28.0));
        assertEquals(EstadoGalpon.CRITICO, EstadoGalpon.desdeTemperatura(32.0));
    }

    @Test
    void crearConTemperaturaCriticaGuardaMedicionYGeneraAlerta() {
        when(galpones.save(any(Galpon.class))).thenAnswer(inv -> {
            Galpon g = inv.getArgument(0);
            g.setId(10L);
            return g;
        });

        Galpon creado = service.crear(new GalponRequest(" Nuevo ", "Granja", 33.0, 70.0, null, null, null, null));

        assertEquals(10L, creado.getId());
        assertEquals("Nuevo", creado.getNombre());
        assertEquals(EstadoGalpon.CRITICO, creado.getEstado());
        verify(mediciones).save(any(Medicion.class));
        ArgumentCaptor<AlertaRequest> captor = ArgumentCaptor.forClass(AlertaRequest.class);
        verify(alertasClient).crearAlerta(captor.capture());
        assertEquals("CRITICO", captor.getValue().severidad());
        assertEquals(10L, captor.getValue().galponId());
    }

    @Test
    void crearConTemperaturaNormalNoGeneraAlerta() {
        when(galpones.save(any(Galpon.class))).thenAnswer(inv -> inv.getArgument(0));

        service.crear(new GalponRequest("Nuevo", "Granja", 22.0, 60.0, null, null, null, null));

        verify(alertasClient, never()).crearAlerta(any());
    }

    @Test
    void registrarMedicionActualizaEstadoDelGalpon() {
        when(galpones.findById(1L)).thenReturn(Optional.of(galpon));
        when(mediciones.save(any(Medicion.class))).thenAnswer(inv -> inv.getArgument(0));

        Medicion m = service.registrarMedicion(1L, new MedicionRequest(29.5, 65.0));

        assertEquals(29.5, m.getTemperatura());
        assertEquals(EstadoGalpon.ADVERTENCIA, galpon.getEstado());
        assertEquals(29.5, galpon.getTemperatura());
        verify(galpones).save(galpon);
        verify(alertasClient).crearAlerta(any());
    }

    @Test
    void obtenerGalponInexistenteLanza404() {
        when(galpones.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RecursoNoEncontradoException.class, () -> service.obtener(99L));
    }

    @Test
    void actualizarNoCambiaLaTemperatura() {
        when(galpones.findById(1L)).thenReturn(Optional.of(galpon));
        when(galpones.save(any(Galpon.class))).thenAnswer(inv -> inv.getArgument(0));

        Galpon actualizado = service.actualizar(1L, new GalponRequest("Editado", "Otra granja", 40.0, 10.0, null, -33.0, -71.0, "Calle Falsa 123, Melipilla"));

        assertEquals("Editado", actualizado.getNombre());
        assertEquals(25, actualizado.getTemperatura());
        assertEquals(-33.0, actualizado.getLatitud());
        assertEquals("Calle Falsa 123, Melipilla", actualizado.getDireccion());
    }

    @Test
    void eliminarBorraMedicionesYAvisaAAlertas() {
        when(galpones.findById(1L)).thenReturn(Optional.of(galpon));

        service.eliminar(1L);

        verify(mediciones).deleteByGalponId(1L);
        verify(galpones).delete(galpon);
        verify(alertasClient).eliminarAlertasDeGalpon(1L);
    }
}
