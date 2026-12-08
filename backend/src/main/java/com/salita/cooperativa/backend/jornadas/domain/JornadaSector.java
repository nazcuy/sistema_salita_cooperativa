package com.salita.cooperativa.backend.jornadas.domain;

import com.salita.cooperativa.backend.territorio.frente.domain.Frente;
import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;
import jakarta.persistence.*;

@Entity
@Table(name = "jornada_sector", schema = "app")
public class JornadaSector {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "jornada_id", nullable = false)
  private Jornada jornada;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "manzana_id")
  private Manzana manzana;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "frente_id")
  private Frente frente;

  public JornadaSector() {}

  public Long getId() {
    return id;
  }

  public Jornada getJornada() {
    return jornada;
  }

  public void setJornada(Jornada jornada) {
    this.jornada = jornada;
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
