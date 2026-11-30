package com.salita.cooperativa.backend.territorio.hogar.application;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;
import com.salita.cooperativa.backend.territorio.cuadricula.domain.Cuadricula;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.territorio.casa.infrastructure.persistence.CasaRepository;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.hogar.application.dto.HogarRequest;
import com.salita.cooperativa.backend.territorio.hogar.application.dto.HogarResponse;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class HogarService {

    private final HogarRepository hogarRepository;
    private final CasaRepository casaRepository;

    public HogarService(
            HogarRepository hogarRepository,
            CasaRepository casaRepository
    ) {
        this.hogarRepository = hogarRepository;
        this.casaRepository = casaRepository;
    }

    @Transactional(readOnly = true)
    public List<HogarResponse> listarActivos(Long casaId) {

        if (casaId != null) {
            buscarCasaActiva(casaId);
        }

        return hogarRepository.listarActivos(casaId)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HogarResponse obtenerPorId(Long id) {

        Hogar hogar = buscarActivo(id);

        return convertirAResponse(hogar);
    }

    public HogarResponse crear(HogarRequest request) {

        Casa casa = buscarCasaActiva(request.casaId());

        String codigo = request.codigo().trim();

        if (hogarRepository.existsByCasa_IdAndCodigo(
                request.casaId(),
                codigo
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un hogar con ese código en la casa"
            );
        }

        Hogar hogar = new Hogar();
        hogar.setCasa(casa);
        hogar.setCodigo(codigo);
        hogar.setObservaciones(normalizarObservaciones(request.observaciones()));
        hogar.setActivo(true);

        Hogar guardado = hogarRepository.saveAndFlush(hogar);

        return convertirAResponse(guardado);
    }

    public HogarResponse desactivar(Long id) {

        Hogar hogar = buscarActivo(id);

        hogar.setActivo(false);

        Hogar actualizado = hogarRepository.saveAndFlush(hogar);

        return convertirAResponse(actualizado);
    }

    private Hogar buscarActivo(Long id) {

        return hogarRepository.buscarActivoPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un hogar activo con ese ID"
                ));
    }

    private Casa buscarCasaActiva(Long id) {

        return casaRepository.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una casa activa con ese ID"
                ));
    }

    private HogarResponse convertirAResponse(Hogar hogar) {

        Casa casa = hogar.getCasa();
        Frente frente = casa.getFrente();
        Cuadra cuadra = frente.getCuadra();
        Manzana manzana = cuadra.getManzana();
        Cuadricula cuadricula = manzana.getCuadricula();
        Barrio barrio = manzana.getBarrio();

        return new HogarResponse(
                hogar.getId(),

                barrio.getId(),
                barrio.getCodigo(),
                barrio.getNombre(),

                cuadricula.getId(),
                cuadricula.getNumero(),

                manzana.getId(),
                manzana.getNumero(),

                cuadra.getId(),
                cuadra.getLado(),

                frente.getId(),
                frente.getNumero(),

                casa.getId(),
                casa.getNumeroEnFrente(),
                casa.getAlturaDomiciliaria(),

                hogar.getCodigo(),
                hogar.getObservaciones(),
                hogar.isActivo(),

                hogar.getCreatedAt(),
                hogar.getUpdatedAt()
        );
    }

    private String normalizarObservaciones(String observaciones) {

        if (observaciones == null || observaciones.isBlank()) {
            return null;
        }

        return observaciones.trim();
    }
}
