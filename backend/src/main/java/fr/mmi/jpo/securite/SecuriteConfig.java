package fr.mmi.jpo.securite;

import fr.mmi.jpo.depot.UtilisateurDepot;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

/** Qui a le droit de faire quoi. Tout est vérifié ici, côté serveur : masquer un bouton ne suffit pas. */
@Configuration
public class SecuriteConfig {

    @Bean
    SecurityFilterChain filtres(HttpSecurity http) throws Exception {
        // Jeton CSRF : envoyé dans un cookie, il doit revenir dans un en-tête à chaque modification.
        CsrfTokenRequestAttributeHandler jeton = new CsrfTokenRequestAttributeHandler();
        jeton.setCsrfRequestAttributeName(null); // force l'envoi du cookie dès la première requête

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(jeton))
            // Autorise l'iframe de la visite 3D, mais seulement depuis notre propre site.
            .headers(h -> h.frameOptions(f -> f.sameOrigin()))
            .authorizeHttpRequests(acces -> acces
                // Administration
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // Lecture publique
                .requestMatchers(HttpMethod.GET, "/api/evenements/**", "/api/ressources",
                        "/api/questions", "/api/annonces", "/api/auth/moi").permitAll()
                .requestMatchers("/api/auth/connexion", "/api/auth/inscription").permitAll()
                // Visiteur connecté
                .requestMatchers(HttpMethod.POST, "/api/evenements/*/commentaires").hasRole("VISITEUR")
                .requestMatchers("/api/itineraire/**", "/api/questions/reponses", "/api/auth/compte").hasRole("VISITEUR")
                // Créer, modifier, supprimer : administrateur
                .requestMatchers("/api/evenements/**", "/api/ressources/**", "/api/questions/**", "/api/annonces/**").hasRole("ADMIN")
                .requestMatchers("/api/**").authenticated()
                // Fichiers du site React
                .anyRequest().permitAll())
            // API : on répond 401 au lieu de rediriger vers une page de connexion.
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    /** Indique à Spring Security comment charger un compte depuis notre table users. */
    @Bean
    UserDetailsService comptes(UtilisateurDepot depot) {
        return username -> depot.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getMotDePasse())
                        .roles(u.getRole().name())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
    }

    @Bean
    PasswordEncoder encodeur() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authentification(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
