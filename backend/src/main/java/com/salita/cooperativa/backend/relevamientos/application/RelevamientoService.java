package com.salita.cooperativa.backend.relevamientos.application;

import com.salita.cooperativa.backend.formularios.application.FormularioVersionService;
import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;

import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoAnularRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoCrearRequest;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoHistorialResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoResponse;
import com.salita.cooperativa.backend.relevamientos.application.dto.RelevamientoRevisionRequest;

import com.salita.cooperativa.backend.relevamientos.domain.EstadoRelevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.Relevamiento;
import com.salita.cooperativa.backend.relevamientos.domain.RelevamientoHistorialEstado;

import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoHistorialRepository;
import com.salita.cooperativa.backend.relevamientos.infrastructure.persistence.RelevamientoRepository;

import com.salita.cooperativa.backend.respuestas.application.RespuestaService;

import com.salita.cooperativa.backend.seguridad.application.AutorizacionService;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;

import com.salita.cooperativa.backend.visitas.domain.EstadoVisita;
import com.salita.cooperativa.backend.visitas.domain.Visita;
import com.salita.cooperativa.backend.visitas.infrastructure.persistence.VisitaRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class RelevamientoService {

    private final RelevamientoRepository relevamientoRepository;
    private final RelevamientoHistorialRepository historialRepository;

    private final VisitaRepository visitaRepository;
    private final HogarRepository hogarRepository;

    private final FormularioVersionRepository formularioVersionRepository;
    private final FormularioVersionService formularioVersionService;

    private final UsuarioRepository usuarioRepository;

    private final RespuestaService respuestaService;
    private final AutorizacionService autorizacionService;

    public RelevamientoService(
            RelevamientoRepository relevamientoRepository,
            RelevamientoHistorialRepository historialRepository,
            VisitaRepository visitaRepository,
            HogarRepository hogarRepository,
            FormularioVersionRepository formularioVersionRepository,
            FormularioVersionService formularioVersionService,
            UsuarioRepository usuarioRepository,
            RespuestaService respuestaService,
            AutorizacionService autorizacionService
    ) {
        this.relevamientoRepository = relevamientoRepository;
        this.historialRepository = historialRepository;
        this.visitaRepository = visitaRepository;
        this.hogarRepository = hogarRepository;
        this.formularioVersionRepository = formularioVersionRepository;
        this.formularioVersionService = formularioVersionService;
        this.usuarioRepository = usuarioRepository;
        this.respuestaService = respuestaService;
        this.autorizacionService = autorizacionService;
    }

    // =========================================================
    // CONSULTAS
    // =========================================================

    @Transactional(readOnly = true)
    public List<RelevamientoResponse> listar(
            Long visitaId,
            Long hogarId,
            EstadoRelevamiento estado,
            Long usuarioActorId
    ) {
        validarFiltroPositivo(visitaId, "El ID de la visita");
        validarFiltroPositivo(hogarId, "El ID del hogar");

        Long cuadrillaPermitida = autorizacionService
                .cuadrillaParaListarRelevamientos(usuarioActorId);

        return relevamientoRepository.buscar(visitaId, hogarId, estado)
                .stream()
                .filter(r -> cuadrillaPermitida == null
                        || cuadrillaPermitida.equals(r.getVisita().getCuadrilla().getId()))
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RelevamientoResponse obtenerPorId(Long id, Long usuarioActorId) {
        Relevamiento relevamiento = buscarRelevamiento(id);
        autorizacionService.exigirLecturaRelevamiento(
                usuarioActorId, relevamiento.getVisita().getCuadrilla().getId()
        );
        return convertirAResponse(relevamiento);
    }

    @Transactional(readOnly = true)
    public List<RelevamientoHistorialResponse> listarHistorial(
            Long relevamientoId,
            Long usuarioActorId
    ) {
        Relevamiento relevamiento = buscarRelevamiento(relevamientoId);
        autorizacionService.exigirLecturaRelevamiento(
                usuarioActorId, relevamiento.getVisita().getCuadrilla().getId()
        );

        return historialRepository
                .findByRelevamiento_IdOrderByFechaHoraAscIdAsc(relevamientoId)
                .stream()
                .map(this::convertirHistorial)
                .toList();
    }

    // =========================================================
    // CREAR RELEVAMIENTO
    // =========================================================

    public RelevamientoResponse crear(
            Long visitaId,
            RelevamientoCrearRequest request,
            Long usuarioActorId
    ) {
        Visita visita = visitaRepository.findById(visitaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró una visita con ese ID"
                ));

        autorizacionService.exigirAccesoCuadrilla(
                usuarioActorId, visita.getCuadrilla().getId()
        );

        if (visita.getEstado() != EstadoVisita.ABIERTA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden iniciar relevamientos desde una visita ABIERTA"
            );
        }

        Hogar hogar = hogarRepository.buscarActivoPorId(request.hogarId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró un hogar activo con ese ID"
                ));

        if (!hogar.getCasa().getId().equals(visita.getCasa().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El hogar seleccionado no pertenece a la casa registrada en la visita"
            );
        }

        FormularioVersion version = formularioVersionRepository.findById(
                        request.formularioVersionId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró una versión de formulario con ese ID"
                ));

        if (version.getEstado() != EstadoVersionFormulario.PUBLICADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El relevamiento requiere una versión de formulario PUBLICADA"
            );
        }

        if (!version.getFormulario().isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El formulario asociado a esa versión está inactivo"
            );
        }

        if (relevamientoRepository
                .existsByVisita_IdAndHogar_IdAndFormularioVersion_Id(
                        visitaId,
                        hogar.getId(),
                        version.getId()
                )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un relevamiento para ese hogar, visita y versión de formulario"
            );
        }

        Usuario usuario = buscarUsuarioActor(usuarioActorId);

        Relevamiento relevamiento = new Relevamiento();

        relevamiento.setVisita(visita);
        relevamiento.setCasa(visita.getCasa());
        relevamiento.setHogar(hogar);
        relevamiento.setFormularioVersion(version);
        relevamiento.setEstado(EstadoRelevamiento.BORRADOR);
        relevamiento.setFechaHoraInicio(OffsetDateTime.now());
        relevamiento.setRegistradoPor(usuario);
        relevamiento.setObservaciones(normalizar(request.observaciones()));

        try {
            Relevamiento guardado =
                    relevamientoRepository.saveAndFlush(relevamiento);

            registrarCambio(
                    guardado,
                    null,
                    EstadoRelevamiento.BORRADOR,
                    usuario,
                    "Creación del relevamiento"
            );

            return convertirAResponse(guardado);

        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se pudo crear el relevamiento porque ya existe una relación incompatible o duplicada"
            );
        }
    }

    // =========================================================
    // ENVIAR A REVISION
    // =========================================================

    public RelevamientoResponse enviarARevision(
            Long id,
            Long usuarioActorId
    ) {
        Relevamiento relevamiento = buscarRelevamiento(id);
        Usuario actor = buscarUsuarioActor(usuarioActorId);

        EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

        // Este método ya verifica las respuestas obligatorias
        // y cambia el estado a EN_REVISION.
        autorizacionService.exigirAccesoCuadrilla(
                usuarioActorId, relevamiento.getVisita().getCuadrilla().getId()
        );
        respuestaService.enviarARevision(id, usuarioActorId);

        Relevamiento actualizado = buscarRelevamiento(id);

        registrarCambio(
                actualizado,
                estadoAnterior,
                actualizado.getEstado(),
                actor,
                null
        );

        return convertirAResponse(actualizado);
    }

    // =========================================================
    // VALIDAR RELEVAMIENTO
    // =========================================================

    public RelevamientoResponse validar(
            Long id,
            RelevamientoRevisionRequest request,
            Long usuarioActorId
    ) {
        autorizacionService.exigirPermisoRevision(usuarioActorId);

        Relevamiento relevamiento = buscarRelevamiento(id);

        exigirEstado(
                relevamiento,
                EstadoRelevamiento.EN_REVISION,
                "Solo se pueden validar relevamientos en estado EN_REVISION"
        );

        Usuario revisor = buscarUsuarioActor(usuarioActorId);

        EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

        relevamiento.setEstado(EstadoRelevamiento.VALIDADO);
        relevamiento.setRevisadoPor(revisor);
        relevamiento.setFechaRevision(OffsetDateTime.now());

        relevamientoRepository.saveAndFlush(relevamiento);

        registrarCambio(
                relevamiento,
                estadoAnterior,
                EstadoRelevamiento.VALIDADO,
                revisor,
                normalizar(request.observaciones())
        );

        return convertirAResponse(relevamiento);
    }

    // =========================================================
    // RECHAZAR RELEVAMIENTO
    // =========================================================

    public RelevamientoResponse rechazar(
            Long id,
            RelevamientoRevisionRequest request,
            Long usuarioActorId
    ) {
        autorizacionService.exigirPermisoRevision(usuarioActorId);

        Relevamiento relevamiento = buscarRelevamiento(id);

        exigirEstado(
                relevamiento,
                EstadoRelevamiento.EN_REVISION,
                "Solo se pueden rechazar relevamientos en estado EN_REVISION"
        );

        String observaciones = normalizar(request.observaciones());

        if (observaciones == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar las observaciones o el motivo del rechazo"
            );
        }

        Usuario revisor = buscarUsuarioActor(usuarioActorId);

        EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

        relevamiento.setEstado(EstadoRelevamiento.RECHAZADO);
        relevamiento.setRevisadoPor(revisor);
        relevamiento.setFechaRevision(OffsetDateTime.now());

        relevamientoRepository.saveAndFlush(relevamiento);

        registrarCambio(
                relevamiento,
                estadoAnterior,
                EstadoRelevamiento.RECHAZADO,
                revisor,
                observaciones
        );

        return convertirAResponse(relevamiento);
    }

    // =========================================================
    // REABRIR PARA CORRECCION
    // =========================================================

    public RelevamientoResponse reabrirParaCorreccion(
            Long id,
            RelevamientoRevisionRequest request,
            Long usuarioActorId
    ) {
        autorizacionService.exigirPermisoRevision(usuarioActorId);

        Relevamiento relevamiento = buscarRelevamiento(id);

        exigirEstado(
                relevamiento,
                EstadoRelevamiento.RECHAZADO,
                "Solo se pueden reabrir relevamientos en estado RECHAZADO"
        );

        Usuario actor = buscarUsuarioActor(usuarioActorId);

        EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

        String observaciones = normalizar(
                request.observaciones()
        );

        relevamiento.setEstado(EstadoRelevamiento.BORRADOR);
        relevamiento.setFechaHoraFin(null);
        relevamiento.setRevisadoPor(null);
        relevamiento.setFechaRevision(null);

        relevamientoRepository.saveAndFlush(relevamiento);

        registrarCambio(
                relevamiento,
                estadoAnterior,
                EstadoRelevamiento.BORRADOR,
                actor,
                observaciones != null
                        ? "Reapertura para corrección: " + observaciones
                        : "Reapertura para corrección"
        );

        return convertirAResponse(relevamiento);
    }

    // =========================================================
    // ANULAR RELEVAMIENTO
    // =========================================================

    public RelevamientoResponse anular(
            Long id,
            RelevamientoAnularRequest request,
            Long usuarioActorId
    ) {
        autorizacionService.exigirAdministrador(usuarioActorId);

        Relevamiento relevamiento = buscarRelevamiento(id);

        if (relevamiento.getEstado() != EstadoRelevamiento.BORRADOR
                && relevamiento.getEstado() != EstadoRelevamiento.EN_REVISION) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden anular relevamientos en estado BORRADOR o EN_REVISION"
            );
        }

        Usuario actor = buscarUsuarioActor(usuarioActorId);

        EstadoRelevamiento estadoAnterior = relevamiento.getEstado();

        String motivo = request.motivo().trim();
        String observacionesActuales = relevamiento.getObservaciones();

        relevamiento.setObservaciones(
                observacionesActuales == null || observacionesActuales.isBlank()
                        ? "Anulación: " + motivo
                        : observacionesActuales.trim()
                            + System.lineSeparator()
                            + "Anulación: " + motivo
        );

        relevamiento.setEstado(EstadoRelevamiento.ANULADO);
        relevamiento.setFechaHoraFin(OffsetDateTime.now());

        relevamientoRepository.saveAndFlush(relevamiento);

        registrarCambio(
                relevamiento,
                estadoAnterior,
                EstadoRelevamiento.ANULADO,
                actor,
                motivo
        );

        return convertirAResponse(relevamiento);
    }

    // =========================================================
    // VALIDACIONES Y UTILIDADES
    // =========================================================

    private void exigirEstado(
            Relevamiento relevamiento,
            EstadoRelevamiento esperado,
            String mensaje
    ) {
        if (relevamiento.getEstado() != esperado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    mensaje
            );
        }
    }

    private Usuario buscarUsuarioActor(Long usuarioActorId) {
        if (usuarioActorId == null || usuarioActorId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "No se pudo identificar al usuario autenticado"
            );
        }

        return usuarioRepository.findById(usuarioActorId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El usuario autenticado no está disponible"
                ));
    }

    private void registrarCambio(
            Relevamiento relevamiento,
            EstadoRelevamiento estadoAnterior,
            EstadoRelevamiento estadoNuevo,
            Usuario actor,
            String observaciones
    ) {
        RelevamientoHistorialEstado evento =
                new RelevamientoHistorialEstado();

        evento.setRelevamiento(relevamiento);
        evento.setEstadoAnterior(estadoAnterior);
        evento.setEstadoNuevo(estadoNuevo);
        evento.setUsuario(actor);
        evento.setObservaciones(normalizar(observaciones));

        historialRepository.saveAndFlush(evento);
    }

    private Relevamiento buscarRelevamiento(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El ID del relevamiento debe ser positivo"
            );
        }

        return relevamientoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró un relevamiento con ese ID"
                ));
    }

    private RelevamientoResponse convertirAResponse(
            Relevamiento relevamiento
    ) {
        FormularioVersion version =
                relevamiento.getFormularioVersion();

        var formulario = version.getFormulario();

        Usuario registradoPor =
                relevamiento.getRegistradoPor();

        Usuario revisadoPor =
                relevamiento.getRevisadoPor();

        var detalleFormulario =
                formularioVersionService.obtenerDetalle(
                        formulario.getId(),
                        version.getId()
                );

        return new RelevamientoResponse(
                relevamiento.getId(),

                relevamiento.getVisita().getId(),
                relevamiento.getCasa().getId(),

                relevamiento.getHogar().getId(),
                relevamiento.getHogar().getCodigo(),

                formulario.getId(),
                formulario.getCodigo(),
                formulario.getNombre(),

                version.getId(),
                version.getNumeroVersion(),

                relevamiento.getFechaHoraInicio(),
                relevamiento.getFechaHoraFin(),

                relevamiento.getEstado(),

                registradoPor.getId(),
                registradoPor.getNombreUsuario(),

                revisadoPor != null ? revisadoPor.getId() : null,
                revisadoPor != null ? revisadoPor.getNombreUsuario() : null,

                relevamiento.getFechaRevision(),

                relevamiento.getObservaciones(),

                detalleFormulario
        );
    }

    private RelevamientoHistorialResponse convertirHistorial(
            RelevamientoHistorialEstado evento
    ) {
        Usuario actor = evento.getUsuario();

        return new RelevamientoHistorialResponse(
                evento.getId(),
                evento.getEstadoAnterior(),
                evento.getEstadoNuevo(),
                actor.getId(),
                actor.getNombreUsuario(),
                evento.getFechaHora(),
                evento.getObservaciones()
        );
    }

    private void validarFiltroPositivo(
            Long id,
            String nombre
    ) {
        if (id != null && id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    nombre + " debe ser positivo"
            );
        }
    }

    private String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}
