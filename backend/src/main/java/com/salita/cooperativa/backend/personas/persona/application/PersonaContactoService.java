package com.salita.cooperativa.backend.personas.persona.application;

import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaContactoRequest;
import com.salita.cooperativa.backend.personas.persona.application.dto.PersonaContactoResponse;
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
import java.util.Locale;

@Service
@Transactional
public class PersonaContactoService {

    private final PersonaContactoRepository contactoRepository;
    private final PersonaRepository personaRepository;

    public PersonaContactoService(
            PersonaContactoRepository contactoRepository,
            PersonaRepository personaRepository
    ) {
        this.contactoRepository = contactoRepository;
        this.personaRepository = personaRepository;
    }

    @Transactional(readOnly = true)
    public List<PersonaContactoResponse> listar(
            Long personaId,
            boolean soloVigentes
    ) {

        buscarPersonaActiva(personaId);

        List<PersonaContacto> contactos;

        if (soloVigentes) {
            contactos = contactoRepository.listarVigentesPorPersona(personaId);
        } else {
            contactos = contactoRepository.listarPorPersona(personaId);
        }

        return contactos.stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public PersonaContactoResponse crear(
            Long personaId,
            PersonaContactoRequest request
    ) {

        Persona persona = buscarPersonaActiva(personaId);

        String tipo = normalizarTipo(request.tipo());
        String valor = request.valor().trim();

        if (request.principal()) {
            quitarPrincipalDeContactosVigentes(personaId);
        }

        PersonaContacto contacto = new PersonaContacto();

        contacto.setPersona(persona);
        contacto.setTipo(tipo);
        contacto.setValor(valor);
        contacto.setPrincipal(request.principal());
        contacto.setFechaDesde(LocalDate.now());

        PersonaContacto guardado = contactoRepository.saveAndFlush(contacto);

        return convertirAResponse(guardado);
    }

    public PersonaContactoResponse reemplazar(
            Long personaId,
            Long contactoId,
            PersonaContactoRequest request
    ) {

        buscarPersonaActiva(personaId);

        PersonaContacto anterior = buscarContactoVigente(
                personaId,
                contactoId
        );

        // El contacto anterior queda cerrado, pero no se elimina.
        anterior.setFechaHasta(LocalDate.now());

        contactoRepository.saveAndFlush(anterior);

        String tipo = normalizarTipo(request.tipo());
        String valor = request.valor().trim();

        if (request.principal()) {
            quitarPrincipalDeContactosVigentes(personaId);
        }

        PersonaContacto nuevo = new PersonaContacto();

        nuevo.setPersona(anterior.getPersona());
        nuevo.setTipo(tipo);
        nuevo.setValor(valor);
        nuevo.setPrincipal(request.principal());
        nuevo.setFechaDesde(LocalDate.now());

        PersonaContacto guardado = contactoRepository.saveAndFlush(nuevo);

        return convertirAResponse(guardado);
    }

    public PersonaContactoResponse finalizar(
            Long personaId,
            Long contactoId
    ) {

        buscarPersonaActiva(personaId);

        PersonaContacto contacto = buscarContactoVigente(
                personaId,
                contactoId
        );

        contacto.setFechaHasta(LocalDate.now());

        PersonaContacto actualizado =
                contactoRepository.saveAndFlush(contacto);

        return convertirAResponse(actualizado);
    }

    private Persona buscarPersonaActiva(Long id) {

        return personaRepository.buscarActivaPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro una persona activa con ese ID"
                ));
    }

    private PersonaContacto buscarContactoVigente(
            Long personaId,
            Long contactoId
    ) {

        return contactoRepository.buscarVigentePorIdYPersona(
                contactoId,
                personaId
        ).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No se encontro un contacto vigente para esa persona"
        ));
    }

    private void quitarPrincipalDeContactosVigentes(Long personaId) {

        List<PersonaContacto> contactos =
                contactoRepository.listarVigentesPorPersona(personaId);

        for (PersonaContacto contacto : contactos) {
            if (contacto.isPrincipal()) {
                contacto.setPrincipal(false);
            }
        }
    }

    private String normalizarTipo(String tipo) {

        String normalizado = tipo.trim().toUpperCase(Locale.ROOT);

        if (!List.of("TELEFONO", "EMAIL", "OTRO").contains(normalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de contacto debe ser TELEFONO, EMAIL u OTRO"
            );
        }

        return normalizado;
    }

    private PersonaContactoResponse convertirAResponse(
            PersonaContacto contacto
    ) {

        return new PersonaContactoResponse(
                contacto.getId(),
                contacto.getPersona().getId(),
                contacto.getTipo(),
                contacto.getValor(),
                contacto.isPrincipal(),
                contacto.getFechaDesde(),
                contacto.getFechaHasta(),
                contacto.getFechaHasta() == null
        );
    }
}