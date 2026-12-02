package com.salita.cooperativa.backend.cuadrillas.application;

import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteResponse;
import com.salita.cooperativa.backend.cuadrillas.domain.Integrante;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteCuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteRepository;
import com.salita.cooperativa.backend.seguridad.domain.RolGlobal;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional
public class IntegranteService {

    private final IntegranteRepository integranteRepository;
    private final IntegranteCuadrillaRepository integranteCuadrillaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public IntegranteService(
            IntegranteRepository integranteRepository,
            IntegranteCuadrillaRepository integranteCuadrillaRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.integranteRepository = integranteRepository;
        this.integranteCuadrillaRepository = integranteCuadrillaRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<IntegranteResponse> listarActivos() {
        return integranteRepository
                .findByActivoTrueOrderByApellidosAscNombresAsc()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IntegranteResponse obtener(Long id) {
        return convertirAResponse(buscarActivo(id));
    }

    public IntegranteResponse crear(IntegranteRequest request) {

        String nombreUsuario = request.nombreUsuario().trim();
        String email = normalizarOpcional(request.email());

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña no puede superar los 72 bytes en UTF-8"
            );
        }

        if (usuarioRepository.existsByNombreUsuarioIgnoreCase(nombreUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese nombre de usuario"
            );
        }

        if (email != null && usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una cuenta con ese correo electrónico"
            );
        }

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setEmail(email);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setActivo(true);

        Usuario usuarioGuardado = usuarioRepository.saveAndFlush(usuario);

        Integrante integrante = new Integrante();
        integrante.setUsuario(usuarioGuardado);
        integrante.setNombres(request.nombres().trim());
        integrante.setApellidos(request.apellidos().trim());
        integrante.setActivo(true);

        return convertirAResponse(
                integranteRepository.saveAndFlush(integrante)
        );
    }

    public IntegranteResponse desactivar(Long id) {

        Integrante integrante = buscarActivo(id);

        if (integranteCuadrillaRepository
                .existsByIntegrante_IdAndFechaHastaIsNull(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar un integrante que pertenece a una cuadrilla activa"
            );
        }

        Usuario usuario = integrante.getUsuario();

        if (usuario.getRoles().contains(RolGlobal.ADMINISTRADOR)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Una cuenta con rol de administrador no puede desactivarse desde la gestión de integrantes"
            );
        }

        integrante.setActivo(false);
        usuario.setActivo(false);

        usuarioRepository.saveAndFlush(usuario);

        return convertirAResponse(
                integranteRepository.saveAndFlush(integrante)
        );
    }

    private Integrante buscarActivo(Long id) {
        return integranteRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un integrante activo con ese ID"
                ));
    }

    private IntegranteResponse convertirAResponse(Integrante integrante) {

        Usuario usuario = integrante.getUsuario();

        return new IntegranteResponse(
                integrante.getId(),
                usuario.getId(),
                usuario.getNombreUsuario(),
                usuario.getEmail(),
                integrante.getNombres(),
                integrante.getApellidos(),
                integrante.isActivo(),
                integrante.getCreatedAt(),
                integrante.getUpdatedAt()
        );
    }

    private String normalizarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}