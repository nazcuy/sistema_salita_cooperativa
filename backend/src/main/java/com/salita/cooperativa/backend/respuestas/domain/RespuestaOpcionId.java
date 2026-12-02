package com.salita.cooperativa.backend.respuestas.domain;

import java.io.Serializable;
import java.util.Objects;

public class RespuestaOpcionId implements Serializable {
    private Long respuestaId;
    private Long preguntaOpcionId;
    public RespuestaOpcionId() {}
    public RespuestaOpcionId(Long respuestaId, Long preguntaOpcionId) {
        this.respuestaId = respuestaId;
        this.preguntaOpcionId = preguntaOpcionId;
    }
    public Long getRespuestaId() { return respuestaId; }
    public void setRespuestaId(Long v) { respuestaId = v; }
    public Long getPreguntaOpcionId() { return preguntaOpcionId; }
    public void setPreguntaOpcionId(Long v) { preguntaOpcionId = v; }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RespuestaOpcionId that)) return false;
        return Objects.equals(respuestaId, that.respuestaId)
            && Objects.equals(preguntaOpcionId, that.preguntaOpcionId);
    }
    @Override public int hashCode() { return Objects.hash(respuestaId, preguntaOpcionId); }
}
