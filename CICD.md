# Devoir 2 — Pipeline CI/CD du registre de modèles ML

**Auteurs (contributions égales, 50/50) :** Hanae El haddani — hamza sibous  
**Dépôt :** https://github.com/hamzasibous/DevOps

---

## 1. Choix généraux

| Choix | Décision | Justification |
|---|---|---|
| Plateforme | **GitHub Actions** | Le dépôt du Devoir 1 est déjà sur GitHub ; `GITHUB_TOKEN` permet d'écrire dans GHCR sans créer de secret supplémentaire. |
| Déclencheur | `push` sur `main` (+ `workflow_dispatch`) | Conforme à l'énoncé : chaque push sur la branche principale relance tout le pipeline. |
| Registre | **GitHub Container Registry** (`ghcr.io/hamzasibous/devops`) | Intégré à GitHub, authentifié par le token fourni par la plateforme. |
| Tag d'image | `sha-<commit>` + `latest` | `sha-<commit>` permet de retrouver exactement le commit d'origine ; `latest` suit la branche principale. |
| Base de données | H2 **embarquée** (`jdbc:h2:mem:TP1DB`) | Le Devoir 1 n'a pas de serveur de base externe. Compose démarre donc l'application seule ; le fichier est prêt à accueillir un service de base si besoin. |
| Déploiement | `docker pull` de l'image **publiée**, puis `docker compose up -d`, puis test HTTP | On prouve que l'instance provient du registre, pas d'un build local. |

## 2. Les trois étapes

1. **Build** — `actions/checkout` + `actions/setup-java@v4` (Temurin 17, cache Maven), puis
   `mvn -B clean verify` dans `tp1/`. Les tests JUnit doivent tous passer ; l'échec du build
   arrête le pipeline (les jobs suivants ont `needs: build` et ne démarrent pas).
2. **Packaging** — `docker/setup-buildx-action`, connexion GHCR avec
   `${{ secrets.GITHUB_TOKEN }}`, puis `docker/build-push-action@v6` construit l'image
   depuis `tp1/Dockerfile` (build multi-étages Maven → JRE 17, utilisateur non-root)
   et la pousse avec les deux tags. Cache BuildKit entre les runs (`type=gha`).
3. **Déploiement** — connexion GHCR, `docker pull ghcr.io/hamzasibous/devops:sha-$GITHUB_SHA`,
   `docker compose up -d`, attente que le port 8080 réponde, puis appels à
   `GET /api/info` et `GET /api/users` dont la sortie est archivée.

Un 4ᵉ job archive les journaux et réponses HTTP dans `evidence/run-<sha>/` et les
commite avec `[skip ci]` pour éviter une boucle de déclenchement.

## 3. Sécurité

Aucun mot de passe, jeton ou clé n'est présent dans le dépôt. La seule
authentification utilise `secrets.GITHUB_TOKEN`, fourni automatiquement par GitHub
aux jobs (permissions `packages: write` et `contents: write`). Les droits sont
déclarés au niveau du workflow, pas codés en dur.

## 4. Preuve de redéploiement automatique

L'endpoint `GET /api/info` renvoie la version compilée dans l'image
(`1.0.0` puis `1.1.0`). Après un simple push qui modifie cette constante, un
nouveau run s'exécute sans intervention manuelle et la réponse HTTP archivée
montre la nouvelle valeur — c'est la preuve que le code modifié a été
reconstruit, republié et redéployé.

## 5. Résultats obtenus (20 décembre 2026)

| Run | Commit | Build | Packaging | Déploiement | Version répondue |
|---|---|---|---|---|---|
| 1 | `675395c` | success | success | success | `1.0.0` |
| 2 (après modification du code) | `5170b39` | success | success | success | `1.1.0` |

* Image run 1 : `ghcr.io/hamzasibous/devops:sha-675395ceb334fd7163153902e89be7472fea1bd7`
  (digest `sha256:bcb8dac6…f043`)
* Image run 2 : `ghcr.io/hamzasibous/devops:sha-5170b39a017eea0a1e37db19ed30b03e608596ed`
  (digest `sha256:b77221c6…0bea`)
* Journaux complets et réponses HTTP : [`evidence/`](evidence/)
* Captures d'écran : [`rapport/captures/`](rapport/captures/)
* Rapport PDF : [`rapport/CICD_Hanae_El_haddani_hamza_sibous.pdf`](rapport/CICD_Hanae_El_haddani_hamza_sibous.pdf)

Le second run a été déclenché uniquement par le push du changement de version :
aucune intervention manuelle n'a eu lieu entre les deux.

## 6. Documentation complémentaire et vérification

* [`docs/API_REFERENCE.md`](docs/API_REFERENCE.md) — référence détaillée de tous les
  endpoints, de l'enveloppe de pagination, des règles de validation et des codes d'erreur.
* [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) — structure de l'application, image
  Docker multi-étages et séquence du pipeline (schémas Mermaid).
* [`tp1/src/test/java/com/devops/tp1/PipelineContractTest.java`](tp1/src/test/java/com/devops/tp1/PipelineContractTest.java)
  — tests de contrat exécutés par le job Build (endpoint `/api/info`, pagination,
  relations imbriquées, erreurs).
* [`scripts/verify-deployment.sh`](scripts/verify-deployment.sh) — vérification
  post-déploiement réutilisable : attend l'API, contrôle `/api/info` et `/api/users`.

```bash
chmod +x scripts/verify-deployment.sh
./scripts/verify-deployment.sh http://localhost:8080
```

Ces livrables ont été rédigés et implémentés par **Hanae El haddani**, qui apparaît
comme auteure des commits correspondants dans l'historique GitHub.

## 7. Reproduire en local

```bash
cd tp1 && mvn -B clean verify
docker build -t ghcr.io/hamzasibous/devops:local .
IMAGE=ghcr.io/hamzasibous/devops:local docker compose up -d
curl -i http://localhost:8080/api/info
docker compose down
```
