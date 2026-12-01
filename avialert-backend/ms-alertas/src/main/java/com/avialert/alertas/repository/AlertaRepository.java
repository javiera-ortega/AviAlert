package com.avialert.alertas.repository;

import com.avialert.alertas.model.Alerta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    List<Alerta> findAllByOrderByFechaHoraDesc();
    List<Alerta> findByAtendidaOrderByFechaHoraDesc(boolean atendida);

    @Transactional
    void deleteByGalponId(Long galponId);
}
