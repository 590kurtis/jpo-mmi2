package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Evenement;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface EvenementDepot extends JpaRepository<Evenement, Long> {
    List<Evenement> findAllByOrderByDebutAsc();

    /** Réserve la ligne pendant la transaction : deux personnes ne peuvent pas prendre la même dernière place. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evenement e where e.id = ?1")
    Optional<Evenement> verrouiller(Long id);
}
