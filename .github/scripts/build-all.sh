#!/usr/bin/env bash
# Builds every plugin into dist/ and checks that its plugin.yml fits the code.
# Keeps going after an error, so that one run shows all broken plugins.
# To split the work: "build-all.sh 0 4" builds only the first of four parts.
set -u
cd "$(dirname "$0")/../.."
rm -rf dist
mkdir dist
failed=0
part=${1:-0}
parts=${2:-1}
number=0

for dir in */; do
  plugin=${dir%/}
  log=$(mktemp)

  if [ ! -f "$plugin/pom.xml" ] && [ ! -f "$plugin/build.gradle" ]; then
    continue
  fi
  number=$((number + 1))
  if [ $((number % parts)) -ne "$part" ]; then
    continue
  fi

  if [ -f "$plugin/pom.xml" ]; then
    output=target
    # Maven Central sometimes refuses with "too many requests" for a moment
    for pause in 30 90 0; do
      mvn -B -ntp -U -f "$plugin/pom.xml" clean package >"$log" 2>&1
      status=$?
      if [ $status -eq 0 ] || ! grep -q 'status code: 429' "$log"; then
        break
      fi
      sleep $pause
    done
  else
    output=build/libs
    # blacklist has no wrapper script of its own, so both Gradle plugins use the one from Killtoken
    bash Killtoken/gradlew --console=plain -p "$plugin" clean build >"$log" 2>&1
    status=$?
  fi

  if [ $status -ne 0 ]; then
    cat "$log"
    message=$(grep -E 'ERROR|error:|wrong|Could not' "$log" | head -n 15 | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}')
    echo "::error title=$plugin does not build::$message"
    failed=1
    continue
  fi

  cp "$plugin/$output/$plugin"-*-SNAPSHOT.jar "dist/$plugin.jar"

  if ! python3 .github/scripts/check-plugin.py "dist/$plugin.jar" "$plugin"; then
    failed=1
    continue
  fi

  # MockBukkit skips a test when it uses something MockBukkit cannot simulate. That must not look like a pass.
  # Only for Maven: Gradle does not print this summary.
  tests=$(grep -E 'Tests run:.*Skipped: [0-9]+$' "$log" | tail -n 1)
  if [ -f "$plugin/pom.xml" ] && [ -d "$plugin/src/test" ] && ! echo "$tests" | grep -q 'Skipped: 0$'; then
    cat "$log"
    echo "::error title=$plugin::Some tests were skipped or did not run"
    failed=1
    continue
  fi
  echo "OK: $plugin ${tests#*] }"
done

exit $failed
