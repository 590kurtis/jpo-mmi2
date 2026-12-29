package fr.mmi.jpo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.mmi.jpo.depot.EvenementDepot;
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
}
