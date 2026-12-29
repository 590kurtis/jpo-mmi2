# Diagramme de classes

```mermaid
classDiagram
  class Utilisateur {
    Long id
    String username
    String motDePasse
    Role role
  }
  class Role {
    <<enumeration>>
    ADMIN
    VISITEUR
  }
  class Participant {
    Long id
    String nom
    String prenom
    String email
    String typeBac
    int distanceKm
    String transport
    boolean present
    LocalDateTime dateInscription
  }
  class Evenement {
    Long id
    String titre
    String description
    String lieu
    LocalDateTime debut
    LocalDateTime fin
    int places
  }
  class Inscription {
    Long id
  }
  class Ressource {
    Long id
    String titre
    String type
    String url
  }
  class Question {
    Long id
    String intitule
  }
  class Choix {
    Long id
    String libelle
  }
  class Reponse {
    Long id
  }
  class Commentaire {
    Long id
    String texte
    int note
    LocalDateTime date
  }

  Utilisateur --> Role : possède
  Utilisateur "1..1" -- "0..1" Participant : identifie
  Participant "1..1" -- "0..n" Inscription : effectue
  Evenement "1..1" -- "0..n" Inscription : reçoit
  Participant "1..1" -- "0..n" Commentaire : écrit
  Evenement "1..1" -- "0..n" Commentaire : concerne
  Question "1..1" -- "1..n" Choix : propose
  Participant "1..1" -- "0..n" Reponse : donne
  Question "1..1" -- "0..n" Reponse : obtient
  Choix "1..1" -- "0..n" Reponse : est retenu dans
```

## Contraintes sur les données

| Donnée | Règle |
|---|---|
| Email | format valide, unique, enregistré en minuscules |
| Mot de passe | 8 caractères minimum, enregistré sous forme d'empreinte BCrypt |
| Distance | entre 0 et 20 000 km |
| Événement | la fin est après le début, au moins 1 place |
| Inscription | une seule par participant et par événement, places limitées, pas de chevauchement d'horaires |
| Réponse au QCM | une seule par participant et par question |
| Note d'un commentaire | entre 1 et 5 |
| Ressource | adresse commençant par `http://` ou `https://` |
