package com.salita.cooperativa.backend.territorio.barrio.application;

import com.salita.cooperativa.backend.territorio.barrio.application.dto.BarrioRequest;
import com.salita.cooperativa.backend.territorio.barrio.application.dto.BarrioResponse;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.barrio.infrastructure.persistence.BarrioRepository;
import com.salita.cooperativa.backend.territorio.cuadricula.infrastructure.persistence.CuadriculaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class BarrioService {

    private final BarrioRepository barrioRepository;
    private final CuadriculaRepository cuadriculaRepository;

    public BarrioService(
            BarrioRepository barrioRepository,
            CuadriculaRepository cuadriculaRepository
    ) {
        this.barrioRepository = barrioRepository;
        this.cuadriculaRepository = cuadriculaRepository;
    }

    @Transactional(readOnly = true)
    public List<BarrioResponse> listarActivos() {
        return barrioRepository.findAllByActivoTrueOrderByNombreAsc()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BarrioResponse obtenerPorId(Long id) {
        Barrio barrio = barrioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el barrio solicitado"
                ));

        return convertirAResponse(barrio);
    }

    public BarrioResponse crear(BarrioRequest request) {
        String codigo = request.codigo().trim();

        if (barrioRepository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un barrio con ese código"
            );
        }

        Barrio barrio = new Barrio();
        barrio.setCodigo(codigo);
        barrio.setNombre(request.nombre().trim());
        barrio.setDescripcion(normalizarDescripcion(request.descripcion()));
        barrio.setActivo(true);

        Barrio barrioGuardado = barrioRepository.save(barrio);

        return convertirAResponse(barrioGuardado);
    }

    public BarrioResponse desactivar(Long id) {
        Barrio barrio = barrioRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró un barrio activo con ese ID"
                ));

        if (cuadriculaRepository.existsByBarrio_IdAndActivoTrue(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar el barrio porque tiene cuadrículas activas"
            );
        }

        barrio.setActivo(false);

        Barrio barrioActualizado = barrioRepository.saveAndFlush(barrio);

        return convertirAResponse(barrioActualizado);
    }

    private BarrioResponse convertirAResponse(Barrio barrio) {
        return new BarrioResponse(
                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),
                barrio.getDescripcion(),
                barrio.isActivo(),
                barrio.getCreatedAt(),
                barrio.getUpdatedAt()
        );
    }

    private String normalizarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }

        return descripcion.trim();
    }
}