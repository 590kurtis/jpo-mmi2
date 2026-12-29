package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ParticipantDepot extends JpaRepository<Participant, Long> {
    Optional<Participant> findByUtilisateurUsername(String username);
    List<Participant> findAllByOrderByNomAscPrenomAsc();
}
