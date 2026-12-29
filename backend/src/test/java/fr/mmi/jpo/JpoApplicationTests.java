package fr.mmi.jpo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.mmi.jpo.depot.EvenementDepot;
import fr.mmi.jpo.modele.Evenement;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Tests d'intégration : ils traversent sécurité, contrôleurs, services et base de données. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class JpoApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired EvenementDepot evenements;

    private static final String LEA = """
            {"nom":"Martin","prenom":"Léa","email":"%s","motDePasse":"%s",
             "typeBac":"Général","distanceKm":12,"transport":"Train"}""";

    private static final String AVIS = "{\"texte\":\"Très clair\",\"note\":5}";

    private void inscrire(String email, String mdp, int statutAttendu) throws Exception {
        mvc.perform(post("/api/auth/inscription").with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(LEA.formatted(email, mdp)))
           .andExpect(status().is(statutAttendu));
    }

    @Test
    void leProgrammeEstPublic() throws Exception {
        mvc.perform(get("/api/evenements")).andExpect(status().isOk())
           .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void lAdministrationEstProtegee() throws Exception {
        mvc.perform(get("/api/admin/participants")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/participants").with(user("x").roles("VISITEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/participants").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
    }

    @Test
    void lInscriptionRefuseEmailInvalideMotDePasseCourtEtDoublon() throws Exception {
        inscrire("pas-un-email", "motdepasse1", 400);
        inscrire("lea@exemple.fr", "court", 400);
        inscrire("lea@exemple.fr", "motdepasse1", 201);
        inscrire("lea@exemple.fr", "motdepasse1", 409);
    }

    @Test
    void laConnexionVerifieLeMotDePasse() throws Exception {
        String corps = "{\"username\":\"admin\",\"motDePasse\":\"%s\"}";
        mvc.perform(post("/api/auth/connexion").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(corps.formatted("faux"))).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/connexion").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(corps.formatted("admin-de-test"))).andExpect(status().isOk())
           .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void lItineraireRefuseDeuxEvenementsEnMemeTemps() throws Exception {
        inscrire("lea@exemple.fr", "motdepasse1", 201);
        var liste = evenements.findAllByOrderByDebutAsc();
        var lea = user("lea@exemple.fr").roles("VISITEUR");
        // 11h00-12h00 puis 11h30-12h00 : conflit.
        mvc.perform(post("/api/itineraire/" + liste.get(1).getId()).with(lea).with(csrf())).andExpect(status().isNoContent());
        mvc.perform(post("/api/itineraire/" + liste.get(2).getId()).with(lea).with(csrf())).andExpect(status().isConflict());
        mvc.perform(get("/api/itineraire").with(lea)).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void uneModificationSansJetonCsrfEstRefusee() throws Exception {
        mvc.perform(post("/api/evenements").with(user("admin").roles("ADMIN"))
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
    }

    @Test
    void lesEssaisDeMotDePasseSontLimites() throws Exception {
        String corps = "{\"username\":\"inconnu\",\"motDePasse\":\"faux\"}";
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/connexion").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                    .content(corps)).andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/connexion").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(corps)).andExpect(status().isTooManyRequests());
    }

    @Test
    void lesAvisEtLeQuestionnaireSontFermesAvantLaJpo() throws Exception {
        inscrire("lea@exemple.fr", "motdepasse1", 201);
        var lea = user("lea@exemple.fr").roles("VISITEUR");
        Evenement e = evenements.findAllByOrderByDebutAsc().get(0);
        e.setDebut(LocalDateTime.now().plusDays(10));
        e.setFin(LocalDateTime.now().plusDays(11));
        evenements.findAll().stream().filter(x -> x != e).forEach(x -> x.setDebut(LocalDateTime.now().plusDays(20)));
        mvc.perform(post("/api/evenements/" + e.getId() + "/commentaires").with(lea).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(AVIS)).andExpect(status().isConflict());
        mvc.perform(post("/api/questions/reponses").with(lea).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"reponses\":{\"1\":1}}")).andExpect(status().isConflict());
    }

    @Test
    void unSeulAvisParEvenement() throws Exception {
        inscrire("lea@exemple.fr", "motdepasse1", 201);
        var lea = user("lea@exemple.fr").roles("VISITEUR");
        Evenement e = evenements.findAllByOrderByDebutAsc().get(0);
        e.setDebut(LocalDateTime.now().minusDays(1)); // l'événement a déjà eu lieu
        String route = "/api/evenements/" + e.getId() + "/commentaires";
        mvc.perform(post(route).with(lea).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(AVIS)).andExpect(status().isCreated());
        mvc.perform(post(route).with(lea).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(AVIS)).andExpect(status().isConflict());
    }

    @Test
    void seulLAdministrateurPublieUneAnnonce() throws Exception {
        String annonce = "{\"texte\":\"Atelier déplacé en salle 12\"}";
        mvc.perform(post("/api/annonces").with(user("x").roles("VISITEUR")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(annonce)).andExpect(status().isForbidden());
        mvc.perform(post("/api/annonces").with(user("admin").roles("ADMIN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(annonce)).andExpect(status().isCreated());
        mvc.perform(get("/api/annonces")).andExpect(jsonPath("$[0].texte").value("Atelier déplacé en salle 12"));
    }
}
