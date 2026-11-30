package com.salita.cooperativa.backend.territorio.casa.domain;

import com.salita.cooperativa.backend.territorio.frente.domain.Frente;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "casa", schema = "app")
public class Casa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "frente_id", nullable = false)
    private Frente frente;

    @Column(name = "numero_en_frente", nullable = false)
    private Integer numeroEnFrente;

    @Column(name = "altura_domiciliaria")
    private String alturaDomiciliaria;

    @Column(name = "detalle_domicilio")
    private String detalleDomicilio;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public Casa() {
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

    public Frente getFrente() {
        return frente;
    }

    public void setFrente(Frente frente) {
        this.frente = frente;
    }

    public Integer getNumeroEnFrente() {
        return numeroEnFrente;
    }

    public void setNumeroEnFrente(Integer numeroEnFrente) {
        this.numeroEnFrente = numeroEnFrente;
    }

    public String getAlturaDomiciliaria() {
        return alturaDomiciliaria;
    }

    public void setAlturaDomiciliaria(String alturaDomiciliaria) {
        this.alturaDomiciliaria = alturaDomiciliaria;
    }

    public String getDetalleDomicilio() {
        return detalleDomicilio;
    }

    public void setDetalleDomicilio(String detalleDomicilio) {
        this.detalleDomicilio = detalleDomicilio;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}