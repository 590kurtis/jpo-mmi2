package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Evenement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvenementDepot extends JpaRepository<Evenement, Long> {
    List<Evenement> findAllByOrderByDebutAsc();
}
