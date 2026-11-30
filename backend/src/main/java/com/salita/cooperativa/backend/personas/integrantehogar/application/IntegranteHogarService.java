package com.salita.cooperativa.backend.personas.integrantehogar.application;

import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.HogarVinculacionResumen;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarRequest;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarResponse;
import com.salita.cooperativa.backend.personas.integrantehogar.application.dto.IntegranteHogarResultado;
import com.salita.cooperativa.backend.personas.integrantehogar.domain.IntegranteHogar;
import com.salita.cooperativa.backend.personas.integrantehogar.infrastructure.persistence.IntegranteHogarRepository;
import com.salita.cooperativa.backend.personas.persona.domain.Persona;
import com.salita.cooperativa.backend.personas.persona.infrastructure.persistence.PersonaRepository;
import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;
import com.salita.cooperativa.backend.territorio.casa.domain.Casa;
import com.salita.cooperativa.backend.territorio.cuadra.domain.Cuadra;
import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;
import com.salita.cooperativa.backend.territorio.hogar.infrastructure.persistence.HogarRepository;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class IntegranteHogarService {

    private final IntegranteHogarRepository integranteHogarRepository;
    private final PersonaRepository personaRepository;
    private final HogarRepository hogarRepository;

    public IntegranteHogarService(
            IntegranteHogarRepository integranteHogarRepository,
            PersonaRepository personaRepository,
            HogarRepository hogarRepository
    ) {
        this.integranteHogarRepository = integranteHogarRepository;
        this.personaRepository = personaRepository;
        this.hogarRepository = hogarRepository;
    }

    @Transactional(readOnly = true)
    public List<IntegranteHogarResponse> listar(
            Long personaId,
            boolean soloVigentes
    ) {

        buscarPersona(personaId);

        List<IntegranteHogar> vinculaciones;

        if (soloVigentes) {
            vinculaciones =
                    integranteHogarRepository
                            .findByPersona_IdAndFechaHastaIsNullOrderByFechaDesdeDescIdDesc(
                                    personaId
                            );
        } else {
            vinculaciones =
                    integranteHogarRepository
                            .findByPersona_IdOrderByFechaDesdeDescIdDesc(personaId);
        }

        return vinculaciones.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public IntegranteHogarResultado vincular(
            Long personaId,
            IntegranteHogarRequest request
    ) {

        Persona persona = buscarPersonaActiva(personaId);
        Hogar hogar = buscarHogarActivo(request.hogarId());

        // Evita duplicar una vinculación que continúa vigente.
        if (integranteHogarRepository
                .findByPersona_IdAndHogar_IdAndFechaHastaIsNull(
                        personaId,
                        request.hogarId()
                ).isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La persona ya tiene una vinculacion vigente con ese hogar"
            );
        }

        // Busca otros hogares donde la persona ya tenga una vinculación vigente.
        List<IntegranteHogar> otrasVinculaciones =
                integranteHogarRepository
                        .findByPersona_IdAndFechaHastaIsNullAndHogar_IdNot(
                                personaId,
                                request.hogarId()
                        );

        List<HogarVinculacionResumen> otrosHogares =
                otrasVinculaciones.stream()
                        .map(vinculacion -> convertirAResumen(
                                vinculacion.getHogar()
                        ))
                        .toList();

        // Si existen otros hogares y todavía no hubo confirmación,
        // se devuelve una advertencia sin guardar la vinculación.
        if (!otrosHogares.isEmpty()
                && !request.confirmarVinculacionMultiple()) {

            return new IntegranteHogarResultado(
                    true,
                    "La persona ya pertenece a otro u otros hogares. "
                            + "Se requiere confirmacion para continuar.",
                    null,
                    otrosHogares
            );
        }

        IntegranteHogar vinculacion = new IntegranteHogar();

        vinculacion.setPersona(persona);
        vinculacion.setHogar(hogar);
        vinculacion.setParentescoOVinculo(
                normalizarOpcional(request.parentescoOVinculo())
        );
        vinculacion.setFechaDesde(
                request.fechaDesde() != null
                        ? request.fechaDesde()
                        : LocalDate.now()
        );

        // Se completará cuando exista autenticación real.
        vinculacion.setRegistradoPorUsuarioId(null);

        IntegranteHogar guardada =
                integranteHogarRepository.saveAndFlush(vinculacion);

        return new IntegranteHogarResultado(
                false,
                "La vinculacion se registro correctamente.",
                convertirAResponse(guardada),
                otrosHogares
        );
    }

    public IntegranteHogarResponse finalizar(
            Long personaId,
            Long vinculacionId
    ) {

        buscarPersona(personaId);

        IntegranteHogar vinculacion =
                integranteHogarRepository
                        .findByIdAndPersona_IdAndFechaHastaIsNull(
                                vinculacionId,
                                personaId
                        )
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "No se encontro una vinculacion vigente para esa persona"
                        ));

        LocalDate hoy = LocalDate.now();

        if (vinculacion.getFechaDesde().isAfter(hoy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No se puede finalizar una vinculacion que todavia no comenzo"
            );
        }

        vinculacion.setFechaHasta(hoy);

        IntegranteHogar actualizada =
                integranteHogarRepository.saveAndFlush(vinculacion);

        return convertirAResponse(actualizada);
    }

    private Persona buscarPersona(Long id) {

        return personaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una persona con ese ID"
                ));
    }

    private Persona buscarPersonaActiva(Long id) {

        return personaRepository.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una persona activa con ese ID"
                ));
    }

    private Hogar buscarHogarActivo(Long id) {

        return hogarRepository.buscarActivoPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro un hogar activo con ese ID"
                ));
    }

    private IntegranteHogarResponse convertirAResponse(
            IntegranteHogar vinculacion
    ) {

        Persona persona = vinculacion.getPersona();

        return new IntegranteHogarResponse(
                vinculacion.getId(),
                persona.getId(),
                persona.getNombres(),
                persona.getApellidos(),
                convertirAResumen(vinculacion.getHogar()),
                vinculacion.getParentescoOVinculo(),
                vinculacion.getFechaDesde(),
                vinculacion.getFechaHasta(),
                vinculacion.isVigente()
        );
    }

    private HogarVinculacionResumen convertirAResumen(Hogar hogar) {

        Casa casa = hogar.getCasa();
        Frente frente = casa.getFrente();
        Cuadra cuadra = frente.getCuadra();
        Manzana manzana = cuadra.getManzana();
        Barrio barrio = manzana.getBarrio();

        return new HogarVinculacionResumen(
                hogar.getId(),
                hogar.getCodigo(),
                casa.getId(),
                casa.getNumeroEnFrente(),
                casa.getAlturaDomiciliaria(),
                frente.getNumero(),
                cuadra.getLado(),
                manzana.getNumero(),
                barrio.getNombre()
        );
    }

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}