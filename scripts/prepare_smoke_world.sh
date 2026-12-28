#!/usr/bin/env bash
# Prepare a fresh superflat smoke world on a dedicated server and place test blocks.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

mkdir -p run build

SMOKE_WORLD=smoke_world
rm -rf "run/$SMOKE_WORLD" "run/saves/smokeworld"
mkdir -p run/saves
printf 'eula=true\n' > run/eula.txt
cat > run/server.properties <<'SERVER_PROPERTIES'
online-mode=false
level-name=smoke_world
level-type=minecraft\:flat
generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}]}
difficulty=peaceful
max-tick-time=-1
spawn-protection=0
SERVER_PROPERTIES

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
cat >&3 <<'COMMANDS'
time set day
gamerule spawnRadius 0
setworldspawn 0 -60 0
setblock -4 -60 3 industrialforegoing:dissolution_chamber
setblock -2 -60 3 industrialforegoing:fluid_extractor
setblock 0 -60 3 industrialforegoing:conveyor
setblock 0 -60 2 industrialforegoing:mob_crusher
setblock 2 -60 2 industrialforegoing:dissolution_chamber
setblock 2 -60 3 industrialforegoing:transporter
setblock 4 -60 3 industrialforegoing:machine_frame_pity
setblock -4 -60 5 industrialforegoing:latex[level=0]
setblock -2 -60 5 industrialforegoing:pink_slime_block
setblock 0 -60 5 industrialforegoing:infinity_backpack_block
setblock 2 -60 5 industrialforegoing:pitiful_generator
setblock 4 -60 5 industrialforegoing:bioreactor
stop
COMMANDS
exec 3>&-
wait "$SERVER_PID" || true

rm -rf "run/saves/smokeworld"
cp -aT "run/$SMOKE_WORLD" "run/saves/smokeworld"

# The ore washing chain only has recipes when something fills an ore dust tag.
DUST_PACK=run/saves/smokeworld/datapacks/smoke_dusts
mkdir -p "$DUST_PACK/data/c/tags/item/dusts"
printf '{"pack":{"pack_format":48,"description":"Smoke test ore dust"}}\n' > "$DUST_PACK/pack.mcmeta"
printf '{"values":["minecraft:iron_nugget"]}\n' > "$DUST_PACK/data/c/tags/item/dusts/iron.json"
