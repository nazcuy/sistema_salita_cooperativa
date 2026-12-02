package com.salita.cooperativa.backend.relevamientos.domain;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "relevamiento_historial_estado", schema = "app")
public class RelevamientoHistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "relevamiento_id", nullable = false)
    private Relevamiento relevamiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 20)
    private EstadoRelevamiento estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoRelevamiento estadoNuevo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "fecha_hora", nullable = false, updatable = false)
    private OffsetDateTime fechaHora;

    @Column(name = "observaciones", columnDefinition = "text")
    private String observaciones;

    public RelevamientoHistorialEstado() {
    }

    @PrePersist
    protected void alCrear() {
        if (fechaHora == null) {
            fechaHora = OffsetDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Relevamiento getRelevamiento() {
        return relevamiento;
    }

    public void setRelevamiento(Relevamiento relevamiento) {
        this.relevamiento = relevamiento;
    }

    public EstadoRelevamiento getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(EstadoRelevamiento estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public EstadoRelevamiento getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(EstadoRelevamiento estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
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

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
