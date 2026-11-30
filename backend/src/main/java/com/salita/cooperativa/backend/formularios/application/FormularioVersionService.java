package com.salita.cooperativa.backend.formularios.application;

import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionDetalleResponse;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioVersionResponse;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaOpcionResponse;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaResponse;
import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.Formulario;
import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.formularios.domain.Pregunta;
import com.salita.cooperativa.backend.formularios.domain.PreguntaOpcion;
import com.salita.cooperativa.backend.formularios.domain.TipoRespuesta;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.PreguntaOpcionRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.PreguntaRepository;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import com.salita.cooperativa.backend.seguridad.infrastructure.persistence.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class FormularioVersionService {

    private final FormularioRepository formularioRepository;
    private final FormularioVersionRepository versionRepository;
    private final PreguntaRepository preguntaRepository;
    private final PreguntaOpcionRepository opcionRepository;
    private final UsuarioRepository usuarioRepository;

    public FormularioVersionService(
            FormularioRepository formularioRepository,
            FormularioVersionRepository versionRepository,
            PreguntaRepository preguntaRepository,
            PreguntaOpcionRepository opcionRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.formularioRepository = formularioRepository;
        this.versionRepository = versionRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRepository = opcionRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<FormularioVersionResponse> listar(Long formularioId) {

        buscarFormularioActivo(formularioId);

        return versionRepository
                .findByFormulario_IdOrderByNumeroVersionDesc(formularioId)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public FormularioVersionResponse crear(
            Long formularioId,
            String instrucciones,
            Long usuarioId
    ) {

        // Bloquea el formulario mientras se calcula el siguiente número.
        Formulario formulario = formularioRepository
                .buscarActivoConBloqueo(formularioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un formulario activo con ese ID"
                ));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "El usuario autenticado no esta disponible"
                ));

        List<FormularioVersion> anteriores =
                versionRepository
                        .findByFormulario_IdOrderByNumeroVersionDesc(formularioId);

        FormularioVersion anterior =
                anteriores.isEmpty() ? null : anteriores.get(0);

        int siguienteNumero = anterior == null
                ? 1
                : anterior.getNumeroVersion() + 1;

        FormularioVersion nueva = new FormularioVersion();

        nueva.setFormulario(formulario);
        nueva.setNumeroVersion(siguienteNumero);
        nueva.setEstado(EstadoVersionFormulario.BORRADOR);
        nueva.setCreadaPor(usuario);

        String instruccionesIniciales = instrucciones;

        if (instruccionesIniciales == null && anterior != null) {
            instruccionesIniciales = anterior.getInstrucciones();
        }

        nueva.setInstrucciones(normalizarOpcional(instruccionesIniciales));

        FormularioVersion guardada =
                versionRepository.saveAndFlush(nueva);

        if (anterior != null) {
            copiarPreguntas(anterior, guardada);
        }

        return convertirAResponse(guardada);
    }

    @Transactional(readOnly = true)
    public FormularioVersionDetalleResponse obtenerDetalle(
            Long formularioId,
            Long versionId
    ) {

        FormularioVersion version = buscarVersion(formularioId, versionId);

        List<PreguntaResponse> preguntas =
                preguntaRepository
                        .findByFormularioVersion_IdOrderByOrdenAsc(versionId)
                        .stream()
                        .map(this::convertirPreguntaAResponse)
                        .toList();

        return new FormularioVersionDetalleResponse(
                version.getId(),
                version.getFormulario().getId(),
                version.getNumeroVersion(),
                version.getInstrucciones(),
                version.getEstado(),
                version.getFechaPublicacion(),
                version.getCreadaPor().getId(),
                version.getCreadaPor().getNombreUsuario(),
                preguntas,
                version.getCreatedAt(),
                version.getUpdatedAt()
        );
    }

    public FormularioVersionResponse actualizarInstrucciones(
            Long formularioId,
            Long versionId,
            String instrucciones
    ) {

        FormularioVersion version = buscarBorrador(formularioId, versionId);

        version.setInstrucciones(normalizarOpcional(instrucciones));

        return convertirAResponse(
                versionRepository.saveAndFlush(version)
        );
    }

    public FormularioVersionResponse publicar(
            Long formularioId,
            Long versionId
    ) {

        FormularioVersion version = buscarBorrador(formularioId, versionId);

        List<Pregunta> preguntas =
                preguntaRepository
                        .findByFormularioVersion_IdOrderByOrdenAsc(versionId);

        if (preguntas.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede publicar un formulario sin preguntas"
            );
        }

        for (Pregunta pregunta : preguntas) {

            boolean esSeleccion =
                    pregunta.getTipoRespuesta() == TipoRespuesta.SELECCION_UNICA
                    || pregunta.getTipoRespuesta() == TipoRespuesta.SELECCION_MULTIPLE;

            if (esSeleccion
                    && opcionRepository
                    .findByPregunta_IdOrderByOrdenAsc(pregunta.getId())
                    .isEmpty()) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La pregunta '" + pregunta.getCodigo()
                                + "' necesita al menos una opcion"
                );
            }
        }

        version.setEstado(EstadoVersionFormulario.PUBLICADA);
        version.setFechaPublicacion(OffsetDateTime.now());

        return convertirAResponse(
                versionRepository.saveAndFlush(version)
        );
    }

    public FormularioVersionResponse retirar(
            Long formularioId,
            Long versionId
    ) {

        FormularioVersion version = buscarVersion(formularioId, versionId);

        if (version.getEstado() != EstadoVersionFormulario.PUBLICADA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden retirar versiones publicadas"
            );
        }

        version.setEstado(EstadoVersionFormulario.RETIRADA);

        return convertirAResponse(
                versionRepository.saveAndFlush(version)
        );
    }

    private void copiarPreguntas(
            FormularioVersion anterior,
            FormularioVersion nueva
    ) {

        List<Pregunta> preguntasAnteriores =
                preguntaRepository
                        .findByFormularioVersion_IdOrderByOrdenAsc(anterior.getId());

        for (Pregunta anteriorPregunta : preguntasAnteriores) {

            Pregunta nuevaPregunta = new Pregunta();

            nuevaPregunta.setFormularioVersion(nueva);
            nuevaPregunta.setCodigo(anteriorPregunta.getCodigo());
            nuevaPregunta.setEnunciado(anteriorPregunta.getEnunciado());
            nuevaPregunta.setTextoAyuda(anteriorPregunta.getTextoAyuda());
            nuevaPregunta.setTipoRespuesta(anteriorPregunta.getTipoRespuesta());
            nuevaPregunta.setAlcance(anteriorPregunta.getAlcance());
            nuevaPregunta.setOrden(anteriorPregunta.getOrden());
            nuevaPregunta.setObligatoria(anteriorPregunta.isObligatoria());

            Pregunta preguntaGuardada =
                    preguntaRepository.saveAndFlush(nuevaPregunta);

            List<PreguntaOpcion> opcionesAnteriores =
                    opcionRepository
                            .findByPregunta_IdOrderByOrdenAsc(anteriorPregunta.getId());

            for (PreguntaOpcion anteriorOpcion : opcionesAnteriores) {

                PreguntaOpcion nuevaOpcion = new PreguntaOpcion();

                nuevaOpcion.setPregunta(preguntaGuardada);
                nuevaOpcion.setCodigo(anteriorOpcion.getCodigo());
                nuevaOpcion.setEtiqueta(anteriorOpcion.getEtiqueta());
                nuevaOpcion.setOrden(anteriorOpcion.getOrden());

                opcionRepository.save(nuevaOpcion);
            }
        }

        opcionRepository.flush();
    }

    private FormularioVersion buscarVersion(
            Long formularioId,
            Long versionId
    ) {

        buscarFormularioActivo(formularioId);

        return versionRepository
                .findByIdAndFormulario_Id(versionId, formularioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro esa version dentro del formulario"
                ));
    }

    private FormularioVersion buscarBorrador(
            Long formularioId,
            Long versionId
    ) {

        FormularioVersion version = buscarVersion(formularioId, versionId);

        if (version.getEstado() != EstadoVersionFormulario.BORRADOR) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo se pueden modificar versiones en estado BORRADOR"
            );
        }

        return version;
    }

    private Formulario buscarFormularioActivo(Long id) {

        return formularioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un formulario activo con ese ID"
                ));
    }

    private FormularioVersionResponse convertirAResponse(
            FormularioVersion version
    ) {

        return new FormularioVersionResponse(
                version.getId(),
                version.getFormulario().getId(),
                version.getNumeroVersion(),
                version.getInstrucciones(),
                version.getEstado(),
                version.getFechaPublicacion(),
                version.getCreadaPor().getId(),
                version.getCreadaPor().getNombreUsuario(),
                version.getCreatedAt(),
                version.getUpdatedAt()
        );
    }

    private PreguntaResponse convertirPreguntaAResponse(Pregunta pregunta) {

        List<PreguntaOpcionResponse> opciones =
                opcionRepository
                        .findByPregunta_IdOrderByOrdenAsc(pregunta.getId())
                        .stream()
                        .map(opcion -> new PreguntaOpcionResponse(
                                opcion.getId(),
                                pregunta.getId(),
                                opcion.getCodigo(),
                                opcion.getEtiqueta(),
                                opcion.getOrden(),
                                opcion.getCreatedAt()
                        ))
                        .toList();

        return new PreguntaResponse(
                pregunta.getId(),
                pregunta.getFormularioVersion().getId(),
                pregunta.getCodigo(),
                pregunta.getEnunciado(),
                pregunta.getTextoAyuda(),
                pregunta.getTipoRespuesta(),
                pregunta.getAlcance(),
                pregunta.getOrden(),
                pregunta.isObligatoria(),
                opciones,
                pregunta.getCreatedAt(),
                pregunta.getUpdatedAt()
        );
    }

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}