# JPO MMI

Application web de gestion de la journée portes ouvertes du département MMI (SAé 501).

- `frontend/` : interface React (Vite)
- `backend/` : API Spring Boot (Java 17 ou plus)
- `database/jpo.sql` : base MySQL (la version en ligne utilise PostgreSQL, avec les mêmes tables)
- `docs/` : [architecture](docs/architecture.md), [carte mentale](docs/carte-mentale.svg), [diagramme de classes](docs/diagramme-de-classes.md), [planche des écrans](docs/planche-ecrans.pdf), [planning](docs/planning.md), [fiche de soutenance](docs/fiche-soutenance.md)

**Équipe :** Thomas Savourin et Dylan Choudjay (3D, maquette, développement)

## Lancer le site

Il faut **Java 17 ou plus** et **Node 22 ou plus**.

**1. Compiler le front** (obligatoire après un `git clone`, sinon la page d'accueil affiche une erreur 404) :

```bash
cd frontend
npm install
npm run build
```

**2. Lancer le back** :

```bash
cd ../backend
./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run
```

**3. Ouvrir** http://localhost:8080. Au premier démarrage, l'identifiant `admin` et son mot de passe s'affichent dans la console. Pour choisir le mot de passe, définir la variable `ADMIN_PASSWORD` avant ce premier démarrage.

Sans configuration, les données sont enregistrées dans `backend/data`. Supprimer ce dossier remet le site à zéro.

## Modifier le front

Laisser le back tourner, puis lancer `npm run dev` dans `frontend` et ouvrir http://localhost:5173. Les changements s'affichent aussitôt. Finir par `npm run build`.

## Ajouter la visite 3D

1. Dans Unity : File > Build Settings (ou Build Profiles) > WebGL.
2. Player Settings > Publishing Settings > Compression Format : **Disabled**.
3. Compiler, puis copier `index.html`, `Build/` et `TemplateData/` dans `frontend/public/visite/`, en remplaçant le fichier provisoire.
4. `npm run build`, puis relancer le back.

GitHub refuse les fichiers de plus de 100 Mo.

## Utiliser MySQL

Créer une base `jpo` et importer `database/jpo.sql` (ou laisser Hibernate créer les tables), puis définir :

| Variable | Exemple |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `mysql` |
| `DB_URL` | `jdbc:mysql://localhost:3306/jpo` |
| `DB_USER`, `DB_PASSWORD` | identifiants MySQL |
| `ADMIN_PASSWORD` | mot de passe admin |
| `MODE_DEMO` | `true` ouvre les avis et le questionnaire avant la JPO (pour la soutenance), `false` pour la vraie journée |
| `COOKIE_SECURE` | `true` une fois en ligne (HTTPS) |

## Mettre en ligne

Suivre [le guide de mise en ligne](docs/mise-en-ligne.md) : site sur Render (`render.yaml` et `Dockerfile`), données dans une base PostgreSQL chez Aiven.

La page `#/qr-code` génère ensuite le QR code de l'adresse du site.

## Tests

- Back : `./mvnw test` (10 tests d'intégration)
- Front : `npm test` dans `frontend` (3 tests)

## Principales routes de l'API

| Méthode | Route | Accès |
|---|---|---|
| POST | `/api/auth/inscription`, `/api/auth/connexion` | public |
| GET | `/api/evenements`, `/api/ressources`, `/api/questions`, `/api/annonces` | public |
| GET, POST, DELETE | `/api/itineraire` | visiteur |
| POST | `/api/evenements/{id}/commentaires`, `/api/questions/reponses` | visiteur |
| POST, PUT, DELETE | `/api/evenements`, `/api/ressources`, `/api/questions`, `/api/annonces` | admin |
| GET, PUT, DELETE | `/api/admin/participants` | admin |
| POST | `/api/admin/participants/confirmation` | admin |
| GET, POST, PUT, DELETE | `/api/admin/comptes` | admin |
| GET | `/api/admin/statistiques`, `/api/admin/presents.csv`, `/api/admin/rapport.csv` | admin |
