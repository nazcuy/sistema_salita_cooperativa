package com.salita.cooperativa.backend.territorio.geometrias.infrastructure.web;

import com.salita.cooperativa.backend.territorio.geometrias.application.GeometriaTerritorialService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/territorio/geometrias")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class GeometriaTerritorialController {

  private final GeometriaTerritorialService geometriaService;

  public GeometriaTerritorialController(GeometriaTerritorialService geometriaService) {
    this.geometriaService = geometriaService;
  }

  @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<String> listar() {
    return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(geometriaService.listarGeoJson());
  }

  // El cuerpo es la geometría GeoJSON, no una Feature completa.
  @PutMapping("/{tipo}/{id}")
  public ResponseEntity<Void> guardar(@PathVariable String tipo, @PathVariable Long id, @RequestBody String geoJson) {
    geometriaService.guardar(tipo, id, geoJson);
    return ResponseEntity.noContent().build();
  }

  // Quita solo la geometría asociada; no elimina ni desactiva el elemento territorial.
  @DeleteMapping("/{tipo}/{id}")
  public ResponseEntity<Void> eliminar(@PathVariable String tipo, @PathVariable Long id) {
    geometriaService.eliminar(tipo, id);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
