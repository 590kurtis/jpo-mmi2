package fr.mmi.jpo.service;

import fr.mmi.jpo.depot.*;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.*;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class QuestionnaireService {
    private final QuestionDepot questions;
    private final ReponseDepot reponses;
    private final ParticipantService participants;
    private final OuvertureService ouverture;

    public QuestionnaireService(QuestionDepot questions, ReponseDepot reponses,
                                ParticipantService participants, OuvertureService ouverture) {
        this.questions = questions;
        this.reponses = reponses;
        this.participants = participants;
        this.ouverture = ouverture;
    }

    @Transactional(readOnly = true)
    public List<QuestionVue> lister() {
        return questions.findAll().stream()
                .map(this::vue)
                .toList();
    }

    public QuestionVue creer(QuestionSaisie saisie) {
        return enregistrer(new Question(), saisie);
    }

    /** Une question à laquelle on a déjà répondu ne change plus, sinon les statistiques seraient fausses. */
    public QuestionVue modifier(Long id, QuestionSaisie saisie) {
        Question q = questions.findById(id).orElseThrow(() -> ErreurMetier.introuvable("Question"));
        if (reponses.existsByQuestionId(id)) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Des visiteurs ont déjà répondu : supprimez la question et créez-en une autre");
        }
        return enregistrer(q, saisie);
    }

    public void supprimer(Long id) {
        reponses.deleteByQuestionId(id);
        questions.deleteById(id);
    }

    private QuestionVue enregistrer(Question q, QuestionSaisie saisie) {
        q.setIntitule(saisie.intitule().trim());
        q.getChoix().clear();
        for (String libelle : saisie.choix()) {
            Choix c = new Choix();
            c.setLibelle(libelle.trim());
            c.setQuestion(q);
            q.getChoix().add(c);
        }
        return vue(questions.saveAndFlush(q));
    }

    private QuestionVue vue(Question q) {
        return new QuestionVue(q.getId(), q.getIntitule(),
                q.getChoix().stream().map(c -> new ChoixVue(c.getId(), c.getLibelle())).toList());
    }

    /** Enregistre les réponses d'un participant. Il ne peut répondre qu'une fois. */
    public void repondre(String username, Map<Long, Long> choixParQuestion) {
        if (!ouverture.questionnaireOuvert()) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Le questionnaire ouvrira le jour de la JPO");
        }
        Participant p = participants.parUsername(username);
        if (reponses.existsByParticipantId(p.getId())) {
            throw new ErreurMetier(HttpStatus.CONFLICT, "Vous avez déjà répondu, merci !");
        }
        for (Question q : questions.findAll()) {
            Long choixId = choixParQuestion.get(q.getId());
            Choix choix = q.getChoix().stream().filter(c -> c.getId().equals(choixId)).findFirst()
                    .orElseThrow(() -> new ErreurMetier(HttpStatus.BAD_REQUEST, "Merci de répondre à toutes les questions"));
            Reponse r = new Reponse();
            r.setParticipant(p);
            r.setQuestion(q);
            r.setChoix(choix);
            reponses.save(r);
        }
    }
}
