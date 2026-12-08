package com.salita.cooperativa.backend.jornadas.domain;

import com.salita.cooperativa.backend.cuadrillas.domain.Cuadrilla;
import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "jornada_historial_cuadrilla", schema = "app")
public class JornadaHistorialCuadrilla {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "jornada_id", nullable = false)
  private Jornada jornada;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cuadrilla_anterior_id")
  private Cuadrilla cuadrillaAnterior;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "cuadrilla_nueva_id", nullable = false)
  private Cuadrilla cuadrillaNueva;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "usuario_id", nullable = false)
  private Usuario usuario;

  @Column(name = "fecha_hora", nullable = false)
  private OffsetDateTime fechaHora;

  @Column(name = "motivo", columnDefinition = "text")
  private String motivo;

  public JornadaHistorialCuadrilla() {}

  @PrePersist
  protected void alCrear() {
    if (fechaHora == null) fechaHora = OffsetDateTime.now();
  }

  public Long getId() {
    return id;
  }

  public Jornada getJornada() {
    return jornada;
  }

  public void setJornada(Jornada jornada) {
    this.jornada = jornada;
  }

  public Cuadrilla getCuadrillaAnterior() {
    return cuadrillaAnterior;
  }

  public void setCuadrillaAnterior(Cuadrilla cuadrillaAnterior) {
    this.cuadrillaAnterior = cuadrillaAnterior;
  }

  public Cuadrilla getCuadrillaNueva() {
    return cuadrillaNueva;
  }

  public void setCuadrillaNueva(Cuadrilla cuadrillaNueva) {
    this.cuadrillaNueva = cuadrillaNueva;
  }

  public Usuario getUsuario() {
    return usuario;
  }

  public void setUsuario(Usuario usuario) {
    this.usuario = usuario;
  }

  public OffsetDateTime getFechaHora() {
    return fechaHora;
  }

  public void setFechaHora(OffsetDateTime fechaHora) {
    this.fechaHora = fechaHora;
  }

  public String getMotivo() {
    return motivo;
  }

  public void setMotivo(String motivo) {
    this.motivo = motivo;
  }
}
