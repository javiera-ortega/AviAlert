package com.avialert.usuarios.repository;

import com.avialert.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Usuario> findByTokenSesion(String tokenSesion);
    List<Usuario> findAllByOrderByNombreAsc();
    long countByRolId(Long rolId);
}
