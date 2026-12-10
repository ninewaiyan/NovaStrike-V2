#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
"$SCRIPT_DIR/ensure-audio.sh"

DEB=""
if [ "$#" -ge 1 ]; then
    DEB="$1"
else
    for candidate in "$SCRIPT_DIR"/*.deb "$SCRIPT_DIR"/../../target/dist/*.deb; do
        if [ -f "$candidate" ]; then
            DEB="$candidate"
        fi
    done
fi

if [ -z "$DEB" ] || [ ! -f "$DEB" ]; then
    echo "NovaStrike .deb package not found." >&2
    echo "Usage: sudo ./packaging/linux/install.sh [path/to/novastrike.deb]" >&2
    echo "Build it first with: mvn -DskipTests verify -Ppackage-linux" >&2
    exit 1
fi

SUDO=""
if [ "$(id -u)" -ne 0 ]; then
    SUDO="sudo"
fi

echo "NovaStrike: installing $DEB"
$SUDO apt-get install -y "$DEB"
echo "NovaStrike installed. Run it with: novastrike"
