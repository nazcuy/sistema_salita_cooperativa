package com.salita.cooperativa.backend.visitas.infrastructure.persistence;

import com.salita.cooperativa.backend.visitas.domain.VisitaParticipante;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitaParticipanteRepository extends JpaRepository<VisitaParticipante, Long> {

  List<VisitaParticipante> findByVisitaIdOrderByIdAsc(Long visitaId);

  List<VisitaParticipante> findByVisitaIdInOrderByVisitaIdAscIdAsc(Collection<Long> visitaIds);
}
