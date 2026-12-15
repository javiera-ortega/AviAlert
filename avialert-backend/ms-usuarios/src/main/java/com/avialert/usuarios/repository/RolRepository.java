package com.avialert.usuarios.repository;

import com.avialert.usuarios.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Rol> findAllByOrderByIdAsc();
}
