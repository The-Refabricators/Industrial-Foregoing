#!/usr/bin/env bash
# Boot the client on display :0 into a prepared superflat world, verify rendering, and capture a screenshot.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

mkdir -p run build

# 1. Prepare a fresh superflat smoke world on a dedicated server and place test blocks.
SMOKE_WORLD=smoke_world
rm -rf "run/$SMOKE_WORLD" "run/saves/smokeworld"
mkdir -p run/saves
printf 'eula=true\n' > run/eula.txt
cat > run/server.properties <<'EOF'
online-mode=false
level-name=smoke_world
level-type=minecraft\:flat
generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}]}
difficulty=peaceful
max-tick-time=-1
spawn-protection=0
EOF

SERVER_LOG="$ROOT/build/client-smoke-world-server.log"
rm -f run/logs/latest.log
FIFO=$(mktemp -u /tmp/if-world-in.XXXXXX)
mkfifo "$FIFO"
cleanup() {
  rm -f "$FIFO"
}
trap cleanup EXIT
(./gradlew :runServer ${GRADLE_EXTRA_ARGS:-} --console=plain > "$SERVER_LOG" 2>&1) < "$FIFO" &
SERVER_PID=$!
exec 3>"$FIFO"
DEADLINE=$((SECONDS + 120))
STARTED=0
while [ $SECONDS -lt $DEADLINE ]; do
  if [ -f run/logs/latest.log ] && grep -q 'Done (' run/logs/latest.log && kill -0 "$SERVER_PID" 2>/dev/null; then
    STARTED=1
    break
  fi
  if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    break
  fi
  sleep 1
done
if [ "$STARTED" != "1" ]; then
  echo "Smoke world server did not start; tail:" >&2
  tail -40 "$SERVER_LOG" >&2
  exit 1
fi
cat >&3 <<'EOF'
time set day
gamerule spawnRadius 0
setworldspawn 0 -60 0
setblock -4 -60 3 industrialforegoing:dissolution_chamber
setblock -2 -60 3 industrialforegoing:fluid_extractor
setblock 0 -60 3 industrialforegoing:conveyor
setblock 0 -60 2 industrialforegoing:dissolution_chamber
setblock 2 -60 3 industrialforegoing:transporter
setblock 4 -60 3 industrialforegoing:machine_frame_pity
setblock -4 -60 5 industrialforegoing:latex[level=0]
setblock -2 -60 5 industrialforegoing:pink_slime_block
setblock 0 -60 5 industrialforegoing:infinity_backpack_block
setblock 2 -60 5 industrialforegoing:pitiful_generator
setblock 4 -60 5 industrialforegoing:bioreactor
stop
EOF
exec 3>&-
wait "$SERVER_PID" || true

cp -a "run/$SMOKE_WORLD" "run/saves/smokeworld"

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
rm -f "$CLIENT_LOG" build/client-smoke.png run/logs/latest.log
DISPLAY=:0 ./gradlew :runClient -PquickPlay=smokeworld -PsmokeGui ${GRADLE_EXTRA_ARGS:-} --console=plain > "$CLIENT_LOG" 2>&1 &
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
sleep 8
mkdir -p run/screenshots
rm -f run/screenshots/*.png
DISPLAY=:0 /usr/lib/jvm/default-jdk/bin/java scripts/KeyHelper.java f2
sleep 2
SHOT=$(ls -t run/screenshots/*.png 2>/dev/null | head -1)
if [ -n "$SHOT" ]; then
  cp "$SHOT" build/client-smoke.png
fi
kill "$CLIENT_PID" 2>/dev/null || true
pkill -f "fabric.dli.config=$ROOT/.gradle/loom-cache/launch.cfg" 2>/dev/null || true
sleep 2

python3 scripts/check_client_log.py run/logs/latest.log build/client-smoke.png
