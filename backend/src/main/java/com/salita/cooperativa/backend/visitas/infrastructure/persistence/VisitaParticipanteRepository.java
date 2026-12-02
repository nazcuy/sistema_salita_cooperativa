package com.salita.cooperativa.backend.visitas.infrastructure.persistence;

import com.salita.cooperativa.backend.visitas.domain.VisitaParticipante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface VisitaParticipanteRepository
        extends JpaRepository<VisitaParticipante, Long> {

    List<VisitaParticipante> findByVisitaIdOrderByIdAsc(Long visitaId);

    List<VisitaParticipante> findByVisitaIdInOrderByVisitaIdAscIdAsc(
            Collection<Long> visitaIds
    );
}
