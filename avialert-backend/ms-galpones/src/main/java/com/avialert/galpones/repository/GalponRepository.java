package com.avialert.galpones.repository;

import com.avialert.galpones.model.Galpon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Spring Data JPA genera el SQL (findAll, save, deleteById, ...). */
public interface GalponRepository extends JpaRepository<Galpon, Long> {
    List<Galpon> findAllByOrderByNombreAsc();
}
