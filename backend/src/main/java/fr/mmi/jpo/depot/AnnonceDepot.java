package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Annonce;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnonceDepot extends JpaRepository<Annonce, Long> {
    List<Annonce> findAllByOrderByDateDesc();
}
