package com.salita.cooperativa.backend.relevamiento;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CuadriculaRepository extends JpaRepository<Cuadricula, Long> {
    List<Cuadricula> findAllByOrderByBarrioAscCuadriculaAsc();

    List<Cuadricula> findAllByBarrioIgnoreCaseOrderByCuadriculaAsc(String barrio);

    boolean existsByBarrioIgnoreCaseAndCuadriculaIgnoreCase(String barrio, String cuadricula);
}
