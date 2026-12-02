package com.salita.cooperativa.backend.cuadrillas.application;

import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteCuadrillaRequest;
import com.salita.cooperativa.backend.cuadrillas.application.dto.IntegranteCuadrillaResponse;
import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.cuadrillas.domain.Integrante;
import com.salita.cooperativa.backend.cuadrillas.domain.IntegranteCuadrilla;
import com.salita.cooperativa.backend.cuadrillas.domain.RolIntegranteCuadrilla;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.CuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteCuadrillaRepository;
import com.salita.cooperativa.backend.cuadrillas.infrastructure.persistence.IntegranteRepository;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class IntegranteCuadrillaService {

    private final IntegranteCuadrillaRepository relacionRepository;
    private final CuadrillaRepository cuadrillaRepository;
    private final IntegranteRepository integranteRepository;
    private final UsuarioRepository usuarioRepository;

    public IntegranteCuadrillaService(
            IntegranteCuadrillaRepository relacionRepository,
            CuadrillaRepository cuadrillaRepository,
            IntegranteRepository integranteRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.relacionRepository = relacionRepository;
        this.cuadrillaRepository = cuadrillaRepository;
        this.integranteRepository = integranteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<IntegranteCuadrillaResponse> listar(
            Long cuadrillaId,
            boolean soloVigentes
    ) {

        buscarCuadrillaActiva(cuadrillaId);

        List<IntegranteCuadrilla> relaciones = soloVigentes
                ? relacionRepository
                    .findByCuadrilla_IdAndFechaHastaIsNullOrderByPosicionAsc(cuadrillaId)
                : relacionRepository
                    .findByCuadrilla_IdOrderByFechaDesdeDescPosicionAsc(cuadrillaId);

        return relaciones.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public IntegranteCuadrillaResponse asignar(
            Long cuadrillaId,
            IntegranteCuadrillaRequest request,
            Long usuarioActorId
    ) {

        Cuadrilla cuadrilla = buscarCuadrillaActiva(cuadrillaId);
        Integrante integrante = integranteRepository
                .findByIdAndActivoTrue(request.integranteId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un integrante activo con ese ID"
                ));

        Usuario usuarioActor = usuarioRepository.findById(usuarioActorId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El usuario autenticado no esta disponible"
                ));

        validarRolYPosicion(request.rol(), request.posicion());

        if (request.fechaDesde() != null
                && request.fechaDesde().isAfter(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de inicio no puede ser futura"
            );
        }

        if (relacionRepository
                .findByIntegrante_IdAndFechaHastaIsNull(integrante.getId())
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El integrante ya pertenece a una cuadrilla activa. Primero debe finalizar su asignacion anterior."
            );
        }

        if (relacionRepository
                .findByCuadrilla_IdAndPosicionAndFechaHastaIsNull(
                        cuadrillaId,
                        request.posicion()
                ).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La posicion solicitada ya esta ocupada en esa cuadrilla"
            );
        }

        IntegranteCuadrilla relacion = new IntegranteCuadrilla();

        relacion.setCuadrilla(cuadrilla);
        relacion.setIntegrante(integrante);
        relacion.setRol(request.rol());
        relacion.setPosicion(request.posicion());
        relacion.setFechaDesde(
                request.fechaDesde() != null
                        ? request.fechaDesde()
                        : LocalDate.now()
        );
        relacion.setAsignadoPor(usuarioActor);

        return convertirAResponse(
                relacionRepository.saveAndFlush(relacion)
        );
    }

    public IntegranteCuadrillaResponse finalizar(
            Long cuadrillaId,
            Long relacionId
    ) {

        buscarCuadrillaActiva(cuadrillaId);

        IntegranteCuadrilla relacion = relacionRepository
                .findByIdAndCuadrilla_IdAndFechaHastaIsNull(
                        relacionId,
                        cuadrillaId
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una asignacion vigente con ese ID"
                ));

        LocalDate hoy = LocalDate.now();

        if (relacion.getFechaDesde().isAfter(hoy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede finalizar una asignacion que todavia no comenzo"
            );
        }

        relacion.setFechaHasta(hoy);

        return convertirAResponse(
                relacionRepository.saveAndFlush(relacion)
        );
    }

    private void validarRolYPosicion(
            RolIntegranteCuadrilla rol,
            Short posicion
    ) {

        boolean valido = rol == RolIntegranteCuadrilla.RESPONSABLE
                ? posicion == 0
                : posicion >= 1 && posicion <= 3;

        if (!valido) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El responsable debe ocupar la posicion 0 y los aprendices las posiciones 1, 2 o 3"
            );
        }
    }

    private Cuadrilla buscarCuadrillaActiva(Long id) {
        return cuadrillaRepository.findByIdAndActivaTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una cuadrilla activa con ese ID"
                ));
    }

    private IntegranteCuadrillaResponse convertirAResponse(
            IntegranteCuadrilla relacion
    ) {

        Cuadrilla cuadrilla = relacion.getCuadrilla();
        Integrante integrante = relacion.getIntegrante();
        Usuario usuario = integrante.getUsuario();
        Usuario asignadoPor = relacion.getAsignadoPor();

        return new IntegranteCuadrillaResponse(
                relacion.getId(),
                cuadrilla.getId(),
                cuadrilla.getCodigo(),
                cuadrilla.getNombre(),
                integrante.getId(),
                usuario.getId(),
                usuario.getNombreUsuario(),
                integrante.getNombres(),
                integrante.getApellidos(),
                relacion.getRol(),
                relacion.getPosicion(),
                relacion.getFechaDesde(),
                relacion.getFechaHasta(),
                asignadoPor.getId(),
                asignadoPor.getNombreUsuario(),
                relacion.isVigente()
        );
    }
}