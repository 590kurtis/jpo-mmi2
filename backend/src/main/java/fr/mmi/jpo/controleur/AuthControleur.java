package fr.mmi.jpo.controleur;

import fr.mmi.jpo.depot.ParticipantDepot;
import fr.mmi.jpo.dto.Dtos.*;
import fr.mmi.jpo.modele.Participant;
import fr.mmi.jpo.securite.LimiteConnexion;
import fr.mmi.jpo.service.ErreurMetier;
import fr.mmi.jpo.service.ParticipantService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Locale;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControleur {
    private final AuthenticationManager authentification;
    private final ParticipantService participants;
    private final ParticipantDepot depot;
    private final LimiteConnexion limite;
    private final HttpSessionSecurityContextRepository sessions = new HttpSessionSecurityContextRepository();

    public AuthControleur(AuthenticationManager authentification, ParticipantService participants,
                          ParticipantDepot depot, LimiteConnexion limite) {
        this.authentification = authentification;
        this.participants = participants;
        this.depot = depot;
        this.limite = limite;
    }

    @PostMapping("/inscription")
    @ResponseStatus(HttpStatus.CREATED)
    public Session inscription(@Valid @RequestBody NouveauParticipant saisie,
                               HttpServletRequest requete, HttpServletResponse reponse) {
        Participant p = participants.inscrire(saisie);
        return ouvrirSession(p.getEmail(), saisie.motDePasse(), requete, reponse);
    }

    @PostMapping("/connexion")
    public Session connexion(@Valid @RequestBody Connexion saisie,
                             HttpServletRequest requete, HttpServletResponse reponse) {
        String username = saisie.username().trim().toLowerCase(Locale.ROOT);
        // On compte les erreurs par compte et par adresse, pour ne pas bloquer le vrai propriétaire.
        String cle = username + "|" + requete.getRemoteAddr();
        if (limite.estBloque(cle)) {
            throw new ErreurMetier(HttpStatus.TOO_MANY_REQUESTS, "Trop d'essais. Réessayez dans 5 minutes.");
        }
        try {
            Session session = ouvrirSession(username, saisie.motDePasse(), requete, reponse);
            limite.succes(cle);
            return session;
        } catch (AuthenticationException e) {
            limite.echec(cle);
            throw e;
        }
    }

    @PostMapping("/deconnexion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deconnexion(HttpServletRequest requete) {
        fermerSession(requete);
    }

    /** Dit au front qui est connecté ; réponse vide (204) si personne ne l'est. */
    @GetMapping("/moi")
    public ResponseEntity<Session> moi(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(decrire(auth));
    }

    /** Droit à l'effacement : le visiteur supprime lui-même ses données. */
    @DeleteMapping("/compte")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCompte(Principal moi, HttpServletRequest requete) {
        participants.supprimer(participants.parUsername(moi.getName()).getId());
        fermerSession(requete);
    }

    /** Les trois étapes demandées dans l'activité 2. */
    private Session ouvrirSession(String username, String motDePasse,
                                  HttpServletRequest requete, HttpServletResponse reponse) {
        // 1. Vérifier l'identifiant et le mot de passe (exception si l'un des deux est faux).
        Authentication auth = authentification.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(username, motDePasse));

        // 2. Le rôle (ADMIN ou VISITEUR) est contenu dans auth.
        SecurityContext contexte = SecurityContextHolder.createEmptyContext();
        contexte.setAuthentication(auth);
        SecurityContextHolder.setContext(contexte);

        // 3. Mettre à jour la session, avec un nouvel identifiant pour éviter le vol de session.
        requete.getSession(true);
        requete.changeSessionId();
        sessions.saveContext(contexte, requete, reponse);
        return decrire(auth);
    }

    private void fermerSession(HttpServletRequest requete) {
        HttpSession session = requete.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }

    private Session decrire(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        Optional<Participant> p = depot.findByUtilisateurUsername(auth.getName());
        return new Session(auth.getName(), admin ? "ADMIN" : "VISITEUR",
                p.map(Participant::getPrenom).orElse("Admin"), p.map(Participant::isConfirme).orElse(false));
    }
}
