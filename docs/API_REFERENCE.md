# Référence de l'API — Registre de modèles ML

Document de référence du Devoir 1, enrichi pour le Devoir 2. Tous les chemins sont
préfixés par `/api`. L'API écoute sur le port `8080`.

Auteure de cette documentation : **Hanae El Haddani** (co-auteure : Hamza Sibous).

---

## 1. Convention générale

* Les collections sont au pluriel : `/api/users`, `/api/models`, `/api/evaluations`, `/api/tags`.
* Les sous-collections sont imbriquées dans l'URL :
  `/api/users/{userId}/models`, `/api/tags/{tag}/models`,
  `/api/models/{modelId}/evaluations`, `/api/users/{userId}/evaluations`.
* Les identifiants sont générés par le serveur (`IDENTITY`) et **exposés comme chaînes**
  dans le JSON (par exemple `"id": "1"`), conformément au contrat.
* Les dates sont au format ISO 8601, les fuseaux horaires au format `+HH:MM` / `-HH:MM`.
* `registerDate`, `publishDate` et `picture` sont produits par le serveur : les envoyer
  dans un corps de requête déclenche une erreur `BODY_NOT_VALID`.
* `email` (utilisateur) et `owner` (modèle) sont obligatoires à la création et
  **non modifiables** : un `PATCH` qui les contient est rejeté.

## 2. Enveloppe de liste

Toutes les listes renvoient la même enveloppe, triée du plus récent au plus ancien :

```json
{
  "data": [ { "...": "..." } ],
  "total": 8,
  "page": 0,
  "limit": 20
}
```

* `page` : entier `>= 0` (défaut `0`).
* `limit` : entier entre `1` et `100` (défaut `20`, configurable via
  `app.pagination.default-limit` et `app.pagination.max-limit`).
* `total` : nombre d'éléments **avant** pagination.

## 3. Utilisateurs

| Méthode | Chemin | Description | Statut |
|---|---|---|---|
| `GET` | `/api/users` | Liste paginée, triée par date d'inscription décroissante | `200` |
| `GET` | `/api/users/{id}` | Représentation complète | `200` |
| `POST` | `/api/users` | Création | `201` |
| `PATCH` | `/api/users/{id}` | Modification partielle (sans `email`) | `200` |
| `DELETE` | `/api/users/{id}` | Suppression avec cascade | `200` |

Création — corps accepté :

```json
{
  "firstName": "Amina",
  "lastName": "Bennani",
  "email": "amina@exemple.ma",
  "organization": "DataLab",
  "dateOfBirth": "1995-04-10",
  "location": {
    "street": "10 Rue Atlas",
    "city": "Rabat",
    "state": "Rabat",
    "country": "Morocco",
    "timezone": "+1:00"
  }
}
```

Champs obligatoires : `firstName`, `lastName`, `email`. L'e-mail doit être bien formé.
La date de naissance est bornée entre `1900-01-01` et aujourd'hui.

Réponse (extrait) :

```json
{
  "id": "6",
  "firstName": "Amina",
  "lastName": "Bennani",
  "organization": "DataLab",
  "registerDate": "2026-12-20T11:30:12Z",
  "picture": "https://i.pravatar.cc/150?u=6",
  "location": { "city": "Rabat", "country": "Morocco", "timezone": "+1:00" }
}
```

> `email` n'apparaît pas dans les listes (représentation abrégée) mais est présent
> dans la ressource complète `GET /api/users/{id}`.

Suppression en cascade : supprimer un utilisateur supprime ses modèles, les
évaluations qu'il a publiées et les évaluations portant sur ses modèles. La cascade
est exécutée explicitement dans le service, dans une transaction, avec vidage
intermédiaire avant la suppression du parent (les relations sont obligatoires).

## 4. Modèles

| Méthode | Chemin | Description | Statut |
|---|---|---|---|
| `GET` | `/api/models` | Liste paginée, triée par date de publication décroissante | `200` |
| `GET` | `/api/models/{id}` | Modèle complet, avec `artifactUrl` et `description` | `200` |
| `GET` | `/api/users/{userId}/models` | Modèles possédés par un utilisateur | `200` |
| `GET` | `/api/tags/{tag}/models` | Modèles portant un tag | `200` |
| `POST` | `/api/models` | Création | `201` |
| `PATCH` | `/api/models/{id}` | Modification partielle (sans `owner`) | `200` |
| `DELETE` | `/api/models/{id}` | Suppression avec ses évaluations | `200` |

Création — corps accepté :

```json
{
  "name": "Modele-Test",
  "description": "Un modèle de démonstration",
  "framework": "sklearn",
  "version": "1.0.0",
  "artifactUrl": "https://artifacts.exemple.fr/modele.zip",
  "tags": ["demo", "classification"],
  "owner": "1"
}
```

Champs obligatoires : `name`, `framework`, `version`, `owner`.
`framework`, `metric`, les URL et la taille des chaînes sont validés côté serveur.

Exemple de lecture :

```bash
curl http://localhost:8080/api/models/1
curl 'http://localhost:8080/api/models?page=1&limit=5'
curl http://localhost:8080/api/tags/nlp/models
```

## 5. Évaluations

| Méthode | Chemin | Description | Statut |
|---|---|---|---|
| `GET` | `/api/evaluations` | Liste paginée | `200` |
| `GET` | `/api/models/{modelId}/evaluations` | Évaluations d'un modèle | `200` |
| `GET` | `/api/users/{userId}/evaluations` | Évaluations publiées par un utilisateur | `200` |
| `POST` | `/api/evaluations` | Création | `201` |
| `DELETE` | `/api/evaluations/{id}` | Suppression (sans effet sur l'auteur ni le modèle) | `200` |

Création :

```json
{
  "metric": "accuracy",
  "value": 0.93,
  "datasetName": "test-2026",
  "comment": "Bon résultat",
  "author": "1",
  "model": "1"
}
```

Cohérence de la valeur selon la métrique :

| Métrique | Contrainte |
|---|---|
| `accuracy`, `f1`, `auc` | `0 <= value <= 1` |
| `rmse`, `mae` | `value >= 0` |

## 6. Tags

`GET /api/tags` renvoie les tags distincts dans l'enveloppe de liste.
`GET /api/tags/{tag}/models` renvoie les modèles associés à un tag.

## 7. Endpoint de déploiement

`GET /api/info` a été ajouté pour le Devoir 2. Il renvoie la version compilée dans
l'image déployée et sert de preuve de redéploiement automatique :

```json
{
  "application": "ML Model Registry",
  "version": "1.1.0",
  "database": "H2 en memoire"
}
```

Le pipeline appelle cet endpoint après `docker compose up -d` et archive la réponse
dans `evidence/run-<sha>/api-info.json`.

## 8. Erreurs

Toutes les erreurs ont le même corps :

```json
{
  "code": "BODY_NOT_VALID",
  "message": "Request body is not valid",
  "details": [ { "field": "email", "message": "must be a well-formed email address" } ],
  "path": "/api/users",
  "timestamp": "2026-12-20T12:00:00Z"
}
```

| Code | Statut | Déclencheur typique |
|---|---|---|
| `PARAMS_NOT_VALID` | `400` | identifiant non numérique, `page < 0`, `limit` hors bornes |
| `BODY_NOT_VALID` | `400` | JSON malformé, clé inconnue ou interdite, champ obligatoire manquant, contrainte violée |
| `RESOURCE_NOT_FOUND` | `404` | identifiant syntaxiquement valide mais absent en base |
| `PATH_NOT_FOUND` | `404` | chemin inexistant ; une méthode non supportée sur un chemin connu renvoie `405` avec ce code |
| `SERVER_ERROR` | `500` | erreur inattendue, journalisée |

## 9. Jeu de données de démonstration

Au démarrage, si `app.seed.enabled=true` (valeur par défaut), la base H2 en mémoire
contient 5 utilisateurs, 8 modèles, 15 tags et 12 évaluations. La base étant en
mémoire, les données sont réinitialisées à chaque redémarrage du conteneur.

## 10. Collection Postman

Le fichier `tp1/postman/ML_Registry.postman_collection.json` contient toutes les
requêtes ci-dessus ; les identifiants créés sont capturés automatiquement dans des
variables de collection.
