package fr.mmi.jpo.service;

import fr.mmi.jpo.depot.*;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.*;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Comptes et niveaux d'accès, gérés par l'administrateur. */
@Service
@Transactional
public class CompteService {
    private final UtilisateurDepot utilisateurs;
    private final ParticipantDepot participants;
    private final PasswordEncoder encodeur;

    public CompteService(UtilisateurDepot utilisateurs, ParticipantDepot participants, PasswordEncoder encodeur) {
        this.utilisateurs = utilisateurs;
        this.participants = participants;
        this.encodeur = encodeur;
    }

    @Transactional(readOnly = true)
    public List<CompteVue> lister() {
        return utilisateurs.findAllByOrderByRoleAscUsernameAsc().stream().map(CompteVue::de).toList();
    }

    public CompteVue creerAdmin(NouvelAdmin saisie) {
        String username = saisie.username().trim().toLowerCase(Locale.ROOT);
        if (utilisateurs.existsByUsername(username)) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Cet identifiant est déjà utilisé");
        }
        Utilisateur u = new Utilisateur();
        u.setUsername(username);
        u.setMotDePasse(encodeur.encode(saisie.motDePasse()));
        u.setRole(Role.ADMIN);
        return CompteVue.de(utilisateurs.save(u));
    }

    /** Le nouveau rôle s'applique à la prochaine connexion de la personne. */
    public CompteVue changerRole(Long id, Role role, String moi) {
        Utilisateur u = trouverAutreQue(id, moi);
        if (role == Role.VISITEUR && participants.findByUtilisateurUsername(u.getUsername()).isEmpty()) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Ce compte n'est pas inscrit à la JPO : il ne peut pas devenir visiteur");
        }
        u.setRole(role);
        return CompteVue.de(u);
    }

    public void supprimer(Long id, String moi) {
        Utilisateur u = trouverAutreQue(id, moi);
        if (participants.findByUtilisateurUsername(u.getUsername()).isPresent()) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Supprimez cette personne depuis l'onglet Participants");
        }
        utilisateurs.delete(u);
    }

    /** Un administrateur ne peut pas se retirer lui-même : il reste donc toujours au moins un admin. */
    private Utilisateur trouverAutreQue(Long id, String moi) {
        Utilisateur u = utilisateurs.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Compte"));
        if (u.getUsername().equals(moi)) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Vous ne pouvez pas modifier votre propre compte");
        }
        return u;
    }
}
