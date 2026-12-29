package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InscriptionDepot extends JpaRepository<Inscription, Long> {
    long countByEvenementId(Long evenementId);
    boolean existsByParticipantIdAndEvenementId(Long participantId, Long evenementId);
    List<Inscription> findByParticipantIdOrderByEvenementDebutAsc(Long participantId);
    void deleteByParticipantIdAndEvenementId(Long participantId, Long evenementId);
    void deleteByParticipantId(Long participantId);
    void deleteByEvenementId(Long evenementId);
}
