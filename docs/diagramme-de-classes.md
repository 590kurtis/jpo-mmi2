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
    boolean confirme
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
  class Annonce {
    Long id
    String texte
    LocalDateTime date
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
| Réponse au QCM | une seule par participant et par question, à partir du jour de la JPO |
| Commentaire | un seul par participant et par événement, une fois l'événement commencé, note entre 1 et 5 |
| Question du QCM | entre 2 et 8 réponses possibles, non modifiable dès qu'un visiteur a répondu |
| Connexion | 5 erreurs maximum, puis 5 minutes d'attente |
| Ressource | adresse commençant par `http://` ou `https://` |
