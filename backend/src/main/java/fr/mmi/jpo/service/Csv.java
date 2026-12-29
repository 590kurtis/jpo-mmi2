package fr.mmi.jpo.service;

import java.nio.charset.StandardCharsets;

/** Construit un fichier CSV lisible par Excel et LibreOffice. */
public class Csv {
    // \uFEFF aide Excel à reconnaître les accents.
    private final StringBuilder texte = new StringBuilder("\uFEFF");

    public Csv ligne(Object... cellules) {
        for (int i = 0; i < cellules.length; i++) {
            if (i > 0) texte.append(';');
            texte.append(cellules[i] instanceof Number ? cellules[i].toString() : proteger(String.valueOf(cellules[i])));
        }
        texte.append('\n');
        return this;
    }

    public byte[] octets() {
        return texte.toString().getBytes(StandardCharsets.UTF_8);
    }

    /** Entoure de guillemets, et neutralise les textes qu'un tableur prendrait pour une formule. */
    private String proteger(String t) {
        String sur = !t.isEmpty() && "=+-@".indexOf(t.charAt(0)) >= 0 ? "'" + t : t;
        return '"' + sur.replace("\"", "\"\"") + '"';
    }
}
