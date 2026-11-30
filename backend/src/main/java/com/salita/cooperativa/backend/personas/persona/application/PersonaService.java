package com.salita.cooperativa.backend.personas.persona.application;

import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaRequest;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaResponse;
import com.salita.cooperativa.backend.personas.persona.domain.Persona;
import com.salita.cooperativa.backend.personas.persona.domain.PersonaContacto;
import com.salita.cooperativa.backend.personas.persona.infrastructure.persistence.PersonaContactoRepository;
import com.salita.cooperativa.backend.personas.persona.infrastructure.persistence.PersonaRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class PersonaService {

    private final PersonaRepository personaRepository;
    private final PersonaContactoRepository contactoRepository;

    public PersonaService(
            PersonaRepository personaRepository,
            PersonaContactoRepository contactoRepository
    ) {
        this.personaRepository = personaRepository;
        this.contactoRepository = contactoRepository;
    }

    @Transactional(readOnly = true)
    public List<PersonaResponse> listarActivas(String busqueda) {

        String busquedaNormalizada = normalizarOpcional(busqueda);

        List<Persona> personas;

        if (busquedaNormalizada == null) {
            personas = personaRepository
                    .findByActivoTrueOrderByApellidosAscNombresAsc();
        } else {
            personas = personaRepository.buscarActivas(busquedaNormalizada);
        }

        return personas.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PersonaResponse obtenerPorId(Long id) {

        Persona persona = buscarActiva(id);

        return convertirAResponse(persona);
    }

    public PersonaResponse crear(PersonaRequest request) {

        Persona persona = new Persona();

        persona.setNombres(request.nombres().trim());
        persona.setApellidos(request.apellidos().trim());
        persona.setAnioNacimiento(request.anioNacimiento());
        persona.setObservacionesIdentidad(
                normalizarOpcional(request.observacionesIdentidad())
        );
        persona.setActivo(true);

        Persona guardada = personaRepository.saveAndFlush(persona);

        return convertirAResponse(guardada);
    }

    public PersonaResponse actualizar(Long id, PersonaRequest request) {

        Persona persona = buscarActiva(id);

        persona.setNombres(request.nombres().trim());
        persona.setApellidos(request.apellidos().trim());
        persona.setAnioNacimiento(request.anioNacimiento());
        persona.setObservacionesIdentidad(
                normalizarOpcional(request.observacionesIdentidad())
        );

        Persona actualizada = personaRepository.saveAndFlush(persona);

        return convertirAResponse(actualizada);
    }

    public PersonaResponse desactivar(Long id) {

        Persona persona = buscarActiva(id);

        // Finaliza los contactos vigentes para conservar su historial.
        List<PersonaContacto> contactos
                = contactoRepository.listarVigentesPorPersona(id);

        LocalDate hoy = LocalDate.now();

        for (PersonaContacto contacto : contactos) {
            contacto.setFechaHasta(hoy);
        }

        contactoRepository.saveAllAndFlush(contactos);

        persona.setActivo(false);

        Persona actualizada = personaRepository.saveAndFlush(persona);

        return convertirAResponse(actualizada);
    }

    private Persona buscarActiva(Long id) {

        return personaRepository.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una persona activa con ese ID"
                ));
    }

    private PersonaResponse convertirAResponse(Persona persona) {

        return new PersonaResponse(
                persona.getId(),
                persona.getNombres(),
                persona.getApellidos(),
                persona.getAnioNacimiento(),
                persona.getObservacionesIdentidad(),
                persona.isActivo(),
                persona.getCreatedAt(),
                persona.getUpdatedAt()
        );
    }

    private String normalizarOpcional(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        return valor.trim();
    }
}
