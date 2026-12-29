# Architecture du site

## Pages et navigation

```mermaid
flowchart TD
  A[Accueil] --> F[Formation]
  A --> P[Programme et avis]
  A --> V[Visite 3D]
  A --> S[Inscription]
  A --> C[Connexion]
  A --> Q[QR code]
  A --> D[Vos données]
  S --> P
  C -->|visiteur| P
  P --> I[Mon itinéraire]
  P --> M[Mon avis : questionnaire]
  C -->|administrateur| G[Administration]
  G --> G1[Statistiques et rapport]
  G --> G2[Participants]
  G --> G3[Événements]
  G --> G4[Ressources]
  G --> G5[Questionnaire]
  G --> G6[Annonces en direct]
  G --> G7[Comptes]
```

| Page | URL | Accès |
|---|---|---|
| Accueil | `/#/` | public |
| Formation | `/#/formation` | public |
| Programme | `/#/programme` | public |
| Visite 3D | `/#/visite` | public |
| Inscription, connexion | `/#/inscription`, `/#/connexion` | public |
| QR code, vos données | `/#/qr-code`, `/#/donnees` | public |
| Mon itinéraire, mon avis | `/#/itineraire`, `/#/avis` | visiteur |
| Administration | `/#/admin` | administrateur |

- **Menu** : il s'adapte à la personne connectée. Sur téléphone, il se replie derrière un bouton.
- **Fil d'Ariane** : présent sur toutes les pages sauf l'accueil.
- **Catégories** : découvrir (formation, visite 3D), préparer (programme, itinéraire), donner son avis (avis, questionnaire), gérer (administration).

## Trois couches et MVC

```mermaid
flowchart LR
  subgraph Navigateur
    V[Vue : React]
    U[Visite 3D : Unity WebGL]
  end
  subgraph Serveur Spring Boot
    S[Sécurité : session, rôles, CSRF]
    C[Contrôleurs]
    R[Services : règles métier]
    M[Modèle : entités et dépôts]
  end
  B[(MySQL ou PostgreSQL)]
  V -->|JSON, API REST| S --> C --> R --> M --> B
  V --- U
```

| Couche | Rôle | Dossier |
|---|---|---|
| Vue | ce que voit l'utilisateur | `frontend/src/pages` |
| Contrôleur | reçoit les requêtes et renvoie du JSON | `backend/.../controleur` |
| Service | applique les règles (places, horaires, dates d'ouverture) | `backend/.../service` |
| Modèle | décrit les données et parle à la base | `backend/.../modele` et `depot` |

## Mises à jour en direct

Le programme (places restantes) et les annonces sont relus toutes les 15 secondes. Cette méthode, le *polling*, est plus simple à maintenir que les WebSockets et suffit pour une JPO.
