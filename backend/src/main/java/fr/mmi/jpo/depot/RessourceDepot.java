package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Ressource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RessourceDepot extends JpaRepository<Ressource, Long> {
}
