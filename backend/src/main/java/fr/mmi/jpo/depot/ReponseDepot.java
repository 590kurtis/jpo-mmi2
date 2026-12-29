package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Reponse;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReponseDepot extends JpaRepository<Reponse, Long> {
    void deleteByParticipantId(Long participantId);
    boolean existsByParticipantId(Long participantId);
    long countByChoixId(Long choixId);
}
