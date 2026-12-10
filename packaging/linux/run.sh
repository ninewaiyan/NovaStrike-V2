#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
"$SCRIPT_DIR/ensure-audio.sh"

for candidate in \
    "$SCRIPT_DIR/../../target/dist/NovaStrike/bin/NovaStrike" \
    "$SCRIPT_DIR/NovaStrike/bin/NovaStrike" \
    "/opt/novastrike/bin/NovaStrike"; do
    if [ -x "$candidate" ]; then
        exec "$candidate" "$@"
    fi
done

if command -v novastrike >/dev/null 2>&1; then
    exec novastrike "$@"
fi

echo "NovaStrike was not found." >&2
echo "Build the portable app image with:" >&2
echo "  mvn -DskipTests verify -Ppackage-app-image" >&2
echo "or install the .deb with:" >&2
echo "  sudo ./packaging/linux/install.sh" >&2
exit 1
