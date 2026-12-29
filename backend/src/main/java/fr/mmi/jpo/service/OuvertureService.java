package fr.mmi.jpo.service;

import fr.mmi.jpo.depot.EvenementDepot;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Décide si les visiteurs peuvent donner leur avis : pas avant d'avoir vu l'événement. */
@Service
public class OuvertureService {
    private final boolean modeDemo;
    private final EvenementDepot evenements;

    public OuvertureService(@Value("${jpo.mode-demo:false}") boolean modeDemo, EvenementDepot evenements) {
        this.modeDemo = modeDemo;
        this.evenements = evenements;
    }

    /** En mode démo, tout est ouvert : utile pour montrer le site avant la JPO. */
    public boolean estOuvert(LocalDateTime debut) {
        return modeDemo || !LocalDateTime.now(ZoneId.of("Europe/Paris")).isBefore(debut);
    }

    /** Le questionnaire ouvre avec le premier événement. */
    public boolean questionnaireOuvert() {
        return evenements.findAllByOrderByDebutAsc().stream().findFirst()
                .map(e -> estOuvert(e.getDebut())).orElse(modeDemo);
    }
}
