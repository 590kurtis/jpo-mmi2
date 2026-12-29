package fr.mmi.jpo.controleur;

import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.service.QuestionnaireService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
public class QuestionnaireControleur {
    private final QuestionnaireService service;

    public QuestionnaireControleur(QuestionnaireService service) {
        this.service = service;
    }

    @GetMapping
    public List<QuestionVue> lister() {
        return service.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuestionVue creer(@Valid @RequestBody QuestionSaisie saisie) {
        return service.creer(saisie);
    }

    @PutMapping("/{id}")
    public QuestionVue modifier(@PathVariable("id") Long id, @Valid @RequestBody QuestionSaisie saisie) {
        return service.modifier(id, saisie);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }

    @PostMapping("/reponses")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void repondre(@Valid @RequestBody ReponsesSaisie saisie, Principal moi) {
        service.repondre(moi.getName(), saisie.reponses());
    }
}
