package fr.mmi.jpo.modele;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Message publié en direct pendant la JPO : retard, changement de salle... */
@Entity
@Table(name = "annonces")
public class Annonce {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 250)
    private String texte;

    @Column(name = "date_annonce", nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    public Long getId() { return id; }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
}
