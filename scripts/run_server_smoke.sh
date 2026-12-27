#!/usr/bin/env bash
# Boot the dedicated server in the dev environment, wait for startup, stop it, and validate the log.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"

mkdir -p run
printf 'eula=true\n' > run/eula.txt
if [ ! -f run/server.properties ]; then
  printf 'online-mode=false\nlevel-name=world\nlevel-type=minecraft\\:normal\ndifficulty=peaceful\nmax-tick-time=-1\n' > run/server.properties
fi

LOG="$ROOT/build/server-smoke.log"
rm -f run/logs/latest.log
FIFO=$(mktemp -u /tmp/if-server-in.XXXXXX)
mkfifo "$FIFO"
cleanup() {
  rm -f "$FIFO"
}
trap cleanup EXIT

(./gradlew :runServer ${GRADLE_EXTRA_ARGS:-} --console=plain > "$LOG" 2>&1) < "$FIFO" &
SERVER_PID=$!
exec 3>"$FIFO"

DEADLINE=$((SECONDS + 120))
STARTED=0
while [ $SECONDS -lt $DEADLINE ]; do
  if [ -f run/logs/latest.log ] && grep -q 'Done (' run/logs/latest.log; then
    STARTED=1
    break
  fi
  if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    break
  fi
  sleep 1
done

if [ "$STARTED" = "1" ]; then
  sleep 2
  echo stop >&3
fi
exec 3>&-
wait "$SERVER_PID" || true

if [ "$STARTED" != "1" ]; then
  echo "Server did not reach 'Done ('; tail of gradle log:" >&2
  tail -40 "$LOG" >&2
  exit 1
fi

python3 scripts/check_server_log.py run/logs/latest.log
