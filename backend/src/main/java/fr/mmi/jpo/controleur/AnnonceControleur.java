package fr.mmi.jpo.controleur;

import fr.mmi.jpo.depot.AnnonceDepot;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.Annonce;
import fr.mmi.jpo.service.ErreurMetier;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Annonces en direct. Le front relit la liste toutes les 15 secondes. */
@RestController
@RequestMapping("/api/annonces")
public class AnnonceControleur {
    private final AnnonceDepot depot;

    public AnnonceControleur(AnnonceDepot depot) {
        this.depot = depot;
    }

    @GetMapping
    public List<AnnonceVue> lister() {
        return depot.findAllByOrderByDateDesc().stream().map(AnnonceVue::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnnonceVue publier(@Valid @RequestBody AnnonceSaisie saisie) {
        return enregistrer(new Annonce(), saisie);
    }

    @PutMapping("/{id}")
    public AnnonceVue modifier(@PathVariable("id") Long id, @Valid @RequestBody AnnonceSaisie saisie) {
        return enregistrer(depot.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Annonce")), saisie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        depot.deleteById(id);
    }

    private AnnonceVue enregistrer(Annonce a, AnnonceSaisie saisie) {
        a.setTexte(saisie.texte().trim());
        return AnnonceVue.de(depot.save(a));
    }
}
