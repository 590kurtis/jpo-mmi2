package fr.mmi.jpo.service;

import org.springframework.http.HttpStatus;

/** Erreur prévue par l'application (plus de place, élément introuvable...), avec son code HTTP. */
public class ErreurMetier extends RuntimeException {
    private final HttpStatus statut;

    public ErreurMetier(HttpStatus statut, String message) {
        super(message);
        this.statut = statut;
    }

    public HttpStatus getStatut() { return statut; }

    public static ErreurMetier introuvable(String quoi) {
        return new ErreurMetier(HttpStatus.NOT_FOUND, quoi + " introuvable");
    }
}
