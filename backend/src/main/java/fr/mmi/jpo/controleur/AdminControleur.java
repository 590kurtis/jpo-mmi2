package fr.mmi.jpo.controleur;

import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.service.*;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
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

    public AdminControleur(ParticipantService participants, StatistiqueService statistiques, EvenementService evenements) {
        this.participants = participants;
        this.statistiques = statistiques;
        this.evenements = evenements;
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

    /** Liste des présents, à ouvrir dans un tableur. */
    @GetMapping("/presents.csv")
    public ResponseEntity<byte[]> exporterPresents() {
        // \uFEFF aide Excel à reconnaître les accents.
        StringBuilder csv = new StringBuilder("\uFEFFNom;Prénom;Email;Bac;Distance (km);Transport\n");
        for (ParticipantVue p : participants.rechercher(null)) {
            if (p.present()) {
                csv.append(cellule(p.nom())).append(';').append(cellule(p.prenom())).append(';')
                   .append(cellule(p.email())).append(';').append(cellule(p.typeBac())).append(';')
                   .append(p.distanceKm()).append(';').append(cellule(p.transport())).append('\n');
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=presents-jpo.csv")
                .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8")
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Entoure de guillemets, et neutralise les textes qu'un tableur prendrait pour une formule. */
    private String cellule(String texte) {
        String sur = !texte.isEmpty() && "=+-@".indexOf(texte.charAt(0)) >= 0 ? "'" + texte : texte;
        return '"' + sur.replace("\"", "\"\"") + '"';
    }
}
