package com.salita.cooperativa.backend.territorio.cuadra.domain;

import com.salita.cooperativa.backend.territorio.manzana.domain.Manzana;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "cuadra", schema = "app")
public class Cuadra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manzana_id", nullable = false)
    private Manzana manzana;

    @Column(name = "lado", nullable = false)
    private String lado;

    @Column(name = "nombre_original_calle")
    private String nombreOriginalCalle;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public Cuadra() {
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

    public Manzana getManzana() {
        return manzana;
    }

    public void setManzana(Manzana manzana) {
        this.manzana = manzana;
    }

    public String getLado() {
        return lado;
    }

    public void setLado(String lado) {
        this.lado = lado;
    }

    public String getNombreOriginalCalle() {
        return nombreOriginalCalle;
    }

    public void setNombreOriginalCalle(String nombreOriginalCalle) {
        this.nombreOriginalCalle = nombreOriginalCalle;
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
