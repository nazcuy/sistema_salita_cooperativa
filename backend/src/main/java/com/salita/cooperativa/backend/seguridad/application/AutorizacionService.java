package com.salita.cooperativa.backend.seguridad.application;

import com.salita.cooperativa.backend.cuadrillas.domain.Integrante;
import com.salita.cooperativa.backend.cuadrillas.domain.IntegranteCuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteCuadrillaRepository;
import com.salita.cooperativa.backend.seguridad.domain.RolGlobal;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
public class AutorizacionService {

    private final UsuarioRepository usuarioRepository;
    private final IntegranteCuadrillaRepository integranteCuadrillaRepository;
    private final CuadrillaRepository cuadrillaRepository;

    public AutorizacionService(
            UsuarioRepository usuarioRepository,
            IntegranteCuadrillaRepository integranteCuadrillaRepository,
            CuadrillaRepository cuadrillaRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.integranteCuadrillaRepository = integranteCuadrillaRepository;
        this.cuadrillaRepository = cuadrillaRepository;
    }

    public boolean esAdministrador(Long usuarioId) {
        return buscarUsuarioActivo(usuarioId).getRoles().contains(RolGlobal.ADMINISTRADOR);
    }

    public boolean esRevisor(Long usuarioId) {
        return buscarUsuarioActivo(usuarioId).getRoles().contains(RolGlobal.REVISOR);
    }

    public boolean puedeConsultarTodosLosRelevamientos(Long usuarioId) {
        Usuario usuario = buscarUsuarioActivo(usuarioId);
        return usuario.getRoles().contains(RolGlobal.ADMINISTRADOR)
                || usuario.getRoles().contains(RolGlobal.REVISOR);
    }

    /**
     * Devuelve la cuadrilla vigente del usuario operativo.
     * Devuelve null para ADMINISTRADOR y REVISOR, que tienen lectura global
     * de relevamientos. Para visitas, el revisor no obtiene acceso global.
     */
    public Long cuadrillaParaListarRelevamientos(Long usuarioId) {
        if (puedeConsultarTodosLosRelevamientos(usuarioId)) {
            return null;
        }
        return exigirCuadrillaOperativa(usuarioId);
    }

    public Long exigirCuadrillaOperativa(Long usuarioId) {
        Usuario usuario = buscarUsuarioActivo(usuarioId);

        IntegranteCuadrilla membresia = integranteCuadrillaRepository
                .findByIntegrante_Usuario_IdAndFechaHastaIsNull(usuarioId)
                .orElseThrow(() -> prohibido(
                        "El usuario no tiene una pertenencia vigente a una cuadrilla"
                ));

        if (membresia.getFechaDesde() == null
                || membresia.getFechaDesde().isAfter(LocalDate.now())) {
            throw prohibido("La pertenencia del usuario a la cuadrilla todavía no comenzó");
        }

        Integrante integrante = membresia.getIntegrante();
        if (!integrante.isActivo() || !usuario.isActivo()) {
            throw prohibido("El integrante o su usuario se encuentran inactivos");
        }

        Long cuadrillaId = membresia.getCuadrilla().getId();
        if (cuadrillaRepository.findByIdAndActivaTrue(cuadrillaId).isEmpty()) {
            throw prohibido("La cuadrilla del usuario se encuentra inactiva");
        }

        return cuadrillaId;
    }

    public void exigirAccesoCuadrilla(Long usuarioId, Long cuadrillaId) {
        if (esAdministrador(usuarioId)) {
            return;
        }

        Long cuadrillaUsuario = exigirCuadrillaOperativa(usuarioId);
        if (!cuadrillaUsuario.equals(cuadrillaId)) {
            throw prohibido("El usuario no tiene acceso a los recursos de esa cuadrilla");
        }
    }

    public void exigirLecturaRelevamiento(Long usuarioId, Long cuadrillaId) {
        if (puedeConsultarTodosLosRelevamientos(usuarioId)) {
            return;
        }
        exigirAccesoCuadrilla(usuarioId, cuadrillaId);
    }

    public void exigirPermisoRevision(Long usuarioId) {
        Usuario usuario = buscarUsuarioActivo(usuarioId);
        if (!usuario.getRoles().contains(RolGlobal.ADMINISTRADOR)
                && !usuario.getRoles().contains(RolGlobal.REVISOR)) {
            throw prohibido("La operación requiere el rol global REVISOR o ADMINISTRADOR");
        }
    }

    public void exigirAdministrador(Long usuarioId) {
        if (!esAdministrador(usuarioId)) {
            throw prohibido("La operación requiere el rol global ADMINISTRADOR");
        }
    }

    private Usuario buscarUsuarioActivo(Long usuarioId) {
        if (usuarioId == null || usuarioId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario autenticado"
            );
        }

        return usuarioRepository.findById(usuarioId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El usuario autenticado no está disponible"
                ));
    }

    private ResponseStatusException prohibido(String mensaje) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, mensaje);
    }
}
