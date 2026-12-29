package fr.mmi.jpo.controleur;

import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Réservé au rôle ADMIN (voir SecuriteConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminControleur {
    private final ParticipantService participants;
    private final StatistiqueService statistiques;
    private final EvenementService evenements;
    private final CompteService comptes;

    public AdminControleur(ParticipantService participants, StatistiqueService statistiques,
                           EvenementService evenements, CompteService comptes) {
        this.participants = participants;
        this.statistiques = statistiques;
        this.evenements = evenements;
        this.comptes = comptes;
    }

    @GetMapping("/statistiques")
    public Statistiques statistiques() {
        return statistiques.calculer();
    }

    @GetMapping("/participants")
    public List<ParticipantVue> participants(@RequestParam(name = "recherche", required = false) String recherche) {
        return participants.rechercher(recherche);
    }

    @PutMapping("/participants/{id}")
    public ParticipantVue modifier(@PathVariable("id") Long id, @Valid @RequestBody ParticipantModif saisie) {
        return participants.modifier(id, saisie);
    }

    @DeleteMapping("/participants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        participants.supprimer(id);
    }

    @DeleteMapping("/commentaires/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCommentaire(@PathVariable("id") Long id) {
        evenements.supprimerCommentaire(id);
    }

    @PostMapping("/participants/confirmation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmerTous() {
        participants.confirmerTous();
    }

    // --- Comptes ---

    @GetMapping("/comptes")
    public List<CompteVue> comptes() {
        return comptes.lister();
    }

    @PostMapping("/comptes")
    @ResponseStatus(HttpStatus.CREATED)
    public CompteVue creerAdmin(@Valid @RequestBody NouvelAdmin saisie) {
        return comptes.creerAdmin(saisie);
    }

    @PutMapping("/comptes/{id}")
    public CompteVue changerRole(@PathVariable("id") Long id, @Valid @RequestBody RoleSaisie saisie, Principal moi) {
        return comptes.changerRole(id, saisie.role(), moi.getName());
    }

    @DeleteMapping("/comptes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCompte(@PathVariable("id") Long id, Principal moi) {
        comptes.supprimer(id, moi.getName());
    }

    // --- Exports pour tableur ---

    @GetMapping("/presents.csv")
    public ResponseEntity<byte[]> exporterPresents() {
        Csv csv = new Csv().ligne("Nom", "Prénom", "Email", "Bac", "Distance (km)", "Transport");
        for (ParticipantVue p : participants.rechercher(null)) {
            if (p.present()) {
                csv.ligne(p.nom(), p.prenom(), p.email(), p.typeBac(), p.distanceKm(), p.transport());
            }
        }
        return fichier("presents-jpo.csv", csv);
    }

    @GetMapping("/rapport.csv")
    public ResponseEntity<byte[]> exporterRapport() {
        Statistiques s = statistiques.calculer();
        Csv csv = new Csv().ligne("Rubrique", "Libellé", "Total")
                .ligne("Général", "Inscrits", s.inscrits())
                .ligne("Général", "Inscriptions confirmées", s.confirmes())
                .ligne("Général", "Présents", s.presents())
                .ligne("Général", "Note moyenne sur 5", String.format(Locale.FRANCE, "%.1f", s.noteMoyenne()));
        ajouter(csv, "Réservations par événement", s.parEvenement());
        ajouter(csv, "Type de bac", s.parBac());
        ajouter(csv, "Transport", s.parTransport());
        ajouter(csv, "Distance", s.parDistance());
        s.qcm().forEach(q -> ajouter(csv, q.intitule(), q.resultats()));
        return fichier("rapport-jpo.csv", csv);
    }

    private void ajouter(Csv csv, String rubrique, List<Ligne> lignes) {
        lignes.forEach(l -> csv.ligne(rubrique, l.libelle(), l.total()));
    }

    private ResponseEntity<byte[]> fichier(String nom, Csv csv) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nom)
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .body(csv.octets());
    }
}
