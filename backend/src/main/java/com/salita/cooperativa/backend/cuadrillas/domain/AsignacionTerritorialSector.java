package com.salita.cooperativa.backend.cuadrillas.domain;

import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import jakarta.persistence.*;

@Entity
@Table(name = "asignacion_territorial_sector", schema = "app")
public class AsignacionTerritorialSector {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "asignacion_territorial_id", nullable = false)
  private AsignacionTerritorial asignacionTerritorial;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "manzana_id")
  private Manzana manzana;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "frente_id")
  private Frente frente;

  public AsignacionTerritorialSector() {}

  public Long getId() {
    return id;
  }

  public AsignacionTerritorial getAsignacionTerritorial() {
    return asignacionTerritorial;
  }

  public void setAsignacionTerritorial(AsignacionTerritorial asignacionTerritorial) {
    this.asignacionTerritorial = asignacionTerritorial;
  }

  public Manzana getManzana() {
    return manzana;
  }

  public void setManzana(Manzana manzana) {
    this.manzana = manzana;
    this.frente = null;
  }

  public Frente getFrente() {
    return frente;
  }

  public void setFrente(Frente frente) {
    this.frente = frente;
    this.manzana = null;
  }
}
