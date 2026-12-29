# Fiche de soutenance

Objectif : pouvoir expliquer le code sans le lire. Ouvre chaque fichier cité pendant que tu révises.

## Le trajet d'un clic : « Ajouter à mon itinéraire »

1. `Programme.jsx` : le bouton appelle `basculer(id)`.
2. `api.js` : envoie `POST /api/itineraire/3` avec le jeton CSRF.
3. `SecuriteConfig.java` : vérifie que l'utilisateur est un visiteur connecté.
4. `EvenementControleur.java` : reçoit la requête et appelle le service.
5. `EvenementService.java` : vérifie les places et les horaires.
6. `InscriptionDepot.java` : enregistre la ligne dans la base.
7. Le bouton change et le nombre de places se met à jour.

Si tu sais raconter ce trajet, tu sais expliquer presque tout le projet.

## Où est le MVC ?

- **Modèle** : `modele/` (entités) et `depot/` (accès à la base)
- **Vue** : les pages React
- **Contrôleur** : `controleur/`

Les règles métier sont à part, dans `service/`, pour garder des contrôleurs courts.

## Questions probables

**Comment la base est-elle créée ?**
Hibernate lit les classes annotées `@Entity` et crée les tables (`ddl-auto=update`).

**Comment fonctionne la connexion ?**
Trois étapes dans `AuthControleur.ouvrirSession` : vérifier le mot de passe, lire le rôle, mettre à jour la session.

**Comment les mots de passe sont-ils protégés ?**
BCrypt n'enregistre qu'une empreinte. On compare des empreintes, on ne peut pas retrouver le mot de passe.

**Pourquoi des DTO plutôt que les entités ?**
Pour choisir ce qui sort du serveur. Le mot de passe, même chiffré, n'est jamais envoyé.

**Qu'est-ce que la protection CSRF ?**
Elle empêche un autre site d'agir à la place d'un utilisateur connecté : chaque modification doit renvoyer un jeton que l'autre site ne peut pas lire.

**Cacher le menu Administration suffit-il ?**
Non. Le serveur vérifie le rôle à chaque requête et répond 401 (non connecté) ou 403 (interdit).

**Comment détectez-vous deux horaires qui se chevauchent ?**
Deux créneaux se chevauchent si chacun commence avant la fin de l'autre.

**Et le RGPD ?**
Données limitées à l'organisation, accord à l'inscription, page d'information, suppression du compte par le visiteur.

**Que testez-vous ?**
Six tests d'intégration : programme public, accès admin, inscription, connexion, conflit d'horaires, CSRF.

**Quelles sont les limites ?**
Pas d'email de confirmation ni de mise à jour en temps réel. Si deux personnes réservent la dernière place au même instant, un verrou en base serait nécessaire.

**Avez-vous utilisé une IA ?**
Réponds honnêtement, et montre que tu maîtrises le code : modifie une règle en direct, par exemple la longueur minimale du mot de passe dans `Dtos.java`.

## Trois exercices avant l'oral

1. Change `--principal` dans `style.css`, puis lance `npm run build`.
2. Ajoute un transport dans la liste `TRANSPORTS` de `outils.jsx`.
3. Ajoute une question au QCM dans `DonneesInitiales.java` (supprime `backend/data` pour la voir).

## Les 5 minutes en anglais

Suggested order: the problem, the audience, a live demo of the itinerary, one technical choice (security), what you would improve.
