# ChâTop API

ChâTop est un portail de location saisonnière qui met en relation des locataires avec des propriétaires dans une zone
touristique.
Cette API REST, développée avec Java 21 et Spring Boot, remplace les données fictives (Mockoon) utilisées jusqu'ici par
le front-end Angular du portail.

Elle permet de créer un compte et de s'authentifier (JWT), de consulter, créer et modifier des locations, et d'envoyer
un message au propriétaire d'une location.

## Prérequis

- Java 21
- Maven (un wrapper `mvnw` est fourni)
- MySQL 8.4
- `curl` et `openssl` (installés par défaut sous macOS et Linux)
- Le front Angular du projet (fourni par OpenClassrooms), avec Node.js et Angular CLI

## 1. Récupérer le projet

```bash
git clone https://github.com/greg0r1/chatop-api.git
cd chatop-api
```

## 2. Base de données

L'application a besoin d'une base MySQL nommée `chatop_db` et d'un utilisateur dédié, sans droits d'administration.

1. Se connecter à MySQL en administrateur : `mysql -u root -p`
2. Créer la base et l'utilisateur, puis lui donner les droits sur cette base uniquement :

```sql
CREATE DATABASE chatop_db;
CREATE USER 'chatop_app'@'localhost' IDENTIFIED BY 'MON_MOT_DE_PASSE';
GRANT SELECT, INSERT, UPDATE, DELETE ON chatop_db.* TO 'chatop_app'@'localhost';
```

3. Quitter MySQL, puis importer le script SQL qui crée les tables, depuis la racine du projet :

```bash
mysql -u root -p chatop_db < sql/script.sql
```

4. Vérifier que les tables existent : `USE chatop_db; SHOW TABLES;` doit afficher `USERS`, `RENTALS` et `MESSAGES`.

## 3. Configuration

Les identifiants de la base et le secret JWT ne sont pas dans le code ni dans git : ils sont dans
`config/application.properties`. Le dossier `config` est ignoré par git (`.gitignore`), pour que ces valeurs ne soient
jamais publiées sur GitHub. Spring Boot lit ce fichier automatiquement quand l'application est lancée depuis la racine
du backend. Il faut donc le créer soi-même :

1. Créer le dossier `config` à la racine du backend (à côté de `pom.xml`).
2. Créer le fichier `application.properties` dans ce dossier.
3. Y coller le contenu suivant, en remplaçant `MON_MOT_DE_PASSE` par le mot de passe de l'utilisateur `chatop_app` et
   `MON_SECRET_JWT` par un secret encodé en Base64 (voir la commande ci-dessous) :

```properties
# Base de données
spring.datasource.url=jdbc:mysql://localhost:3306/chatop_db
spring.datasource.username=chatop_app
spring.datasource.password=MON_MOT_DE_PASSE
# Secret de signature des tokens JWT (Base64, 32 octets minimum une fois décodé)
jwt.secret=MON_SECRET_JWT
# Dossier où sont enregistrées les images des locations
storage.upload-dir=uploads
# URL de base utilisée pour construire l'URL des images
app.base-url=http://localhost:3001
```

Pour générer un secret JWT :

```bash
openssl rand -base64 32
```

## 4. Lancer l'application

Depuis la racine du backend :

```bash
./mvnw spring-boot:run
```

L'API écoute sur `http://localhost:3001`. Pour vérifier qu'elle est démarrée, ouvrir la page Swagger (section 5).
Le dossier des images (`storage.upload-dir`) est créé automatiquement au démarrage s'il n'existe pas.

## 5. Documentation de l'API (Swagger)

Une fois l'application démarrée, la documentation interactive est disponible sur :
`http://localhost:3001/swagger-ui/index.html`

Pour tester les routes protégées :

1. Appeler `POST /api/auth/register` (ou `login` si le compte existe) et copier le token reçu.
2. Cliquer sur **Authorize**, coller le token (sans le mot Bearer) et valider.

## 6. Premier parcours

Ce parcours vérifie que l'API fonctionne de bout en bout. Il suppose une base vide : la première location créée aura
donc l'identifiant 1.
Lancer les commandes dans un terminal, l'application étant démarrée.

1. Créer un compte. La réponse contient un token, à copier.

```bash
curl -X POST http://localhost:3001/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Test","email":"test@test.com","password":"password"}'
```

2. Pour se reconnecter plus tard, utiliser `login` :

```bash
curl -X POST http://localhost:3001/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"password"}'
```

3. Créer une location avec une image, en remplaçant `MON_TOKEN` par le token et `/chemin/vers/image.jpg` par une image
   de l'ordinateur :

```bash
curl -X POST http://localhost:3001/api/rentals \
  -H "Authorization: Bearer MON_TOKEN" \
  -F "name=Maison de test" -F "surface=50" -F "price=600" \
  -F "description=Ma première location" \
  -F "picture=@/chemin/vers/image.jpg;type=image/jpeg"
```

4. Consulter les locations :

```bash
curl http://localhost:3001/api/rentals -H "Authorization: Bearer MON_TOKEN"
```

5. Modifier la location (la requête n'envoie pas d'image) :

```bash
curl -X PUT http://localhost:3001/api/rentals/1 \
  -H "Authorization: Bearer MON_TOKEN" \
  -F "name=Maison modifiée" -F "surface=55" -F "price=650" \
  -F "description=Description mise à jour"
```

Chaque étape peut aussi se faire depuis Swagger (section 5).

## 7. Utilisation avec le front Angular

1. Arrêter Mockoon, qui utilise aussi le port 3001.
2. Lancer l'API (section 4).
3. Dans le dossier du front, installer les dépendances puis démarrer l'application :

```bash
npm install
ng serve
```

## 8. Limites connues

- Seules les images JPEG, PNG et WebP sont acceptées, d'après la signature du fichier ; l'image n'est pas décodée.
- Aucune longueur minimale n'est imposée au mot de passe.
- `storage.upload-dir` est un chemin relatif au dossier de lancement ; en production, utiliser un chemin absolu.
- `app.base-url` est configuré pour un usage local.
- Surface et prix sont des nombres entiers : le schéma fourni les stocke en `decimal(10,0)` et l'API refuse les
  décimales (400). Le formulaire du front permet pourtant d'en saisir.
- Les créations (inscription, location, message) répondent `201`, alors que Mockoon répond `200` ; le front accepte
  les deux.
- Le mot de passe est limité à 72 octets (limite de bcrypt).
- Le schéma fourni n'impose presque aucune colonne obligatoire : le contrôle est fait par l'API.
- Une image de plus de 1 Mo est refusée avec un code 413 et un message JSON.
- Un token valide dont l'utilisateur a été supprimé provoque une erreur 500 à l'envoi d'un message ou à la création
  d'une location.

## 9. Structure du projet

L'application suit une architecture en couches (controller, service, repository).
Le code est dans `src/main/java/com/openclassrooms/chatop` :

- `controller` : routes REST, qui reçoivent les requêtes et renvoient les réponses.
- `service` : logique métier (authentification, locations, messages, stockage des images).
- `repository` : accès à la base de données (Spring Data JPA).
- `model` : entités JPA (utilisateurs, locations, messages).
- `dto` : objets des corps de requêtes et de réponses.
- `exception` : erreurs métier et gestion globale des erreurs HTTP.
- `config` : sécurité (Spring Security, JWT), documentation OpenAPI, accès aux images et propriétés de configuration.
- `routes` : constantes des URL de l'API.
