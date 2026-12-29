package fr.mmi.jpo.securite;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Bloque les essais de mot de passe à répétition : 5 erreurs, puis 5 minutes d'attente. */
@Component
public class LimiteConnexion {
    private static final int MAX_ERREURS = 5;
    private static final Duration ATTENTE = Duration.ofMinutes(5);

    private record Essais(int erreurs, Instant derniere) { }

    private final Map<String, Essais> essais = new ConcurrentHashMap<>();

    public boolean estBloque(String cle) {
        Essais e = essais.get(cle);
        return e != null && e.erreurs() >= MAX_ERREURS && e.derniere().plus(ATTENTE).isAfter(Instant.now());
    }

    public void echec(String cle) {
        Instant limite = Instant.now().minus(ATTENTE);
        essais.values().removeIf(e -> e.derniere().isBefore(limite)); // oublie les anciens essais
        essais.merge(cle, new Essais(1, Instant.now()), (avant, un) -> new Essais(avant.erreurs() + 1, un.derniere()));
    }

    public void succes(String cle) {
        essais.remove(cle);
    }
}
