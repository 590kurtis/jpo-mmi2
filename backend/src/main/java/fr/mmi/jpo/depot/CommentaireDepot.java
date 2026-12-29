package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentaireDepot extends JpaRepository<Commentaire, Long> {
    List<Commentaire> findByEvenementIdOrderByDateDesc(Long evenementId);
    boolean existsByParticipantIdAndEvenementId(Long participantId, Long evenementId);
    void deleteByParticipantId(Long participantId);
    void deleteByEvenementId(Long evenementId);
}
