package com.salita.cooperativa.backend.formularios.domain;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "formulario_version", schema = "app")
public class FormularioVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulario_id", nullable = false)
    private Formulario formulario;

    @Column(name = "numero_version", nullable = false)
    private Integer numeroVersion;

    @Column(name = "instrucciones", columnDefinition = "text")
    private String instrucciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoVersionFormulario estado = EstadoVersionFormulario.BORRADOR;

    @Column(name = "fecha_publicacion")
    private OffsetDateTime fechaPublicacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creada_por_usuario_id", nullable = false)
    private Usuario creadaPor;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public FormularioVersion() {
    }

    @PrePersist
    protected void alCrear() {
        OffsetDateTime ahora = OffsetDateTime.now();

        if (createdAt == null) {
            createdAt = ahora;
        }

        updatedAt = ahora;
    }

    @PreUpdate
    protected void alActualizar() {
        updatedAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Formulario getFormulario() {
        return formulario;
    }

    public void setFormulario(Formulario formulario) {
        this.formulario = formulario;
    }

    public Integer getNumeroVersion() {
        return numeroVersion;
    }

    public void setNumeroVersion(Integer numeroVersion) {
        this.numeroVersion = numeroVersion;
    }

    public String getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    public EstadoVersionFormulario getEstado() {
        return estado;
    }

    public void setEstado(EstadoVersionFormulario estado) {
        this.estado = estado;
    }

    public OffsetDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(OffsetDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public Usuario getCreadaPor() {
        return creadaPor;
    }

    public void setCreadaPor(Usuario creadaPor) {
        this.creadaPor = creadaPor;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}