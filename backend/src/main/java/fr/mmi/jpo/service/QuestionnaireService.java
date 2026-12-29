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

    public QuestionnaireService(QuestionDepot questions, ReponseDepot reponses, ParticipantService participants) {
        this.questions = questions;
        this.reponses = reponses;
        this.participants = participants;
    }

    @Transactional(readOnly = true)
    public List<QuestionVue> lister() {
        return questions.findAll().stream()
                .map(q -> new QuestionVue(q.getId(), q.getIntitule(),
                        q.getChoix().stream().map(c -> new ChoixVue(c.getId(), c.getLibelle())).toList()))
                .toList();
    }

    /** Enregistre les réponses d'un participant. Il ne peut répondre qu'une fois. */
    public void repondre(String username, Map<Long, Long> choixParQuestion) {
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
