package fr.mmi.jpo.modele;

import jakarta.persistence.*;

/** Document mis à disposition : vidéo, affiche, brochure... */
@Entity
@Table(name = "ressources")
public class Ressource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(name = "type_ressource", nullable = false, length = 40)
    private String type;

    @Column(nullable = false, length = 500)
    private String url;

    public Long getId() { return id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
}
