#!/usr/bin/env bash
# Launch real Minecraft 1.21.11/Fabric to detect runtime mixin errors that
# Java compilation and static JAR inspection cannot catch.
set -euo pipefail
mkdir -p run
printf 'eula=true\n' > run/eula.txt
log_file="$PWD/server-smoke.log"
: > "$log_file"

# New process group so Gradle, Minecraft and child Java processes are cleaned up.
setsid gradle runServer --no-daemon --console=plain > "$log_file" 2>&1 &
server_group=$!
cleanup() {
  kill -- "-$server_group" 2>/dev/null || true
  wait "$server_group" 2>/dev/null || true
}
trap cleanup EXIT

for attempt in $(seq 1 80); do
  if grep -Eq 'Mixin apply for mod characterstyles failed|InvalidInjectionException|MixinTransformerError|Minecraft has crashed|A critical error has occurred' "$log_file"; then
    echo 'Minecraft startup failed: bad mixin or runtime crash'
    tail -n 180 "$log_file"
    exit 1
  fi
  if grep -Eq 'Done \([0-9.,]+s\)!|Done \(' "$log_file"; then
    echo 'Minecraft 1.21.11 headless server startup succeeded with characterstyles mod.'
    tail -n 24 "$log_file"
    exit 0
  fi
  if ! kill -0 "$server_group" 2>/dev/null; then
    echo 'Minecraft server stopped before reaching ready state.'
    tail -n 180 "$log_file"
    exit 1
  fi
  sleep 3
done

echo 'Minecraft failed to reach the ready state within the smoke-test limit.'
tail -n 180 "$log_file"
exit 1
