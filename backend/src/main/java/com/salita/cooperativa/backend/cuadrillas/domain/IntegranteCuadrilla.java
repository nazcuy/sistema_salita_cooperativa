package com.salita.cooperativa.backend.cuadrillas.domain;

import com.salita.cooperativa.backend.seguridad.domain.Usuario;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "integrante_cuadrilla", schema = "app")
public class IntegranteCuadrilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cuadrilla_id", nullable = false)
    private Cuadrilla cuadrilla;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "integrante_id", nullable = false)
    private Integrante integrante;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private RolIntegranteCuadrilla rol;

    @Column(name = "posicion", nullable = false)
    private Short posicion;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta")
    private LocalDate fechaHasta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asignado_por_usuario_id", nullable = false)
    private Usuario asignadoPor;

    public IntegranteCuadrilla() {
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

    public Integrante getIntegrante() {
        return integrante;
    }

    public void setIntegrante(Integrante integrante) {
        this.integrante = integrante;
    }

    public RolIntegranteCuadrilla getRol() {
        return rol;
    }

    public void setRol(RolIntegranteCuadrilla rol) {
        this.rol = rol;
    }

    public Short getPosicion() {
        return posicion;
    }

    public void setPosicion(Short posicion) {
        this.posicion = posicion;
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

    public Usuario getAsignadoPor() {
        return asignadoPor;
    }

    public void setAsignadoPor(Usuario asignadoPor) {
        this.asignadoPor = asignadoPor;
    }

    public boolean isVigente() {
        return fechaHasta == null;
    }
}