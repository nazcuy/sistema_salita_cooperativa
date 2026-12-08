package com.salita.cooperativa.backend.seguridad.infrastructure.persistence;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

  Optional<Usuario> findByNombreUsuarioIgnoreCase(String nombreUsuario);

  boolean existsByNombreUsuarioIgnoreCase(String nombreUsuario);

  boolean existsByEmailIgnoreCase(String email);
}
