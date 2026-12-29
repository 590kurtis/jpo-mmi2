package fr.mmi.jpo.dto;

import fr.mmi.jpo.modele.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Objets échangés avec le front (DTO).
 * On n'envoie jamais les entités directement : le mot de passe, par exemple, ne sort pas du serveur.
 * Les annotations (@Email, @Size...) sont les contraintes vérifiées à la réception.
 */
public final class Dtos {
    private Dtos() { }

    // --- Comptes ---
    public record Connexion(@NotBlank String username, @NotBlank String motDePasse) { }

    /** confirme : l'inscription a-t-elle été validée par l'administrateur ? */
    public record Session(String username, String role, String prenom, boolean confirme) { }

    public record CompteVue(Long id, String username, String role) {
        public static CompteVue de(Utilisateur u) {
            return new CompteVue(u.getId(), u.getUsername(), u.getRole().name());
        }
    }

    public record NouvelAdmin(
            @NotBlank @Size(min = 3, max = 150) String username,
            @NotBlank @Size(min = 8, max = 72, message = "8 caractères minimum") String motDePasse) { }

    public record RoleSaisie(@NotNull Role role) { }

    public record NouveauParticipant(
            @NotBlank @Size(max = 80) String nom,
            @NotBlank @Size(max = 80) String prenom,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72, message = "8 caractères minimum") String motDePasse,
            @NotBlank @Size(max = 40) String typeBac,
            @NotNull @Min(0) @Max(20000) Integer distanceKm,
            @NotBlank @Size(max = 40) String transport) { }

    // --- Participants ---
    public record ParticipantVue(Long id, String nom, String prenom, String email, String typeBac,
                                 int distanceKm, String transport, boolean confirme, boolean present) {
        public static ParticipantVue de(Participant p) {
            return new ParticipantVue(p.getId(), p.getNom(), p.getPrenom(), p.getEmail(), p.getTypeBac(),
                    p.getDistanceKm(), p.getTransport(), p.isConfirme(), p.isPresent());
        }
    }

    public record ParticipantModif(
            @NotBlank @Size(max = 80) String nom,
            @NotBlank @Size(max = 80) String prenom,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 40) String typeBac,
            @NotNull @Min(0) @Max(20000) Integer distanceKm,
            @NotBlank @Size(max = 40) String transport,
            boolean confirme,
            boolean present) { }

    // --- Événements ---
    public record EvenementVue(Long id, String titre, String description, String lieu,
                               LocalDateTime debut, LocalDateTime fin, int places, long placesRestantes,
                               boolean avisOuverts) { }

    public record EvenementSaisie(
            @NotBlank @Size(max = 120) String titre,
            @NotBlank @Size(max = 1000) String description,
            @NotBlank @Size(max = 120) String lieu,
            @NotNull LocalDateTime debut,
            @NotNull LocalDateTime fin,
            @NotNull @Min(1) Integer places) { }

    // --- Ressources ---
    public record RessourceVue(Long id, String titre, String type, String url) {
        public static RessourceVue de(Ressource r) {
            return new RessourceVue(r.getId(), r.getTitre(), r.getType(), r.getUrl());
        }
    }

    public record RessourceSaisie(
            @NotBlank @Size(max = 120) String titre,
            @NotBlank @Size(max = 40) String type,
            @NotBlank @Size(max = 500)
            @Pattern(regexp = "https?://.+", message = "l'adresse doit commencer par http:// ou https://") String url) { }

    // --- Annonces ---
    public record AnnonceVue(Long id, String texte, LocalDateTime date) {
        public static AnnonceVue de(Annonce a) {
            return new AnnonceVue(a.getId(), a.getTexte(), a.getDate());
        }
    }

    public record AnnonceSaisie(@NotBlank @Size(max = 250) String texte) { }

    // --- Commentaires ---
    public record CommentaireVue(Long id, String auteur, String texte, int note, LocalDateTime date) {
        public static CommentaireVue de(Commentaire c) {
            return new CommentaireVue(c.getId(), c.getParticipant().getPrenom(), c.getTexte(), c.getNote(), c.getDate());
        }
    }

    public record CommentaireSaisie(@NotBlank @Size(max = 500) String texte, @NotNull @Min(1) @Max(5) Integer note) { }

    // --- QCM ---
    public record ChoixVue(Long id, String libelle) { }

    public record QuestionVue(Long id, String intitule, List<ChoixVue> choix) { }

    public record QuestionSaisie(
            @NotBlank @Size(max = 250) String intitule,
            @NotNull @Size(min = 2, max = 8, message = "entre 2 et 8 réponses possibles")
            List<@NotBlank @Size(max = 150) String> choix) { }

    /** Clé = id de la question, valeur = id du choix retenu. */
    public record ReponsesSaisie(@NotEmpty Map<Long, Long> reponses) { }

    // --- Statistiques ---
    public record Ligne(String libelle, long total) { }

    public record QuestionStat(String intitule, List<Ligne> resultats) { }

    public record Statistiques(long inscrits, long confirmes, long presents, double noteMoyenne,
                               List<Ligne> parTransport, List<Ligne> parBac, List<Ligne> parDistance,
                               List<Ligne> parEvenement, List<QuestionStat> qcm) { }
}
