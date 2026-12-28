#!/usr/bin/env bash
# Launch the built production jar with Fabric Loader via HeadlessMC (no display) and validate the smoke log.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

mkdir -p run build

HMC_HOME="$ROOT/run/headlessmc"
MC_DIR="$HMC_HOME/mc"
GAME_DIR="$HMC_HOME/game"
export XDG_DATA_HOME="$HMC_HOME/data"
export XDG_CONFIG_HOME="$HMC_HOME/config"
export XDG_CACHE_HOME="$HMC_HOME/cache"
PROFILE="industrialforegoing-headlessmc"
CLIENT_LOG="$ROOT/build/headlessmc-client-smoke.log"
GAME_LOG="$GAME_DIR/logs/latest.log"

HMC="${HEADLESSMC_BIN:-}"
if [ -z "$HMC" ]; then
  if command -v headlessmc >/dev/null 2>&1; then
    HMC="$(command -v headlessmc)"
  else
    HMC="$HMC_HOME/bin/headlessmc"
    if [ ! -x "$HMC" ]; then
      mkdir -p "$(dirname "$HMC")"
      curl -fsSL https://headlesshq.github.io/headlessmc/install.sh | HEADLESSMC_INSTALL_DIR="$(dirname "$HMC")" HEADLESSMC_NO_COMPLETIONS=1 sh
    fi
  fi
fi

JAR=$(find build/libs -maxdepth 1 -name 'industrialforegoing-fabric-*.jar' ! -name '*-sources.jar' ! -name '*-dev.jar' | head -n 1)
if [ -z "$JAR" ] || [ ! -f "$JAR" ]; then
  echo "Built mod jar is missing; run ./gradlew build first." >&2
  exit 1
fi
FABRIC_API_VERSION=$(sed -n 's/^fabric_api_version=//p' gradle.properties)
if [ -z "$FABRIC_API_VERSION" ]; then
  echo "fabric_api_version is missing from gradle.properties" >&2
  exit 1
fi
FABRIC_API_JAR=$(find "${GRADLE_USER_HOME:-$HOME/.gradle}/caches" -name "fabric-api-${FABRIC_API_VERSION}.jar" 2>/dev/null | head -n 1 || true)
if [ -z "$FABRIC_API_JAR" ] || [ ! -f "$FABRIC_API_JAR" ]; then
  mkdir -p "$HMC_HOME/downloads"
  FABRIC_API_JAR="$HMC_HOME/downloads/fabric-api-${FABRIC_API_VERSION}.jar"
  if [ ! -f "$FABRIC_API_JAR" ]; then
    curl -fsSL "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/${FABRIC_API_VERSION//+/%2B}/fabric-api-${FABRIC_API_VERSION}.jar" -o "$FABRIC_API_JAR"
  fi
fi

# Prepare the same superflat smoke world used by the dev client smoke test.
./scripts/prepare_smoke_world.sh

mkdir -p "$MC_DIR" "$GAME_DIR"
if ! "$HMC" profile list 2>/dev/null | grep -q "$PROFILE"; then
  if ! "$HMC" profile add -n "$PROFILE" --mc "$MC_DIR" -d "$GAME_DIR" fabric 1.21.1 > "$ROOT/build/headlessmc-profile.log" 2>&1; then
    tail -80 "$ROOT/build/headlessmc-profile.log" >&2
    exit 1
  fi
fi

rm -rf "$GAME_DIR/mods"
mkdir -p "$GAME_DIR/mods" "$GAME_DIR/saves"
cp "$JAR" "$GAME_DIR/mods/"
cp "$FABRIC_API_JAR" "$GAME_DIR/mods/"
rm -rf "$GAME_DIR/saves/smokeworld"
cp -a "$ROOT/run/saves/smokeworld" "$GAME_DIR/saves/smokeworld"
cat > "$GAME_DIR/options.txt" <<'OPTIONS'
pauseOnLostFocus:false
onboardAccessibility:false
skipMultiplayerWarning:true
tutorialStep:none
narrator:0
lang:en_us
OPTIONS

rm -f "$CLIENT_LOG" "$GAME_LOG"
"$HMC" launch --offline --headless \
  -j "-Xmx2G -Dindustrialforegoing.smoke.openGui=true" \
  -g "--quickPlaySingleplayer smokeworld" "$PROFILE" > "$CLIENT_LOG" 2>&1 &
CLIENT_PID=$!

cleanup() {
  kill -TERM -P "$CLIENT_PID" 2>/dev/null || true
  kill -TERM "$CLIENT_PID" 2>/dev/null || true
  pkill -TERM -f -- "$GAME_DIR" 2>/dev/null || true
  sleep 1
  pkill -KILL -f -- "$GAME_DIR" 2>/dev/null || true
}
trap cleanup EXIT

DEADLINE=$((SECONDS + ${HMC_SMOKE_TIMEOUT:-600}))
while [ $SECONDS -lt $DEADLINE ]; do
  if [ -f "$GAME_LOG" ] && grep -q 'Smoke base localization check' "$GAME_LOG"; then
    break
  fi
  if ! kill -0 "$CLIENT_PID" 2>/dev/null; then
    break
  fi
  sleep 2
done

if [ ! -f "$GAME_LOG" ] || ! grep -q 'Smoke base localization check' "$GAME_LOG"; then
  echo "HeadlessMC client did not complete smoke checks; tail of game log:" >&2
  tail -80 "$GAME_LOG" 2>/dev/null >&2 || true
  echo "Tail of HeadlessMC log:" >&2
  tail -30 "$CLIENT_LOG" 2>/dev/null | tr '\r' '\n' >&2 || true
  exit 1
fi
sleep 2

python3 scripts/check_client_log.py "$GAME_LOG" --headless
