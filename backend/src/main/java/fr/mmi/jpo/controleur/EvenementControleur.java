package fr.mmi.jpo.controleur;

import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.service.EvenementService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Événements, itinéraire personnel et commentaires. */
@RestController
@RequestMapping("/api")
public class EvenementControleur {
    private final EvenementService service;

    public EvenementControleur(EvenementService service) {
        this.service = service;
    }

    @GetMapping("/evenements")
    public List<EvenementVue> lister() {
        return service.lister();
    }

    @PostMapping("/evenements")
    @ResponseStatus(HttpStatus.CREATED)
    public EvenementVue creer(@Valid @RequestBody EvenementSaisie saisie) {
        return service.creer(saisie);
    }

    @PutMapping("/evenements/{id}")
    public EvenementVue modifier(@PathVariable("id") Long id, @Valid @RequestBody EvenementSaisie saisie) {
        return service.modifier(id, saisie);
    }

    @DeleteMapping("/evenements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }

    @GetMapping("/evenements/{id}/commentaires")
    public List<CommentaireVue> commentaires(@PathVariable("id") Long id) {
        return service.commentaires(id);
    }

    @PostMapping("/evenements/{id}/commentaires")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentaireVue commenter(@PathVariable("id") Long id, @Valid @RequestBody CommentaireSaisie saisie, Principal moi) {
        return service.commenter(moi.getName(), id, saisie);
    }

    @GetMapping("/itineraire")
    public List<EvenementVue> itineraire(Principal moi) {
        return service.itineraire(moi.getName());
    }

    @PostMapping("/itineraire/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ajouter(@PathVariable("id") Long id, Principal moi) {
        service.ajouterEtape(moi.getName(), id);
    }

    @DeleteMapping("/itineraire/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirer(@PathVariable("id") Long id, Principal moi) {
        service.retirerEtape(moi.getName(), id);
    }
}
