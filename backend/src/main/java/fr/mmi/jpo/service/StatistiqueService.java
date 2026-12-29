package fr.mmi.jpo.service;

import fr.mmi.jpo.depot.*;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.*;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Chiffres du tableau de bord administrateur. */
@Service
@Transactional(readOnly = true)
public class StatistiqueService {
    private final ParticipantDepot participants;
    private final EvenementDepot evenements;
    private final InscriptionDepot inscriptions;
    private final CommentaireDepot commentaires;
    private final QuestionDepot questions;
    private final ReponseDepot reponses;

    public StatistiqueService(ParticipantDepot participants, EvenementDepot evenements,
                              InscriptionDepot inscriptions, CommentaireDepot commentaires,
                              QuestionDepot questions, ReponseDepot reponses) {
        this.participants = participants;
        this.evenements = evenements;
        this.inscriptions = inscriptions;
        this.commentaires = commentaires;
        this.questions = questions;
        this.reponses = reponses;
    }

    public Statistiques calculer() {
        List<Participant> tous = participants.findAll();
        long confirmes = tous.stream().filter(Participant::isConfirme).count();
        long presents = tous.stream().filter(Participant::isPresent).count();
        double note = commentaires.findAll().stream().mapToInt(Commentaire::getNote).average().orElse(0);

        List<Ligne> parEvenement = evenements.findAllByOrderByDebutAsc().stream()
                .map(e -> new Ligne(e.getTitre(), inscriptions.countByEvenementId(e.getId()))).toList();

        List<QuestionStat> qcm = questions.findAll().stream()
                .map(q -> new QuestionStat(q.getIntitule(), q.getChoix().stream()
                        .map(c -> new Ligne(c.getLibelle(), reponses.countByChoixId(c.getId()))).toList()))
                .toList();

        return new Statistiques(tous.size(), confirmes, presents, note,
                compter(tous, Participant::getTransport),
                compter(tous, Participant::getTypeBac),
                compter(tous, p -> tranche(p.getDistanceKm())),
                parEvenement, qcm);
    }

    /** Regroupe les participants selon un critère, du groupe le plus nombreux au plus petit. */
    private List<Ligne> compter(List<Participant> liste, Function<Participant, String> critere) {
        Map<String, Long> totaux = liste.stream().collect(Collectors.groupingBy(critere, Collectors.counting()));
        return totaux.entrySet().stream()
                .map(e -> new Ligne(e.getKey(), e.getValue()))
                .sorted((a, b) -> Long.compare(b.total(), a.total()))
                .toList();
    }

    private String tranche(int km) {
        if (km < 10) return "Moins de 10 km";
        if (km < 30) return "10 à 29 km";
        if (km < 100) return "30 à 99 km";
        return "100 km et plus";
    }
}
