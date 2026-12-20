# Registre de modèles Machine Learning — API REST

Projet réalisé pour le **Devoir 1** de *Développement d'APIs et SDLC* (Master Data et IA — Prof. Driss Allaki).

Stack : **Java 17 + Spring Boot 4.2**, Spring MVC, Spring Data JPA / Hibernate, H2 en mémoire, Bean Validation, Maven.

---

## 1. Démarrage

```bash
mvn spring-boot:run
```

* API : <http://localhost:8080>
* Console H2 : <http://localhost:8080/h2-console> (JDBC URL `jdbc:h2:mem:TP1DB`, user `user`, mot de passe vide)
* Tests : `mvn test`

La base est initialisée avec **5 utilisateurs, 8 modèles, 15 tags et 12 évaluations** (`app.seed.enabled=true`).
Passer cette propriété à `false` dans `src/main/resources/application.properties` démarre avec une base vide.
La base étant en mémoire, les données sont réinitialisées à chaque redémarrage.

Une collection Postman prête à l'emploi se trouve dans [`postman/ML_Registry.postman_collection.json`](postman/ML_Registry.postman_collection.json) : elle contient toutes les requêtes ci-dessous et capture automatiquement les identifiants créés dans des variables de collection.

---

## 2. Choix de conception

### Nommage et granularité

Les ressources sont des collections au pluriel, préfixées par `/api` : `/api/users`, `/api/models`, `/api/evaluations`, `/api/tags`.
Les sous-collections sont exprimées par l'imbrication, ce qui rend la relation lisible dans l'URL et évite un paramètre de filtre ambigu :

* `GET /api/users/{userId}/models` — modèles possédés par un utilisateur ;
* `GET /api/tags/{tag}/models` — modèles portant un tag ;
* `GET /api/models/{modelId}/evaluations` — évaluations d'un modèle ;
* `GET /api/users/{userId}/evaluations` — évaluations publiées par un utilisateur.

### Verbes HTTP (sûreté / idempotence)

| Verbe | Usage | Sûreté | Idempotence | Statut de succès |
|---|---|---|---|---|
| `GET` | lecture (liste ou resource par id) | oui | oui | `200 OK` |
| `POST` | création d'utilisateur, modèle, évaluation | non | non | `201 Created` |
| `PATCH` | modification partielle | non | oui | `200 OK` |
| `DELETE` | suppression | non | oui | `200 OK` (avec l'id supprimé) |

`PATCH` est préféré à `PUT` car seuls les champs à modifier sont envoyés. Les champs absents restent inchangés.
Aucune ressource n'est modifiable via `GET`, et aucun `POST` ne sert à mettre à jour.

### Identifiants

Les identifiants sont **générés par le serveur** (`IDENTITY`) et **exposés sous forme de chaînes** dans le JSON, conformément au contrat (`id: string`).
Un `{id}` invalide (non numérique) déclenche `PARAMS_NOT_VALID` ; un id numérique inexistant déclenche `RESOURCE_NOT_FOUND`.

### Champs générés et champs interdits

`registerDate`, `publishDate` et `picture` sont produits par le serveur ; les envoyer dans un corps est une erreur `BODY_NOT_VALID` (clés inconnues rejetées par Jackson).
`email` est obligatoire à la création mais **non modifiable** : un `PATCH` contenant `email` est rejeté avec `BODY_NOT_VALID`.
`owner` est obligatoire à la création d'un modèle et **non modifiable** : un `PATCH` contenant `owner` est rejeté avec `BODY_NOT_VALID`.

### Suppression en cascade — choix justifié

* Supprimer un **utilisateur** supprime ses **modèles**, les **évaluations qu'il a publiées** et les **évaluations portant sur ses modèles**.
* Supprimer un **modèle** supprime ses **évaluations**.
* Supprimer une **évaluation** ne touche ni son auteur ni son modèle.

Justification : `owner`, `author` et `model` sont des relations obligatoires. Les supprimer laisserait des ressources orphelines, non représentables et incohérentes (violation d'intégrité référentielle). La cascade est donc réalisée explicitement dans le service, dans une transaction, avec vidage intermediaire avant la suppression du parent.

### Tri et pagination

Toutes les listes sont triées du **plus récent au plus ancien** (`publishDate` ou `registerDate`, départage par `id`) et paginées avec `?page=0&limit=20` par défaut (`page >= 0`, `1 <= limit <= 100`).
La réponse enveloppe toujours :

```json
{ "data": [ ... ], "total": 8, "page": 0, "limit": 20 }
```

`total` est le nombre total d'éléments en base, **avant** pagination. L'endpoint `/api/tags` utilise la même enveloppe.

### Validation

Les contraintes du cahier des charges sont appliquées côté serveur (Bean Validation + contrôles métier) : tailles des chaînes, `framework`, `metric`, URL, e-mail, date ISO bornée entre 1900-01-01 et aujourd'hui, fuseau horaire `+HH:MM` / `-HH:MM`, et cohérence de la valeur d'une évaluation (0–1 pour `accuracy`/`f1`/`auc`, ≥ 0 pour `rmse`/`mae`).

---

## 3. Endpoints

| Méthode | Chemin | Description | Corps / paramètres |
|---|---|---|---|
| GET | `/api/users` | Liste des utilisateurs (tri inscription) | `page`, `limit` |
| GET | `/api/users/{id}` | Utilisateur complet | — |
| POST | `/api/users` | Créer un utilisateur | `firstName`, `lastName`, `email` obligatoires |
| PATCH | `/api/users/{id}` | Modifier partiellement | champs à modifier (pas `email`) |
| DELETE | `/api/users/{id}` | Supprimer (+ cascade) | — |
| GET | `/api/models` | Liste des modèles (tri publication) | `page`, `limit` |
| GET | `/api/models/{id}` | Modèle complet | — |
| GET | `/api/users/{userId}/models` | Modèles d'un utilisateur | `page`, `limit` |
| GET | `/api/tags/{tag}/models` | Modèles portant un tag | `page`, `limit` |
| POST | `/api/models` | Créer un modèle | `name`, `framework`, `version`, `owner` obligatoires |
| PATCH | `/api/models/{id}` | Modifier partiellement | champs à modifier (pas `owner`) |
| DELETE | `/api/models/{id}` | Supprimer (+ évaluations) | — |
| GET | `/api/evaluations` | Liste des évaluations | `page`, `limit` |
| GET | `/api/models/{modelId}/evaluations` | Évaluations d'un modèle | `page`, `limit` |
| GET | `/api/users/{userId}/evaluations` | Évaluations d'un utilisateur | `page`, `limit` |
| POST | `/api/evaluations` | Créer une évaluation | `author`, `model`, `metric`, `value` obligatoires |
| DELETE | `/api/evaluations/{id}` | Supprimer une évaluation | — |
| GET | `/api/tags` | Liste des tags distincts | `page`, `limit` |

### Exemples curl

```bash
# Créer un utilisateur
curl -i -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Amina","lastName":"Bennani","email":"amina@exemple.ma",
       "organization":"DataLab","dateOfBirth":"1995-04-10",
       "location":{"street":"10 Rue Atlas","city":"Rabat","state":"Rabat","country":"Morocco","timezone":"+1:00"}}'

# Créer un modèle possédé par l'utilisateur 1
curl -i -X POST http://localhost:8080/api/models \
  -H 'Content-Type: application/json' \
  -d '{"name":"Modele-Test","description":"Un modele de demonstration",
       "framework":"sklearn","version":"1.0.0",
       "artifactUrl":"https://artifacts.exemple.fr/modele.zip",
       "tags":["demo","classification"],"owner":"1"}'

# Publier une évaluation
curl -i -X POST http://localhost:8080/api/evaluations \
  -H 'Content-Type: application/json' \
  -d '{"metric":"accuracy","value":0.93,"datasetName":"test-2026",
       "comment":"Bon resultat","author":"1","model":"1"}'

# Lire, filtrer, modifier, supprimer
curl http://localhost:8080/api/tags/nlp/models
curl http://localhost:8080/api/users/1/models
curl -X PATCH http://localhost:8080/api/models/1 -H 'Content-Type: application/json' -d '{"downloads":10}'
curl -X DELETE http://localhost:8080/api/evaluations/1
```

---

## 4. Gestion des erreurs

Toutes les erreurs ont le même corps :

```json
{
  "code": "BODY_NOT_VALID",
  "message": "Request body is not valid",
  "details": [ { "field": "email", "message": "must be a well-formed email address" } ],
  "path": "/api/users",
  "timestamp": "2026-12-19T12:00:00Z"
}
```

| Code | Statut | Déclencheur typique |
|---|---|---|
| `PARAMS_NOT_VALID` | `400` | `{id}` non numérique, `page < 0`, `limit` hors bornes, paramètre manquant |
| `BODY_NOT_VALID` | `400` | JSON malformé, clé inconnue ou interdite, champ obligatoire manquant, contrainte de validation violée |
| `RESOURCE_NOT_FOUND` | `404` | id existant syntaxiquement mais absent en base (utilisateur, modèle, évaluation) |
| `PATH_NOT_FOUND` | `404` | chemin inexistant (la documentation est la référence) |
| `SERVER_ERROR` | `500` | erreur serveur inattendue, journalisée dans les logs |

Une méthode non supportée sur un chemin connu renvoie `405 Method Not Allowed` avec le code `PATH_NOT_FOUND`.

---

## 5. Structure du projet

```
src/main/java/com/devops/tp1/
├── config/DataSeeder.java        # jeu de données de démonstration
├── controller/                   # 4 contrôleurs REST (aucune entité exposée)
├── dao/                          # repositories Spring Data JPA
├── dto/                          # contrat JSON (records) + enveloppes
├── exception/                    # codes d'erreur, exception métier, @RestControllerAdvice
├── model/                        # entités JPA (User, Model, Evaluation, Location)
├── service/                      # logique métier et transactions
└── util/                         # validateurs partagés et mapping entité -> DTO
```

## 6. Intégration continue (Devoir 2)

Le pipeline GitHub Actions (`.github/workflows/cicd.yml`) construit l'API avec Maven,
publie l'image Docker dans `ghcr.io/hamzasibous/devops` avec un tag correspondant au
commit, puis déploie l'application avec `docker compose`. Voir [`CICD.md`](../CICD.md),
les preuves d'exécution dans [`evidence/`](../evidence/) et le rapport PDF dans
[`rapport/`](../rapport/).

Dépôt : https://github.com/hamzasibous/DevOps

Auteurs (contributions égales) : Hanae El haddani, hamza sibous.
