package com.avialert.galpones.repository;

import com.avialert.galpones.model.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MedicionRepository extends JpaRepository<Medicion, Long> {
    List<Medicion> findByGalponIdOrderByFechaHoraDesc(Long galponId);

    @Transactional
    void deleteByGalponId(Long galponId);
}
