package com.salita.cooperativa.backend.formularios.application;

import com.salita.cooperativa.backend.formularios.application.dto.FormularioRequest;
import com.salita.cooperativa.backend.formularios.application.dto.FormularioResponse;
import com.salita.cooperativa.backend.formularios.domain.Formulario;
import com.salita.cooperativa.backend.formularios.infrastructure.persistence.FormularioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class FormularioService {

    private final FormularioRepository formularioRepository;

    public FormularioService(FormularioRepository formularioRepository) {
        this.formularioRepository = formularioRepository;
    }

    @Transactional(readOnly = true)
    public List<FormularioResponse> listarActivos() {

        return formularioRepository.findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FormularioResponse obtener(Long id) {

        return convertirAResponse(buscarActivo(id));
    }

    public FormularioResponse crear(FormularioRequest request) {

        String codigo = normalizarCodigo(request.codigo());

        if (formularioRepository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un formulario con ese codigo"
            );
        }

        Formulario formulario = new Formulario();

        formulario.setCodigo(codigo);
        formulario.setNombre(request.nombre().trim());
        formulario.setDescripcion(normalizarOpcional(request.descripcion()));
        formulario.setActivo(true);

        return convertirAResponse(
                formularioRepository.saveAndFlush(formulario)
        );
    }

    public FormularioResponse actualizar(Long id, FormularioRequest request) {

        Formulario formulario = buscarActivo(id);
        String codigo = normalizarCodigo(request.codigo());

        if (!codigo.equals(formulario.getCodigo())
                && formularioRepository.existsByCodigo(codigo)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe otro formulario con ese codigo"
            );
        }

        formulario.setCodigo(codigo);
        formulario.setNombre(request.nombre().trim());
        formulario.setDescripcion(normalizarOpcional(request.descripcion()));

        return convertirAResponse(
                formularioRepository.saveAndFlush(formulario)
        );
    }

    public FormularioResponse desactivar(Long id) {

        Formulario formulario = buscarActivo(id);
        formulario.setActivo(false);

        return convertirAResponse(
                formularioRepository.saveAndFlush(formulario)
        );
    }

    private Formulario buscarActivo(Long id) {

        return formularioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un formulario activo con ese ID"
                ));
    }

    private FormularioResponse convertirAResponse(Formulario formulario) {

        return new FormularioResponse(
                formulario.getId(),
                formulario.getCodigo(),
                formulario.getNombre(),
                formulario.getDescripcion(),
                formulario.isActivo(),
                formulario.getCreatedAt(),
                formulario.getUpdatedAt()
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