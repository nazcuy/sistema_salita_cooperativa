package com.salita.cooperativa.backend.formularios.application;

import com.salita.cooperativa.backend.formularios.application.dto.PreguntaOpcionRequest;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaOpcionResponse;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaRequest;
import com.salita.cooperativa.backend.formularios.application.dto.PreguntaResponse;
import com.salita.cooperativa.backend.formularios.domain.EstadoVersionFormulario;
import com.salita.cooperativa.backend.formularios.domain.FormularioVersion;
import com.salita.cooperativa.backend.formularios.domain.Pregunta;
import com.salita.cooperativa.backend.formularios.domain.PreguntaOpcion;
import com.salita.cooperativa.backend.formularios.domain.TipoRespuesta;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioVersionRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.PreguntaOpcionRepository;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.PreguntaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class PreguntaService {

    private final FormularioRepository formularioRepository;
    private final FormularioVersionRepository versionRepository;
    private final PreguntaRepository preguntaRepository;
    private final PreguntaOpcionRepository opcionRepository;

    public PreguntaService(
            FormularioRepository formularioRepository,
            FormularioVersionRepository versionRepository,
            PreguntaRepository preguntaRepository,
            PreguntaOpcionRepository opcionRepository
    ) {
        this.formularioRepository = formularioRepository;
        this.versionRepository = versionRepository;
        this.preguntaRepository = preguntaRepository;
        this.opcionRepository = opcionRepository;
    }

    @Transactional(readOnly = true)
    public List<PreguntaResponse> listar(
            Long formularioId,
            Long versionId
    ) {

        buscarVersion(formularioId, versionId);

        return preguntaRepository
                .findByFormularioVersion_IdOrderByOrdenAsc(versionId)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public PreguntaResponse crear(
            Long formularioId,
            Long versionId,
            PreguntaRequest request
    ) {

        FormularioVersion version = buscarBorrador(formularioId, versionId);

        String codigo = normalizarCodigo(request.codigo());

        List<Pregunta> existentes =
                preguntaRepository
                        .findByFormularioVersion_IdOrderByOrdenAsc(versionId);

        validarCodigoDisponible(existentes, codigo, null);
        validarOrdenDisponible(existentes, request.orden(), null);

        Pregunta pregunta = new Pregunta();

        aplicarRequest(pregunta, request, codigo);
        pregunta.setFormularioVersion(version);

        return convertirAResponse(
                preguntaRepository.saveAndFlush(pregunta)
        );
    }

    public PreguntaResponse actualizar(
            Long formularioId,
            Long versionId,
            Long preguntaId,
            PreguntaRequest request
    ) {

        buscarBorrador(formularioId, versionId);

        Pregunta pregunta = buscarPregunta(versionId, preguntaId);

        String codigo = normalizarCodigo(request.codigo());

        List<Pregunta> existentes =
                preguntaRepository
                        .findByFormularioVersion_IdOrderByOrdenAsc(versionId);

        validarCodigoDisponible(existentes, codigo, preguntaId);
        validarOrdenDisponible(existentes, request.orden(), preguntaId);

        boolean tieneOpciones =
                !opcionRepository
                        .findByPregunta_IdOrderByOrdenAsc(preguntaId)
                        .isEmpty();

        boolean nuevoTipoEsSeleccion =
                esTipoSeleccion(request.tipoRespuesta());

        if (tieneOpciones && !nuevoTipoEsSeleccion) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede cambiar el tipo de una pregunta que tiene opciones"
            );
        }

        aplicarRequest(pregunta, request, codigo);

        return convertirAResponse(
                preguntaRepository.saveAndFlush(pregunta)
        );
    }

    public PreguntaOpcionResponse agregarOpcion(
            Long formularioId,
            Long versionId,
            Long preguntaId,
            PreguntaOpcionRequest request
    ) {

        buscarBorrador(formularioId, versionId);

        Pregunta pregunta = buscarPregunta(versionId, preguntaId);

        validarPreguntaDeSeleccion(pregunta);

        List<PreguntaOpcion> existentes =
                opcionRepository
                        .findByPregunta_IdOrderByOrdenAsc(preguntaId);

        String codigo = normalizarCodigo(request.codigo());

        int orden = request.orden() != null
                ? request.orden()
                : obtenerSiguienteOrdenOpcion(existentes);

        validarCodigoOpcionDisponible(existentes, codigo, null);
        validarOrdenOpcionDisponible(existentes, orden, null);

        PreguntaOpcion opcion = new PreguntaOpcion();

        opcion.setPregunta(pregunta);
        opcion.setCodigo(codigo);
        opcion.setEtiqueta(request.etiqueta().trim());
        opcion.setOrden(orden);

        return convertirOpcionAResponse(
                opcionRepository.saveAndFlush(opcion)
        );
    }

    public PreguntaOpcionResponse actualizarOpcion(
            Long formularioId,
            Long versionId,
            Long preguntaId,
            Long opcionId,
            PreguntaOpcionRequest request
    ) {

        buscarBorrador(formularioId, versionId);

        Pregunta pregunta = buscarPregunta(versionId, preguntaId);

        validarPreguntaDeSeleccion(pregunta);

        PreguntaOpcion opcion = opcionRepository
                .findByIdAndPregunta_Id(opcionId, preguntaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro esa opcion para la pregunta"
                ));

        List<PreguntaOpcion> existentes =
                opcionRepository
                        .findByPregunta_IdOrderByOrdenAsc(preguntaId);

        String codigo = normalizarCodigo(request.codigo());

        int orden = request.orden() != null
                ? request.orden()
                : opcion.getOrden();

        validarCodigoOpcionDisponible(existentes, codigo, opcionId);
        validarOrdenOpcionDisponible(existentes, orden, opcionId);

        opcion.setCodigo(codigo);
        opcion.setEtiqueta(request.etiqueta().trim());
        opcion.setOrden(orden);

        return convertirOpcionAResponse(
                opcionRepository.saveAndFlush(opcion)
        );
    }

    private void aplicarRequest(
            Pregunta pregunta,
            PreguntaRequest request,
            String codigo
    ) {

        pregunta.setCodigo(codigo);
        pregunta.setEnunciado(request.enunciado().trim());
        pregunta.setTextoAyuda(normalizarOpcional(request.textoAyuda()));
        pregunta.setTipoRespuesta(request.tipoRespuesta());
        pregunta.setAlcance(request.alcance());
        pregunta.setOrden(request.orden());
        pregunta.setObligatoria(request.obligatoria());
    }

    private void validarCodigoDisponible(
            List<Pregunta> existentes,
            String codigo,
            Long excluirId
    ) {

        boolean ocupado = existentes.stream().anyMatch(p ->
                !p.getId().equals(excluirId)
                        && p.getCodigo().equalsIgnoreCase(codigo)
        );

        if (ocupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una pregunta con ese codigo en la version"
            );
        }
    }

    private void validarOrdenDisponible(
            List<Pregunta> existentes,
            Integer orden,
            Long excluirId
    ) {

        boolean ocupado = existentes.stream().anyMatch(p ->
                !p.getId().equals(excluirId)
                        && p.getOrden().equals(orden)
        );

        if (ocupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una pregunta con ese orden en la version"
            );
        }
    }

    private void validarCodigoOpcionDisponible(
            List<PreguntaOpcion> existentes,
            String codigo,
            Long excluirId
    ) {

        boolean ocupado = existentes.stream().anyMatch(o ->
                !o.getId().equals(excluirId)
                        && o.getCodigo().equalsIgnoreCase(codigo)
        );

        if (ocupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una opcion con ese codigo para la pregunta"
            );
        }
    }

    private void validarOrdenOpcionDisponible(
            List<PreguntaOpcion> existentes,
            Integer orden,
            Long excluirId
    ) {

        boolean ocupado = existentes.stream().anyMatch(o ->
                !o.getId().equals(excluirId)
                        && o.getOrden().equals(orden)
        );

        if (ocupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una opcion con ese orden para la pregunta"
            );
        }
    }

    private int obtenerSiguienteOrdenOpcion(List<PreguntaOpcion> existentes) {

        return existentes.stream()
                .mapToInt(PreguntaOpcion::getOrden)
                .max()
                .orElse(0) + 1;
    }

    private void validarPreguntaDeSeleccion(Pregunta pregunta) {

        if (!esTipoSeleccion(pregunta.getTipoRespuesta())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Solo las preguntas de seleccion admiten opciones"
            );
        }
    }

    private boolean esTipoSeleccion(TipoRespuesta tipo) {

        return tipo == TipoRespuesta.SELECCION_UNICA
                || tipo == TipoRespuesta.SELECCION_MULTIPLE;
    }

    private FormularioVersion buscarVersion(
            Long formularioId,
            Long versionId
    ) {

        formularioRepository.findByIdAndActivoTrue(formularioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un formulario activo con ese ID"
                ));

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

    private Pregunta buscarPregunta(Long versionId, Long preguntaId) {

        return preguntaRepository
                .findByIdAndFormularioVersion_Id(preguntaId, versionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro esa pregunta dentro de la version"
                ));
    }

    private PreguntaResponse convertirAResponse(Pregunta pregunta) {

        List<PreguntaOpcionResponse> opciones =
                opcionRepository
                        .findByPregunta_IdOrderByOrdenAsc(pregunta.getId())
                        .stream()
                        .map(this::convertirOpcionAResponse)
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

    private PreguntaOpcionResponse convertirOpcionAResponse(
            PreguntaOpcion opcion
    ) {

        return new PreguntaOpcionResponse(
                opcion.getId(),
                opcion.getPregunta().getId(),
                opcion.getCodigo(),
                opcion.getEtiqueta(),
                opcion.getOrden(),
                opcion.getCreatedAt()
        );
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}