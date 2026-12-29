package fr.mmi.jpo.service;

import fr.mmi.jpo.depot.*;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Événements, itinéraires des participants et commentaires. */
@Service
@Transactional
public class EvenementService {
    private final EvenementDepot evenements;
    private final InscriptionDepot inscriptions;
    private final CommentaireDepot commentaires;
    private final ParticipantService participants;
    private final OuvertureService ouverture;

    public EvenementService(EvenementDepot evenements, InscriptionDepot inscriptions,
                            CommentaireDepot commentaires, ParticipantService participants,
                            OuvertureService ouverture) {
        this.evenements = evenements;
        this.inscriptions = inscriptions;
        this.commentaires = commentaires;
        this.participants = participants;
        this.ouverture = ouverture;
    }

    @Transactional(readOnly = true)
    public List<EvenementVue> lister() {
        return evenements.findAllByOrderByDebutAsc().stream().map(this::vue).toList();
    }

    public EvenementVue creer(EvenementSaisie saisie) {
        return enregistrer(new Evenement(), saisie);
    }

    public EvenementVue modifier(Long id, EvenementSaisie saisie) {
        return enregistrer(trouver(id), saisie);
    }

    public void supprimer(Long id) {
        Evenement e = trouver(id);
        inscriptions.deleteByEvenementId(id);
        commentaires.deleteByEvenementId(id);
        evenements.delete(e);
    }

    // --- Itinéraire ---

    @Transactional(readOnly = true)
    public List<EvenementVue> itineraire(String username) {
        Participant p = participants.parUsername(username);
        return inscriptions.findByParticipantIdOrderByEvenementDebutAsc(p.getId()).stream()
                .map(i -> vue(i.getEvenement())).toList();
    }

    /** Ajoute une étape si elle n'est pas déjà choisie, s'il reste des places et si l'horaire est libre. */
    public void ajouterEtape(String username, Long evenementId) {
        Evenement e = evenements.verrouiller(evenementId).orElseThrow(() -> ErreurMetier.introuvable("Événement"));
        Participant p = participants.parUsername(username);
        if (inscriptions.existsByParticipantIdAndEvenementId(p.getId(), evenementId)) {
            return;
        }
        if (inscriptions.countByEvenementId(evenementId) >= e.getPlaces()) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Cet événement est complet");
        }
        for (Inscription i : inscriptions.findByParticipantIdOrderByEvenementDebutAsc(p.getId())) {
            Evenement autre = i.getEvenement();
            // Deux créneaux se chevauchent si chacun commence avant la fin de l'autre.
            if (e.getDebut().isBefore(autre.getFin()) && autre.getDebut().isBefore(e.getFin())) {
                throw new ErreurMetier(HttpStatus.CONFLICT, "Horaire déjà pris par « " + autre.getTitre() + " »");
            }
        }
        Inscription nouvelle = new Inscription();
        nouvelle.setParticipant(p);
        nouvelle.setEvenement(e);
        inscriptions.save(nouvelle);
    }

    public void retirerEtape(String username, Long evenementId) {
        inscriptions.deleteByParticipantIdAndEvenementId(participants.parUsername(username).getId(), evenementId);
    }

    // --- Commentaires ---

    @Transactional(readOnly = true)
    public List<CommentaireVue> commentaires(Long evenementId) {
        trouver(evenementId); // 404 si l'événement n'existe pas
        return commentaires.findByEvenementIdOrderByDateDesc(evenementId).stream().map(CommentaireVue::de).toList();
    }

    /** Un seul avis par personne et par événement, une fois l'événement commencé. */
    public CommentaireVue commenter(String username, Long evenementId, CommentaireSaisie saisie) {
        Participant p = participants.parUsername(username);
        Evenement e = trouver(evenementId);
        if (!ouverture.estOuvert(e.getDebut())) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Les avis ouvriront au début de l'événement");
        }
        if (commentaires.existsByParticipantIdAndEvenementId(p.getId(), evenementId)) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Vous avez déjà donné votre avis sur cet événement");
        }
        Commentaire c = new Commentaire();
        c.setParticipant(p);
        c.setEvenement(e);
        c.setTexte(saisie.texte().trim());
        c.setNote(saisie.note());
        return CommentaireVue.de(commentaires.save(c));
    }

    public void supprimerCommentaire(Long id) {
        commentaires.deleteById(id);
    }

    // --- Outils ---

    private Evenement trouver(Long id) {
        return evenements.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Événement"));
    }

    private EvenementVue enregistrer(Evenement e, EvenementSaisie saisie) {
        if (!saisie.fin().isAfter(saisie.debut())) {
            throw new ErreurMetier(HttpStatus.BAD_REQUEST, "La fin doit être après le début");
        }
        e.setTitre(saisie.titre().trim());
        e.setDescription(saisie.description().trim());
        e.setLieu(saisie.lieu().trim());
        e.setDebut(saisie.debut());
        e.setFin(saisie.fin());
        e.setPlaces(saisie.places());
        return vue(evenements.save(e));
    }

    private EvenementVue vue(Evenement e) {
        long restantes = Math.max(0, e.getPlaces() - inscriptions.countByEvenementId(e.getId()));
        return new EvenementVue(e.getId(), e.getTitre(), e.getDescription(), e.getLieu(),
                e.getDebut(), e.getFin(), e.getPlaces(), restantes, ouverture.estOuvert(e.getDebut()));
    }
}
