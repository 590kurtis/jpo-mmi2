package fr.mmi.jpo;

import fr.mmi.jpo.depot.*;
import fr.mmi.jpo.modele.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Au premier démarrage : crée le compte administrateur, des ressources et des événements d'exemple. */
@Component
public class DonneesInitiales implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DonneesInitiales.class);

    private final UtilisateurDepot utilisateurs;
    private final EvenementDepot evenements;
    private final QuestionDepot questions;
    private final RessourceDepot ressources;
    private final PasswordEncoder encodeur;
    private final String motDePasseAdmin;
    private final LocalDate dateJpo;

    public DonneesInitiales(UtilisateurDepot utilisateurs, EvenementDepot evenements, QuestionDepot questions,
                            RessourceDepot ressources,
                            PasswordEncoder encodeur,
                            @Value("${jpo.admin.mot-de-passe:}") String motDePasseAdmin,
                            @Value("${jpo.date}") String dateJpo) {
        this.utilisateurs = utilisateurs;
        this.evenements = evenements;
        this.questions = questions;
        this.ressources = ressources;
        this.encodeur = encodeur;
        this.motDePasseAdmin = motDePasseAdmin;
        this.dateJpo = LocalDate.parse(dateJpo);
    }

    @Override
    public void run(String... args) {
        if (!utilisateurs.existsByRole(Role.ADMIN)) {
            creerAdmin();
        }
        if (evenements.count() == 0) {
            evenement("Présentation de la formation", "Le BUT MMI en trois ans : parcours, projets et débouchés.", "Amphithéâtre", 10, 0, 45, 120);
            evenement("Atelier développement web", "Créez votre première page avec des étudiants.", "Salle informatique", 11, 0, 60, 20);
            evenement("Visite du studio audiovisuel", "Plateau, régie et montage.", "Studio", 11, 30, 30, 15);
            evenement("Atelier création graphique", "De l'idée à l'affiche, en une heure.", "Salle de création", 14, 0, 60, 20);
            evenement("Rencontre avec les étudiants", "Posez toutes vos questions sur la vie en MMI.", "Hall", 15, 30, 60, 50);
        }
        if (ressources.count() == 0) {
            ressource("Brochure du BUT MMI (PDF)", "Brochure", "https://iut.univ-gustave-eiffel.fr/fileadmin/redaction/IUT/BUT_MMI.pdf");
            ressource("Une journée à l'université en caméra embarquée", "Vidéo", "https://www.youtube.com/watch?v=FvcgVFvmEko");
            ressource("La JPO sur le site de l'université", "Autre", "https://www.univ-gustave-eiffel.fr/la-formation/jpo");
        }
        if (questions.count() == 0) {
            question("Comment avez-vous connu la JPO ?", "Parcoursup", "Lycée ou salon", "Réseaux sociaux", "Bouche-à-oreille");
            question("La visite vous a-t-elle été utile ?", "Très utile", "Plutôt utile", "Peu utile", "Inutile");
            question("Envisagez-vous de candidater en MMI ?", "Oui", "Peut-être", "Non", "Je suis accompagnateur");
        }
    }

    private void creerAdmin() {
        boolean aGenerer = motDePasseAdmin.isBlank();
        String motDePasse = aGenerer ? UUID.randomUUID().toString().substring(0, 13) : motDePasseAdmin;
        Utilisateur admin = new Utilisateur();
        admin.setUsername("admin");
        admin.setMotDePasse(encodeur.encode(motDePasse));
        admin.setRole(Role.ADMIN);
        utilisateurs.save(admin);
        if (aGenerer) {
            log.warn("Compte administrateur créé. Identifiant : admin / mot de passe : {}", motDePasse);
        }
    }

    private void evenement(String titre, String description, String lieu, int heure, int minute, int duree, int places) {
        LocalDateTime debut = dateJpo.atTime(heure, minute);
        Evenement e = new Evenement();
        e.setTitre(titre);
        e.setDescription(description);
        e.setLieu(lieu);
        e.setDebut(debut);
        e.setFin(debut.plusMinutes(duree));
        e.setPlaces(places);
        evenements.save(e);
    }

    private void ressource(String titre, String type, String url) {
        Ressource r = new Ressource();
        r.setTitre(titre);
        r.setType(type);
        r.setUrl(url);
        ressources.save(r);
    }

    private void question(String intitule, String... libelles) {
        Question q = new Question();
        q.setIntitule(intitule);
        for (String libelle : libelles) {
            Choix c = new Choix();
            c.setLibelle(libelle);
            c.setQuestion(q);
            q.getChoix().add(c);
        }
        questions.save(q);
    }
}
