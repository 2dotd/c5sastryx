#!/bin/sh
# Serialize ./kotlin build/test across agents sharing this working copy.
# Usage: scripts/locked.sh ./kotlin test -p jvm
LOCK="$(cd "$(dirname "$0")/.." && pwd)/.kotlin-build.lock"
while ! mkdir "$LOCK" 2>/dev/null; do
  # stale lock (> 20 min) cleanup
  if [ -n "$(find "$LOCK" -maxdepth 0 -mmin +20 2>/dev/null)" ]; then rmdir "$LOCK" 2>/dev/null; continue; fi
  sleep 3
done
trap 'rmdir "$LOCK" 2>/dev/null' EXIT INT TERM
"$@"
