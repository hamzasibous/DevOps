# Architecture du projet et du pipeline CI/CD

Auteure de cette documentation : **Hanae El Haddani** (co-auteure : Hamza Sibous).

---

## 1. Vue d'ensemble

Le projet se compose de deux livrables liés :

1. **Devoir 1** — une API REST de registre de modèles ML, en Java 17 / Spring Boot 4.2,
   Spring MVC, Spring Data JPA / Hibernate, H2 en mémoire, Bean Validation et Maven.
2. **Devoir 2** — un pipeline GitHub Actions qui construit cette API, publie son image
   dans GitHub Container Registry puis la déploie avec Docker Compose.

```mermaid
flowchart LR
    Dev[Push sur main] --> Actions[GitHub Actions]
    Actions --> Build[1. Build Maven]
    Build --> Package[2. Image Docker -> GHCR]
    Package --> Deploy[3. docker pull + Compose]
    Deploy --> API[API sur :8080]
    Deploy --> Evidence[4. Preuves archived]
    API --> Test[GET /api/info]
    Test --> Evidence
```

## 2. Structure de l'application

```mermaid
flowchart TD
    C[Controllers REST] --> S[Services + transactions]
    S --> R[Repositories Spring Data JPA]
    R --> E[(Entités JPA<br/>User / Model / Evaluation / Location)]
    S <--> D[DTO records + enveloppes]
    X[@RestControllerAdvice] --> C
    V[Bean Validation + validateurs métier] --> C
    Seed[DataSeeder] --> E
```

* `controller/` — quatre contrôleurs REST (`User`, `Model`, `Evaluation`, `Tag`) +
  `InfoController` ajouté pour le pipeline. Aucune entité JPA n'est exposée : seuls
  des DTO sont sérialisés.
* `service/` — logique métier et transactions, y compris les suppressions en cascade.
* `dao/` — repositories Spring Data JPA.
* `dto/` — contrat JSON (records) et enveloppe de pagination `{data, total, page, limit}`.
* `model/` — entités JPA et relations obligatoires.
* `exception/` — codes d'erreur, exception métier et gestionnaire global.
* `util/` — validateurs partagés et mapping entité → DTO.
* `config/DataSeeder.java` — jeu de données de démonstration.

## 3. Choix de conception de l'API

| Sujet | Choix | Raison |
|---|---|---|
| Verbes | `GET` lecture, `POST` création, `PATCH` modification partielle, `DELETE` suppression | sûreté et idempotence ; `PATCH` évite d'envoyer les champs inchangés |
| Identifiants | générés par le serveur, exposés en chaînes | conformité au contrat et absence de collision |
| Champs serveur | `registerDate`, `publishDate`, `picture` en lecture seule | cohérence de l'historique |
| `email` / `owner` | requis à la création, interdits au `PATCH` | identité et propriété immuables |
| Cascade | explicite dans le service, dans une transaction | intégrité référentielle (relations obligatoires) |
| Tri | du plus récent au plus ancien, départage par identifiant | comportement déterministe et paginable |
| Erreurs | enveloppe unique `{code, message, details, path, timestamp}` | contrat stable pour les clients |

## 4. Image Docker

Le `Dockerfile` suit le patron multi-étages :

```mermaid
flowchart LR
    A[maven:3.9-eclipse-temurin-17] -->|mvn -DskipTests package| B[jar exécutable]
    B --> C[eclipse-temurin:17-jre]
    C --> D[utilisateur non-root app]
    D --> E[ENTRYPOINT java -jar /app/app.jar]
```

* L'étage de build récupère les dépendances et compile ; les tests ont déjà été
  joués par le job `Build` du pipeline.
* L'étage d'exécution ne contient qu'un JRE et le fat jar : surface d'attaque et
  taille d'image réduites.
* `.dockerignore` exclut `target/`, `.idea/`, `.git/` et les fichiers `.iml`.

## 5. Pipeline CI/CD

```mermaid
sequenceDiagram
    participant Dev as Développeur
    participant GH as GitHub Actions
    participant Reg as GHCR
    participant Host as Runner Docker

    Dev->>GH: push main
    GH->>GH: Job 1 — mvn clean verify (10 tests)
    GH->>Reg: Job 2 — login avec GITHUB_TOKEN
    GH->>Reg: push sha-<commit> et latest
    GH->>Reg: Job 3 — docker pull sha-<commit>
    Reg-->>Host: image
    Host->>Host: docker compose up -d
    Host->>Host: curl /api/info et /api/users
    GH->>GH: Job 4 — archive evidence + commit [skip ci]
```

### Déclenchement et arrêt sur erreur

Le workflow est déclenché par `push` sur `main` et par `workflow_dispatch`.
Les jobs `package` et `deploy` déclarent `needs` sur le job précédent : une
compilation ou des tests en échec arrêtent donc le pipeline avant la publication
et le déploiement.

### Tags et traçabilité

Chaque image porte deux tags :

* `sha-<commit>` — liaison exacte avec le commit source ;
* `latest` — pointeur vers la dernière version de la branche principale.

Un label OCI `org.opencontainers.image.revision` porte également le SHA du commit.
Le digest renvoyé par `docker/build-push-action` est archivé dans `image.txt`.

### Sécurité

Aucun secret n'est écrit dans le dépôt. La connexion au registre utilise
`secrets.GITHUB_TOKEN`, fourni automatiquement, avec les permissions :

* `packages: write` — publication de l'image ;
* `contents: write` — archivage des preuves dans `evidence/`.

### Déploiement

Le runner GitHub fournit un environnement Docker avec Compose v2. Le job
de déploiement tire l'image **depuis le registre** (aucune image locale n'existe
sur un runner neuf), lance `docker compose up -d`, attend que le port 8080
réponde, puis vérifie les réponses de `/api/info` et `/api/users`.

La base H2 étant embarquée dans l'application, aucun service de base de données
supplémentaire n'est démarré. Le fichier `docker-compose.yml` reste le point
d'entrée unique et peut accueillir un service additionnel sans modifier le
workflow.

### Preuves d'exécution

Chaque job dépose ses journaux dans `evidence/run-<sha>/` via un artifact ;
un dernier job les télécharge, rédige `SUMMARY.md` et les commit avec `[skip ci]`
pour ne pas redéclencher le pipeline. Les captures d'écran du rapport sont générées
à partir de ces fichiers.
