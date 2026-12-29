package fr.mmi.jpo.modele;

import jakarta.persistence.*;

/** Choix retenu par un participant : une seule réponse par question. */
@Entity
@Table(name = "reponses",
        uniqueConstraints = @UniqueConstraint(columnNames = {"participant_id", "question_id"}))
public class Reponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "participant_id")
    private Participant participant;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private Question question;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "choix_id")
    private Choix choix;

    public Long getId() { return id; }

    public Participant getParticipant() { return participant; }
    public void setParticipant(Participant participant) { this.participant = participant; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Choix getChoix() { return choix; }
    public void setChoix(Choix choix) { this.choix = choix; }
}
