package fr.mmi.jpo.modele;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.ColumnDefault;

/** Personne inscrite à la JPO. */
@Entity
@Table(name = "participants")
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "type_bac", nullable = false, length = 40)
    private String typeBac;

    @Column(name = "distance_km", nullable = false)
    private int distanceKm;

    @Column(nullable = false, length = 40)
    private String transport;

    /** Inscription validée par l'administrateur. */
    @ColumnDefault("false")
    @Column(nullable = false)
    private boolean confirme;

    /** Coché par l'administrateur le jour J. */
    @Column(nullable = false)
    private boolean present;

    @Column(name = "date_inscription", nullable = false)
    private LocalDateTime dateInscription = LocalDateTime.now();

    /** Un participant possède un seul compte ; supprimer l'un supprime l'autre. */
    @OneToOne(optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id", unique = true)
    private Utilisateur utilisateur;

    public Long getId() { return id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTypeBac() { return typeBac; }
    public void setTypeBac(String typeBac) { this.typeBac = typeBac; }

    public int getDistanceKm() { return distanceKm; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }

    public String getTransport() { return transport; }
    public void setTransport(String transport) { this.transport = transport; }

    public boolean isConfirme() { return confirme; }
    public void setConfirme(boolean confirme) { this.confirme = confirme; }

    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }

    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }
}
