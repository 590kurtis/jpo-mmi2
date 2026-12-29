# Mettre le site en ligne gratuitement

Deux services : **Aiven** garde les données (PostgreSQL), **Render** fait tourner le site. Tout peut se faire depuis un téléphone.

Ne jamais mettre un mot de passe dans GitHub, dans un document ou dans une conversation. Les coller uniquement dans les cases de Render.

## 1. La base de données (Aiven)

1. Créer un compte sur https://aiven.io.
2. Créer un service **PostgreSQL** avec l'offre **Free**, de préférence dans une région d'Europe.
3. Attendre que le service soit indiqué comme démarré (« Running »).
4. Garder ouverte la page des informations de connexion : **Host**, **Port**, **User**, **Password**, **Database name**.

## 2. Le site (Render)

1. Créer un compte sur https://render.com avec le compte GitHub du projet.
2. Choisir **New > Blueprint**, puis le dépôt `jpo-mmi2`. Render lit le fichier `render.yaml`.
3. Remplir les cases demandées :

| Case Render | Valeur dans Aiven |
|---|---|
| `DB_HOST` | Host |
| `DB_PORT` | Port |
| `DB_PASSWORD` | Password |

4. Vérifier dans Aiven que l'utilisateur est `avnadmin` et la base `defaultdb`. Sinon, corriger `DB_USER` et `DB_NAME` dans Render, onglet **Environment**.
5. Lancer la création. La première construction prend plusieurs minutes.

## 3. Vérifier

1. Ouvrir l'adresse en `.onrender.com` : le programme doit s'afficher.
2. Dans Render, onglet **Environment**, lire la valeur d'`ADMIN_PASSWORD`, puis se connecter avec l'identifiant `admin`.
3. S'inscrire comme visiteur et réserver un atelier.
4. Ouvrir la page QR code du site **en ligne** et télécharger l'image.

## 4. Ajouter la 3D ensuite

Copier l'export Unity dans `frontend/public/visite/`, puis `git add`, `git commit` et `git push`. Render reconstruit le site tout seul. L'adresse et le QR code ne changent pas.

## Le jour de la soutenance

- Ouvrir le site quelques minutes avant : la version gratuite s'endort après 15 minutes sans visite.
- Vérifier dans Aiven que la base est allumée.
- Garder une version sur le PC en secours.

## En cas de problème

| Message dans les journaux (Logs) de Render | Cause probable |
|---|---|
| `password authentication failed` | `DB_PASSWORD` ou `DB_USER` incorrect |
| `UnknownHostException` ou `Connection refused` | `DB_HOST` ou `DB_PORT` incorrect, ou base éteinte |
| `database "..." does not exist` | `DB_NAME` incorrect |

Changer `ADMIN_PASSWORD` après le premier démarrage n'a pas d'effet : le compte existe déjà dans la base.
