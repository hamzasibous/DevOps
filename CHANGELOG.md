# Journal des modifications

Format : date — auteur — modification. Les runs GitHub Actions cités sont ceux du
20 décembre 2026.

Auteurs : Hanae El Haddani (`Hanae02-elhd`) et Hamza Sibous (`hamzasibous`).

---

## 2026-12-20 — Devoir 2 : pipeline CI/CD

### Hamza Sibous

* Ajout du `Dockerfile` multi-étages (Maven 17 → JRE 17, utilisateur non-root) dans `tp1/`.
* Ajout de `docker-compose.yml` : déploiement de l'image publiée dans GHCR sur le port 8080.
* Ajout de `.github/workflows/cicd.yml` : déclencheur `push` sur `main`, jobs
  Build → Packaging → Déploiement → Archive des preuves.
* Ajout de `InfoController` (`GET /api/info`) pour exposer la version déployée.
* Ajout de `.gitignore` (exclusion de `target/`, `.idea/`, `*.iml`, du log local).
* Rédaction de `CICD.md` : choix, sécurité, résultats des deux runs et liens vers les preuves.
* Premier run réussi : commit `675395c`, image
  `ghcr.io/hamzasibous/devops:sha-675395ceb334fd7163153902e89be7472fea1bd7`,
  digest `sha256:bcb8dac6…f043`, API à `1.0.0`.
* Ajout du rapport PDF `rapport/CICD_Hanae_El_haddani_hamza_sibous.pdf` (11 pages)
  et des 11 captures d'écran dans `rapport/captures/`.
* Mise à jour de `tp1/README.md` avec les liens vers le pipeline, les preuves et le rapport.
* Révision finale du rapport PDF : réécriture narrative, mise en page resserrée, noms des auteurs normalisés (Hanae El Haddani & Hamza Sibous), retrait des éléments superflus de la couverture et ajout de la capture des contributeurs GitHub.

### Hanae El Haddani

* Modification de la constante `VERSION` de `1.0.0` à `1.1.0` — déclenchement automatique
  du second run, sans intervention manuelle.
* Second run réussi : commit `5170b39`, image
  `ghcr.io/hamzasibous/devops:sha-5170b39a017eea0a1e37db19ed30b03e608596ed`,
  digest `sha256:b77221c6…0bea`, API à `1.1.0`.
* Rédaction de `docs/API_REFERENCE.md` : référence complète des endpoints, enveloppe de
  pagination, validation, erreurs, jeu de données et collection Postman.
* Rédaction de `docs/ARCHITECTURE.md` : structure de l'application, image Docker et
  séquence du pipeline (schémas Mermaid).
* Ajout de `PipelineContractTest` (6 tests : `/api/info`, enveloppe de liste, relations,
  bornes de pagination, identifiants invalides, chemin inconnu) — 16 tests au total.
* Ajout de `scripts/verify-deployment.sh` : vérification post-déploiement réutilisable.

### Automatisation

* Deux commits d'archive des preuves (`[skip ci]`) générés par `github-actions[bot]`
  dans `evidence/run-<sha>/` : journaux Maven, tags d'image, sortie `docker compose ps`
  et réponses HTTP.

## 2026-12-13 → 2026-12-19 — Devoir 1 : API REST

* Mise en place du projet Spring Boot 4.2 / Java 17 / Maven, JPA + H2 en mémoire.
* Modélisation des ressources `User`, `Model`, `Evaluation`, `Location` et des tags.
* Contrôleurs REST, DTO, services transactionnels, repositories Spring Data JPA.
* Bean Validation, gestion d'erreurs centralisée, pagination et tri.
* Jeu de données de démonstration et collection Postman.
* 10 tests JUnit de bout en bout.
