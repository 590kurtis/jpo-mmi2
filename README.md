# JPO MMI

Application web de gestion de la journée portes ouvertes du département MMI (SAé 501).

- `frontend/` : interface React (Vite)
- `backend/` : API Spring Boot (Java 17 ou plus)
- `database/jpo.sql` : base MySQL
- `docs/` : diagramme de classes et fiche de soutenance

**À compléter par l'équipe :** membres, rôles, planning, répartition des tâches.

## Lancer le site

Il faut Java 17 ou plus. Node 22 sert à modifier le front.

```bash
cd backend
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run
```

Ouvrir http://localhost:8080. Au premier démarrage, l'identifiant `admin` et son mot de passe s'affichent dans la console. Pour choisir le mot de passe, définir la variable `ADMIN_PASSWORD` avant ce premier démarrage.

Sans configuration, les données sont enregistrées dans `backend/data`. Supprimer ce dossier remet le site à zéro.

## Modifier le front

Laisser le back tourner, puis dans un second terminal :

```bash
cd frontend
npm install
npm run dev                   # http://localhost:5173
npm run build                 # copie le site compilé dans le back
```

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
| `COOKIE_SECURE` | `true` une fois en ligne (HTTPS) |

## Mettre en ligne

Le `Dockerfile` produit une seule application contenant le front et le back. Utiliser une base MySQL hébergée : le disque des hébergeurs gratuits est souvent effacé à chaque redémarrage.

La page `#/qr-code` génère ensuite le QR code de l'adresse du site.

## Tests

`./mvnw test` lance les tests d'intégration.

## Principales routes de l'API

| Méthode | Route | Accès |
|---|---|---|
| POST | `/api/auth/inscription`, `/api/auth/connexion` | public |
| GET | `/api/evenements`, `/api/ressources`, `/api/questions` | public |
| GET, POST, DELETE | `/api/itineraire` | visiteur |
| POST | `/api/evenements/{id}/commentaires`, `/api/questions/reponses` | visiteur |
| POST, PUT, DELETE | `/api/evenements`, `/api/ressources` | admin |
| GET, PUT, DELETE | `/api/admin/participants` | admin |
| GET | `/api/admin/statistiques`, `/api/admin/presents.csv` | admin |
