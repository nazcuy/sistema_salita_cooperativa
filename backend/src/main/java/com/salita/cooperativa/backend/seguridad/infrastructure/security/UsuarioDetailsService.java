package com.salita.cooperativa.backend.seguridad.infrastructure.security;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) {

        Usuario usuario = usuarioRepository
                .findByNombreUsuarioIgnoreCase(nombreUsuario)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Usuario o contraseña incorrectos"
                ));

        if (!usuario.isActivo()) {
            throw new UsernameNotFoundException(
                    "Usuario o contraseña incorrectos"
            );
        }

        return new UsuarioPrincipal(usuario);
    }
}