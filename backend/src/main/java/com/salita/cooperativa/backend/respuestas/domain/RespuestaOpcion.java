package com.salita.cooperativa.backend.respuestas.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "respuesta_opcion", schema = "app")
@IdClass(RespuestaOpcionId.class)
public class RespuestaOpcion {
  @Id
  @Column(name = "respuesta_id", nullable = false)
  private Long respuestaId;

  @Id
  @Column(name = "pregunta_opcion_id", nullable = false)
  private Long preguntaOpcionId;

  @Column(name = "pregunta_id", nullable = false)
  private Long preguntaId;

  public RespuestaOpcion() {}

  public Long getRespuestaId() {
    return respuestaId;
  }

  public void setRespuestaId(Long v) {
    respuestaId = v;
  }

  public Long getPreguntaOpcionId() {
    return preguntaOpcionId;
  }

  public void setPreguntaOpcionId(Long v) {
    preguntaOpcionId = v;
  }

  public Long getPreguntaId() {
    return preguntaId;
  }

  public void setPreguntaId(Long v) {
    preguntaId = v;
  }
}
