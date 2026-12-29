package fr.mmi.jpo.depot;

import fr.mmi.jpo.modele.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import fr.mmi.jpo.modele.Role;
import java.util.List;
import java.util.Optional;

public interface UtilisateurDepot extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByUsername(String username);
    List<Utilisateur> findAllByOrderByRoleAscUsernameAsc();
    boolean existsByUsername(String username);
    boolean existsByRole(Role role);
}
