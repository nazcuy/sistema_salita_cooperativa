package com.salita.cooperativa.backend.relevamiento;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/promotoras")
public class PromotoraController {

    private final PersonaRepository personaRepository;
    private final CuadriculaRepository cuadriculaRepository;

    public PromotoraController(
            PersonaRepository personaRepository,
            CuadriculaRepository cuadriculaRepository
    ) {
        this.personaRepository = personaRepository;
        this.cuadriculaRepository = cuadriculaRepository;
    }

    @PostMapping("/visitas")
    public Persona crear(@RequestBody RelevamientoRequest req) {
        Direccion dir = new Direccion();
        dir.setBarrio(req.barrio());
        dir.setCuadrilla(req.cuadrilla());
        dir.setCuadricula(req.cuadricula());
        dir.setManzana(req.manzana());
        dir.setFrente(req.frente());
        dir.setCalle(req.calle());
        dir.setAltura(req.altura());
        dir.setDepto(req.depto());
        dir.setLat(req.lat());
        dir.setLng(req.lng());

        Persona p = new Persona();
        p.setApellidoNombre(req.apellidoNombre());
        p.setAnioNacimiento(req.anioNacimiento());
        p.setTelefono(req.telefono());
        p.setProcedencia(req.procedencia());
        p.setObservacionesProcedencia(req.observacionesProcedencia());
        p.setMayoresEnCasa(req.mayoresEnCasa());
        p.setMenoresEnCasa(req.menoresEnCasa());
        p.setSituacionLaboral(req.situacionLaboral());
        p.setRama(req.rama());
        p.setLugarTrabajo(req.lugarTrabajo());
        p.setObservacionesTrabajo(req.observacionesTrabajo());
        p.setSituacionEducativa(req.situacionEducativa());
        p.setOpinionEconomia(req.opinionEconomia());
        p.setExperienciaOrganizacion(req.experienciaOrganizacion());
        p.setPropuestasMejora(req.propuestasMejora());
        p.setDireccion(dir);

        return personaRepository.save(p);
    }

    @GetMapping("/visitas")
    public List<Persona> listar() {
        return personaRepository.findAll();
    }

    @GetMapping("/cuadriculas")
    public List<Cuadricula> listarCuadriculas(
            @RequestParam(required = false) String barrio
    ) {
        if (barrio == null || barrio.isBlank()) {
            return cuadriculaRepository.findAllByOrderByBarrioAscCuadriculaAsc();
        }
        return cuadriculaRepository.findAllByBarrioIgnoreCaseOrderByCuadriculaAsc(barrio);
    }

    @PostMapping("/cuadriculas")
    public ResponseEntity<Cuadricula> crearCuadricula(@Valid @RequestBody CuadriculaRequest request) {
        String barrio = request.barrio().trim();
        String cuadricula = request.cuadricula().trim();

        if (cuadriculaRepository.existsByBarrioIgnoreCaseAndCuadriculaIgnoreCase(barrio, cuadricula)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuadrícula ya existe en ese barrio.");
        }

        Cuadricula nuevaCuadricula = new Cuadricula();
        nuevaCuadricula.setBarrio(barrio);
        nuevaCuadricula.setCuadricula(cuadricula);
        return ResponseEntity.status(HttpStatus.CREATED).body(cuadriculaRepository.save(nuevaCuadricula));
    }
}