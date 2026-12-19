#!/usr/bin/env bash
set -Eeuo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
BACKEND_URL="${1:-${BACKEND_BASE_URL:-http://10.0.2.2:8080/}}"
TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
EVIDENCE_DIR="$ROOT_DIR/evidencias"
LOG_FILE="$EVIDENCE_DIR/evaluacion-$TIMESTAMP.log"

mkdir -p "$EVIDENCE_DIR"
cd "$ROOT_DIR"
exec > >(tee "$LOG_FILE") 2>&1

printf 'Evaluacion Trato Hecho\n'
printf 'Fecha: %s\n' "$(date --iso-8601=seconds)"
printf 'Backend configurado para el APK: %s\n\n' "$BACKEND_URL"

./gradlew --rerun-tasks \
  :backend:test \
  :app:testDebugUnitTest \
  :app:jacocoTestReport \
  :app:jacocoTestCoverageVerification \
  :app:assembleDebug \
  "-PbackendBaseUrl=$BACKEND_URL"

python3 - <<'PY'
from pathlib import Path
from xml.etree import ElementTree

groups = {
    "Android unit tests": Path("app/build/test-results/testDebugUnitTest"),
    "Backend tests": Path("backend/build/test-results/test"),
}
totals = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}

for label, directory in groups.items():
    reports = sorted(directory.glob("TEST-*.xml"))
    if not reports:
        raise SystemExit(f"ERROR: no se encontraron informes XML en {directory}")
    group = {key: 0 for key in totals}
    for report in reports:
        suite = ElementTree.parse(report).getroot()
        for key in group:
            group[key] += int(suite.attrib.get(key, 0))
    totals = {key: totals[key] + group[key] for key in totals}
    print(
        f"{label}: {group['tests']} tests, {group['failures']} fallos, "
        f"{group['errors']} errores, {group['skipped']} omitidos"
    )

print(
    f"TOTAL: {totals['tests']} tests, {totals['failures']} fallos, "
    f"{totals['errors']} errores, {totals['skipped']} omitidos"
)
if totals["tests"] == 0 or totals["failures"] or totals["errors"]:
    raise SystemExit("ERROR: la validacion de tests no paso")
PY

test -f app/build/reports/jacoco/jacocoTestReport/html/index.html
test -f app/build/outputs/apk/debug/app-debug.apk

printf '\nCobertura HTML: app/build/reports/jacoco/jacocoTestReport/html/index.html\n'
printf 'Informe Android: app/build/reports/tests/testDebugUnitTest/index.html\n'
printf 'Informe backend: backend/build/reports/tests/test/index.html\n'
printf 'APK debug: app/build/outputs/apk/debug/app-debug.apk\n'
printf 'Evidencia guardada en: %s\n' "$LOG_FILE"