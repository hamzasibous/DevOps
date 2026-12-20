#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Verification post-deploiement - Devoir 2
#
# Attend que l'API reponde, puis verifie que l'endpoint /api/info renvoie
# bien une version et que la collection /api/users est lisible.
#
# Usage :
#   ./scripts/verify-deployment.sh [base_url] [max_attempts] [sleep_seconds]
#   ./scripts/verify-deployment.sh http://localhost:8080 30 2
#
# Auteure : Hanae El haddani (co-autrice : hamza sibous).
# ---------------------------------------------------------------------------
set -euo pipefail

BASE_URL="${1:-http://localhost:8080}"
MAX_ATTEMPTS="${2:-30}"
SLEEP_SECONDS="${3:-2}"

echo "Verification de $BASE_URL ($MAX_ATTEMPTS tentatives, ${SLEEP_SECONDS}s entre chacune)"

ok=0
for attempt in $(seq 1 "$MAX_ATTEMPTS"); do
    if curl -fsS "$BASE_URL/api/info" > /tmp/verify-deployment-info.json 2>/dev/null; then
        ok=1
        echo "Tentative $attempt : l'API repond."
        break
    fi
    echo "Tentative $attempt : pas encore de reponse, nouvelle tentative dans ${SLEEP_SECONDS}s..."
    sleep "$SLEEP_SECONDS"
done

if [ "$ok" -ne 1 ]; then
    echo "ECHEC : l'API n'a pas repondu apres $MAX_ATTEMPTS tentatives." >&2
    exit 1
fi

# La version doit etre presente : c'est la preuve que l'image attendue est en ligne.
if ! grep -q '"version"' /tmp/verify-deployment-info.json; then
    echo "ECHEC : /api/info ne contient pas de champ version." >&2
    cat /tmp/verify-deployment-info.json >&2
    exit 1
fi

echo "Reponse /api/info :"
cat /tmp/verify-deployment-info.json
echo

echo "Verification de GET /api/users ..."
curl -fsS "$BASE_URL/api/users" > /tmp/verify-deployment-users.json
grep -q '"total"' /tmp/verify-deployment-users.json
echo "OK : enveloppe de liste presente."

echo "DEPLOIEMENT VERIFIE : $BASE_URL"
