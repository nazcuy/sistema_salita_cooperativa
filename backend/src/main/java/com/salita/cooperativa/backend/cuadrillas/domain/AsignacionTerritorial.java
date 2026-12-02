package com.salita.cooperativa.backend.cuadrillas.domain;

import com.salita.cooperativa.backend.territorio.barrio.domain.Barrio;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "asignacion_territorial", schema = "app")
public class AsignacionTerritorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuadrilla_id", nullable = false)
    private Cuadrilla cuadrilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "barrio_id", nullable = false)
    private Barrio barrio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoAsignacionTerritorial tipo;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta")
    private LocalDate fechaHasta;

    @Column(name = "observaciones", columnDefinition = "text")
    private String observaciones;

    public AsignacionTerritorial() {
    }

    @PrePersist
    protected void alCrear() {
        if (fechaDesde == null) {
            fechaDesde = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public Cuadrilla getCuadrilla() {
        return cuadrilla;
    }

    public void setCuadrilla(Cuadrilla cuadrilla) {
        this.cuadrilla = cuadrilla;
    }

    public Barrio getBarrio() {
        return barrio;
    }

    public void setBarrio(Barrio barrio) {
        this.barrio = barrio;
    }

    public TipoAsignacionTerritorial getTipo() {
        return tipo;
    }

    public void setTipo(TipoAsignacionTerritorial tipo) {
        this.tipo = tipo;
    }

    public LocalDate getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(LocalDate fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public LocalDate getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(LocalDate fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isVigente() {
        return fechaHasta == null;
    }
}