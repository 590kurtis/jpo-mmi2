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

@Service
@Transactional
public class ParticipantService {
    private final ParticipantDepot participants;
    private final UtilisateurDepot utilisateurs;
    private final InscriptionDepot inscriptions;
    private final ReponseDepot reponses;
    private final CommentaireDepot commentaires;
    private final PasswordEncoder encodeur;

    public ParticipantService(ParticipantDepot participants, UtilisateurDepot utilisateurs,
                              InscriptionDepot inscriptions, ReponseDepot reponses,
                              CommentaireDepot commentaires, PasswordEncoder encodeur) {
        this.participants = participants;
        this.utilisateurs = utilisateurs;
        this.inscriptions = inscriptions;
        this.reponses = reponses;
        this.commentaires = commentaires;
        this.encodeur = encodeur;
    }

    /** Crée le participant et son compte. L'email sert d'identifiant de connexion. */
    public Participant inscrire(NouveauParticipant saisie) {
        String email = normaliser(saisie.email());
        verifierEmailLibre(email);

        Utilisateur compte = new Utilisateur();
        compte.setUsername(email);
        compte.setMotDePasse(encodeur.encode(saisie.motDePasse()));
        compte.setRole(Role.VISITEUR);

        Participant p = new Participant();
        p.setNom(saisie.nom().trim());
        p.setPrenom(saisie.prenom().trim());
        p.setEmail(email);
        p.setTypeBac(saisie.typeBac());
        p.setDistanceKm(saisie.distanceKm());
        p.setTransport(saisie.transport());
        p.setUtilisateur(compte);
        return participants.save(p);
    }

    /** Liste complète, ou filtrée sur le nom, le prénom ou l'email. */
    @Transactional(readOnly = true)
    public List<ParticipantVue> rechercher(String texte) {
        String filtre = texte == null ? "" : texte.trim().toLowerCase(Locale.ROOT);
        return participants.findAllByOrderByNomAscPrenomAsc().stream()
                .filter(p -> (p.getNom() + " " + p.getPrenom() + " " + p.getEmail())
                        .toLowerCase(Locale.ROOT).contains(filtre))
                .map(ParticipantVue::de)
                .toList();
    }

    public ParticipantVue modifier(Long id, ParticipantModif saisie) {
        Participant p = participants.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Participant"));
        String email = normaliser(saisie.email());
        if (!email.equals(p.getEmail())) {
            verifierEmailLibre(email);
            p.setEmail(email);
            p.getUtilisateur().setUsername(email);
        }
        p.setNom(saisie.nom().trim());
        p.setPrenom(saisie.prenom().trim());
        p.setTypeBac(saisie.typeBac());
        p.setDistanceKm(saisie.distanceKm());
        p.setTransport(saisie.transport());
        p.setConfirme(saisie.confirme());
        p.setPresent(saisie.present());
        return ParticipantVue.de(p);
    }

    /** Valide d'un coup toutes les inscriptions en attente. */
    public void confirmerTous() {
        participants.findAll().forEach(p -> p.setConfirme(true));
    }

    /** Efface le participant et toutes ses données (droit à l'effacement du RGPD). */
    public void supprimer(Long id) {
        Participant p = participants.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Participant"));
        inscriptions.deleteByParticipantId(id);
        reponses.deleteByParticipantId(id);
        commentaires.deleteByParticipantId(id);
        participants.delete(p);
    }

    /** Retrouve le participant à partir de l'identifiant en session. */
    @Transactional(readOnly = true)
    public Participant parUsername(String username) {
        return participants.findByUtilisateurUsername(username)
                .orElseThrow(() -> ErreurMetier.introuvable("Participant"));
    }

    private void verifierEmailLibre(String email) {
        if (utilisateurs.existsByUsername(email)) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Un compte existe déjà avec cet email");
        }
    }

    private String normaliser(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
