#!/usr/bin/env bash
set -euo pipefail                      # stop at errors, unknown names and failures inside a pipe

target=${1:?"usage: backup.sh <folder>"}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT             # tidy up, whatever happens

retry() {                              # three tries, with a longer wait each time
    local wait=1
    for attempt in 1 2 3; do
        "$@" && return 0
        echo "try $attempt failed" >&2
        if [ "$attempt" -lt 3 ]; then sleep "$wait"; fi
        wait=$((wait * 2))
    done
    return 1
}

name="$(basename "$target")-$(date +%F-%H%M).tgz"
tar -czf "$work/$name" -C "$target" .
retry cp "$work/$name" "${BACKUP_DIR:-/backup}/"
echo "saved $name"
