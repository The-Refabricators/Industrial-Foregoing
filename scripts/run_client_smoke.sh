#!/usr/bin/env bash
# Boot the client on display :0 into a prepared superflat world, verify rendering, and capture a screenshot.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

mkdir -p run build

# 1. Prepare a fresh superflat smoke world on a dedicated server and place test blocks.
./scripts/prepare_smoke_world.sh

# 2. Ensure the client does not stop at onboarding or pause when the window loses focus.
python3 - <<'PY'
import os
path = "run/options.txt"
lines = open(path, encoding="utf-8").read().splitlines() if os.path.exists(path) else []
wanted = {"onboardAccessibility": "false", "pauseOnLostFocus": "false", "skipMultiplayerWarning": "true", "tutorialStep": "none", "fullscreen": "true"}
result = []
seen = set()
for line in lines:
    key = line.split(":", 1)[0]
    if key in wanted:
        if key in seen:
            continue
        result.append(f"{key}:{wanted[key]}")
        seen.add(key)
    else:
        result.append(line)
for key, value in wanted.items():
    if key not in seen:
        result.append(f"{key}:{value}")
open(path, "w", encoding="utf-8").write("\n".join(result) + "\n")
PY

# 3. Launch the client with quick play into the smoke world and capture a screenshot.
CLIENT_LOG="$ROOT/build/client-smoke.log"
rm -f "$CLIENT_LOG" build/client-smoke.png run/logs/latest.log run/screenshots/client-smoke.png build/client-smoke-lens.png run/screenshots/client-smoke-lens.png build/client-smoke-jade.png run/screenshots/client-smoke-jade.png
DISPLAY=:0 ./gradlew :runClient -PquickPlay=smokeworld -PsmokeGui -PsmokeToolPose ${GRADLE_EXTRA_ARGS:-} --console=plain > "$CLIENT_LOG" 2>&1 &
CLIENT_PID=$!
DEADLINE=$((SECONDS + 180))
IN_WORLD=0
while [ $SECONDS -lt $DEADLINE ]; do
  if [ -f run/logs/latest.log ] && grep -q 'Loaded 2 advancements' run/logs/latest.log; then
    IN_WORLD=1
    break
  fi
  if ! kill -0 "$CLIENT_PID" 2>/dev/null; then
    break
  fi
  sleep 2
done
if [ "$IN_WORLD" != "1" ]; then
  echo "Client did not reach the world; tail:" >&2
  tail -60 "$CLIENT_LOG" >&2
  kill "$CLIENT_PID" 2>/dev/null || true
  exit 1
fi
DEADLINE=$((SECONDS + 45))
while [ $SECONDS -lt $DEADLINE ] && kill -0 "$CLIENT_PID" 2>/dev/null; do
  if grep -q 'Smoke lens screenshot:' run/logs/latest.log; then
    break
  fi
  sleep 1
done
if [ -s run/screenshots/client-smoke.png ]; then
  cp run/screenshots/client-smoke.png build/client-smoke.png
fi
if [ -s run/screenshots/client-smoke-lens.png ]; then
  cp run/screenshots/client-smoke-lens.png build/client-smoke-lens.png
fi
if [ -s run/screenshots/client-smoke-jade.png ]; then
  cp run/screenshots/client-smoke-jade.png build/client-smoke-jade.png
fi
kill "$CLIENT_PID" 2>/dev/null || true
DLI_MATCH="fabric.dli.config=$ROOT/.gradle/loom-cache/launch.cfg"
pkill -f "$DLI_MATCH" 2>/dev/null || true
STOP_DEADLINE=$((SECONDS + 15))
while [ $SECONDS -lt $STOP_DEADLINE ]; do
  if ! kill -0 "$CLIENT_PID" 2>/dev/null && ! pgrep -f "$DLI_MATCH" >/dev/null 2>&1; then
    break
  fi
  sleep 1
done
pkill -9 -f "$DLI_MATCH" 2>/dev/null || true
wait "$CLIENT_PID" 2>/dev/null || true

python3 scripts/check_client_log.py run/logs/latest.log build/client-smoke.png
