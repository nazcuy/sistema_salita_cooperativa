package com.salita.cooperativa.backend.personas.integrantehogar.domain;

import com.salita.cooperativa.backend.personas.persona.domain.Persona;
import com.salita.cooperativa.backend.territorio.hogar.domain.Hogar;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "integrante_hogar", schema = "app")
public class IntegranteHogar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "persona_id", nullable = false)
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hogar_id", nullable = false)
    private Hogar hogar;

    @Column(name = "parentesco_o_vinculo", length = 100)
    private String parentescoOVinculo;

    @Column(name = "fecha_desde", nullable = false)
    private LocalDate fechaDesde;

    @Column(name = "fecha_hasta")
    private LocalDate fechaHasta;

    @Column(name = "registrado_por_usuario_id")
    private Long registradoPorUsuarioId;

    public IntegranteHogar() {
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

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public Hogar getHogar() {
        return hogar;
    }

    public void setHogar(Hogar hogar) {
        this.hogar = hogar;
    }

    public String getParentescoOVinculo() {
        return parentescoOVinculo;
    }

    public void setParentescoOVinculo(String parentescoOVinculo) {
        this.parentescoOVinculo = parentescoOVinculo;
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

    public Long getRegistradoPorUsuarioId() {
        return registradoPorUsuarioId;
    }

    public void setRegistradoPorUsuarioId(Long registradoPorUsuarioId) {
        this.registradoPorUsuarioId = registradoPorUsuarioId;
    }

    public boolean isVigente() {
        return fechaHasta == null;
    }
}