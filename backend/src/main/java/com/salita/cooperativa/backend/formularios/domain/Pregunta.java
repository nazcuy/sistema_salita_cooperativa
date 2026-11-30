package com.salita.cooperativa.backend.formularios.domain;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "pregunta", schema = "app")
public class Pregunta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "formulario_version_id", nullable = false)
    private FormularioVersion formularioVersion;

    @Column(name = "codigo", nullable = false, length = 80)
    private String codigo;

    @Column(name = "enunciado", nullable = false, columnDefinition = "text")
    private String enunciado;

    @Column(name = "texto_ayuda", columnDefinition = "text")
    private String textoAyuda;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_respuesta", nullable = false, length = 30)
    private TipoRespuesta tipoRespuesta;

    @Enumerated(EnumType.STRING)
    @Column(name = "alcance", nullable = false, length = 20)
    private AlcancePregunta alcance;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "es_obligatoria", nullable = false)
    private boolean obligatoria = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public Pregunta() {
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

    public FormularioVersion getFormularioVersion() {
        return formularioVersion;
    }

    public void setFormularioVersion(FormularioVersion formularioVersion) {
        this.formularioVersion = formularioVersion;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getEnunciado() {
        return enunciado;
    }

    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getTextoAyuda() {
        return textoAyuda;
    }

    public void setTextoAyuda(String textoAyuda) {
        this.textoAyuda = textoAyuda;
    }

    public TipoRespuesta getTipoRespuesta() {
        return tipoRespuesta;
    }

    public void setTipoRespuesta(TipoRespuesta tipoRespuesta) {
        this.tipoRespuesta = tipoRespuesta;
    }

    public AlcancePregunta getAlcance() {
        return alcance;
    }

    public void setAlcance(AlcancePregunta alcance) {
        this.alcance = alcance;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public boolean isObligatoria() {
        return obligatoria;
    }

    public void setObligatoria(boolean obligatoria) {
        this.obligatoria = obligatoria;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}