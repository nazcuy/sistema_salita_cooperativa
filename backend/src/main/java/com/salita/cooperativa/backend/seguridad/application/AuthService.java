package com.salita.cooperativa.backend.seguridad.application;

import com.salita.cooperativa.backend.seguridad.application.dto.LoginRequest;
import com.salita.cooperativa.backend.seguridad.application.dto.LoginResponse;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.JwtService;
import com.salita.cooperativa.backend.seguridad.infrastructure.security.UsuarioPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;

@Service
@Transactional
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse iniciarSesion(LoginRequest request) {

        Usuario usuario = usuarioRepository
                .findByNombreUsuarioIgnoreCase(
                        request.nombreUsuario().trim()
                )
                .orElseThrow(this::credencialesInvalidas);

        if (!usuario.isActivo()
                || !passwordEncoder.matches(
                        request.password(),
                        usuario.getPasswordHash()
                )) {

            throw credencialesInvalidas();
        }

        usuario.setUltimoAcceso(OffsetDateTime.now());

        usuarioRepository.saveAndFlush(usuario);

        UsuarioPrincipal principal = new UsuarioPrincipal(usuario);

        String token = jwtService.generarToken(principal);

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getDuracionSegundos(),
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getRoles()
                        .stream()
                        .map(Enum::name)
                        .sorted()
                        .toList()
        );
    }

    private ResponseStatusException credencialesInvalidas() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Usuario o contraseña incorrectos"
        );
    }
}