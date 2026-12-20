# Runbook — exploitation du pipeline CI/CD

Ce guide décrit les commandes utiles pour vérifier, reproduire et dépanner le
pipeline du Devoir 2. Auteur : **Hamza Sibous** (co-auteur : Hanae El Haddani).

---

## 1. Déclencher le pipeline

Le pipeline se déclenche automatiquement à chaque push sur `main` :

```bash
git add .
git commit -m "ma modification"
git push git@github.com:hamzasibous/DevOps.git main
```

Le déclenchement manuel est possible depuis l'onglet **Actions** du dépôt
(bouton *Run workflow*). Les commits de documentation utilisent `[skip ci]`
dans leur message pour éviter un run inutile.

## 2. Vérifier l'état d'un run

Dans l'onglet **Actions** : le run porte le message du commit et affiche quatre jobs.
Le résultat de chaque étape est aussi archivé dans le dépôt :

```bash
git pull
cat evidence/run-<sha>/SUMMARY.md        # tableau des 3 résultats
cat evidence/run-<sha>/build-summary.txt # résumé Maven + tests
cat evidence/run-<sha>/image.txt         # tags et digest de l'image
cat evidence/run-<sha>/deploy.log        # docker pull, compose ps, curl -i
cat evidence/run-<sha>/api-info.json     # version déployée
```

## 3. Vérifier l'image dans le registre

```bash
docker login ghcr.io -u <votre-login>     # mot de passe = PAT avec droit packages:read
docker pull ghcr.io/hamzasibous/devops:latest
docker pull ghcr.io/hamzasibous/devops:sha-<commit>
docker image inspect ghcr.io/hamzasibous/devops:latest \
  --format '{{index .Config.Labels "org.opencontainers.image.revision"}}'
```

Le tag `sha-<commit>` identifie précisément le code source ; `latest` suit la
branche principale. Le digest publié est consigné dans `image.txt`.

## 4. Reproduire le déploiement en local

```bash
cd tp1
docker build -t ghcr.io/hamzasibous/devops:local .
cd ..
IMAGE=ghcr.io/hamzasibous/devops:local docker compose up -d
scripts/verify-deployment.sh http://localhost:8080
docker compose logs -f api
docker compose down
```

Sans Docker, le jar peut être lancé directement :

```bash
cd tp1
mvn -B clean verify
java -jar target/tp1-0.0.1-SNAPSHOT.jar
curl -i http://localhost:8080/api/info
```

## 5. Dépannage

| Symptôme | Cause probable | Action |
|---|---|---|
| Le job Build échoue sur un test | régression fonctionnelle | lire `build-summary.txt` ; corriger puis repousser. Les jobs suivants ne démarrent pas, c'est voulu. |
| `denied: unauthorized` lors du push image | permissions du workflow | vérifier `permissions: packages: write` et l'usage de `secrets.GITHUB_TOKEN`. Ne jamais committer de PAT. |
| `docker pull` échoue au déploiement | image non publiée ou tag erroné | comparer le tag dans `image.txt` et `IMAGE_REF` dans le workflow. |
| Le test HTTP échoue | démarrage Spring trop lent | la boucle attend 30 × 2 s ; augmenter le nombre de tentatives si besoin. |
| `curl` renvoie `404 PATH_NOT_FOUND` | mauvais chemin | se référer à `docs/API_REFERENCE.md`. |
| Aucune contribution visible sur le profil | dépôt privé / rôle insufficient | vérifier « Private contributions » dans les paramètres du profil et que l'auteur est bien collaborateur du dépôt. |

## 6. Restauration (rollback)

Chaque image étant immuable et taggée par commit, revenir à une version précédente
consiste à redéployer son tag :

```bash
IMAGE=ghcr.io/hamzasibous/devops:sha-<commit-precedent> docker compose up -d
scripts/verify-deployment.sh http://localhost:8080
```

## 7. Bonnes pratiques appliquées

* aucun secret dans le dépôt : uniquement `secrets.GITHUB_TOKEN` ;
* image reconstruite à chaque commit, jamais réutilisée d'un run précédent ;
* tests exécutés avant la publication de l'image ;
* preuves d'exécution versionnées dans `evidence/` ;
* `[skip ci]` sur les commits de documentation et d'archive.
