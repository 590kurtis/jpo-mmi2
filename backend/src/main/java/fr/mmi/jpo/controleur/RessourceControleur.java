package fr.mmi.jpo.controleur;

import fr.mmi.jpo.depot.RessourceDepot;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.Ressource;
import fr.mmi.jpo.service.ErreurMetier;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ressources")
public class RessourceControleur {
    private final RessourceDepot depot;

    public RessourceControleur(RessourceDepot depot) {
        this.depot = depot;
    }

    @GetMapping
    public List<RessourceVue> lister() {
        return depot.findAll().stream().map(RessourceVue::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RessourceVue creer(@Valid @RequestBody RessourceSaisie saisie) {
        return enregistrer(new Ressource(), saisie);
    }

    @PutMapping("/{id}")
    public RessourceVue modifier(@PathVariable("id") Long id, @Valid @RequestBody RessourceSaisie saisie) {
        return enregistrer(depot.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Ressource")), saisie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        depot.deleteById(id);
    }

    private RessourceVue enregistrer(Ressource r, RessourceSaisie saisie) {
        r.setTitre(saisie.titre().trim());
        r.setType(saisie.type());
        r.setUrl(saisie.url().trim());
        return RessourceVue.de(depot.save(r));
    }
}
