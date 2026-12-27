#!/usr/bin/env bash
# Run the Fabric GameTests against a headless dedicated server and check the JUnit report.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT"
mkdir -p run/gametest
printf 'eula=true\n' > run/gametest/eula.txt
rm -f build/gametest-junit.xml
timeout 180 ./gradlew :runGametestServer ${GRADLE_EXTRA_ARGS:-} --console=plain > build/gametest.log 2>&1 || true
if [ ! -f build/gametest-junit.xml ]; then
  echo "GameTest report missing; tail of log:" >&2
  tail -60 build/gametest.log >&2
  exit 1
fi
python3 - <<'PY'
import xml.etree.ElementTree as ET, sys
root = ET.parse('build/gametest-junit.xml').getroot()
failures = []
tests = 0
for case in root.iter('testcase'):
    tests += 1
    for tag in ('failure', 'error'):
        for node in case.findall(tag):
            failures.append(f"{case.get('name')}: {node.get('message') or node.text}")
print(f"GameTests: {tests - len(failures)}/{tests} passed")
if failures:
    for f in failures:
        print("FAIL:", f)
    sys.exit(1)
if tests == 0:
    print("FAIL: no tests found")
    sys.exit(1)
PY
