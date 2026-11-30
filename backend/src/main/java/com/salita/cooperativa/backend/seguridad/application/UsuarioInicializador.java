package com.salita.cooperativa.backend.seguridad.application;

import com.salita.cooperativa.backend.seguridad.domain.RolGlobal;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class UsuarioInicializador implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(UsuarioInicializador.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public UsuarioInicializador(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            Environment environment
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {

        String nombreUsuario =
                environment.getProperty("app.bootstrap.admin.username");

        String email =
                environment.getProperty("app.bootstrap.admin.email");

        String password =
                environment.getProperty("app.bootstrap.admin.password");

        boolean hayUsuario = nombreUsuario != null
                && !nombreUsuario.isBlank();

        boolean hayPassword = password != null
                && !password.isBlank();

        boolean hayEmail = email != null
                && !email.isBlank();

        if (!hayUsuario && !hayPassword && !hayEmail) {
            log.info("No se configuraron credenciales para el administrador inicial.");
            return;
        }

        if (!hayUsuario || !hayPassword) {
            throw new IllegalStateException(
                    "Para crear el administrador inicial se requieren usuario y contraseña."
            );
        }

        if (nombreUsuario.trim().length() > 80) {
            throw new IllegalStateException(
                    "El nombre del administrador no puede superar los 80 caracteres."
            );
        }

        if (hayEmail && email.trim().length() > 254) {
            throw new IllegalStateException(
                    "El email del administrador no puede superar los 254 caracteres."
            );
        }

        if (password.length() < 12) {
            throw new IllegalStateException(
                    "La contraseña del administrador debe tener al menos 12 caracteres."
            );
        }

        if (usuarioRepository.count() > 0) {
            log.info("Ya existen usuarios. Se omite la creación del administrador inicial.");
            return;
        }

        Usuario administrador = new Usuario();

        administrador.setNombreUsuario(nombreUsuario.trim());
        administrador.setEmail(hayEmail ? email.trim() : null);
        administrador.setPasswordHash(passwordEncoder.encode(password));
        administrador.setActivo(true);
        administrador.setRoles(Set.of(RolGlobal.ADMINISTRADOR));

        usuarioRepository.saveAndFlush(administrador);

        log.info(
                "Se creó el administrador inicial '{}'.",
                administrador.getNombreUsuario()
        );
    }
}