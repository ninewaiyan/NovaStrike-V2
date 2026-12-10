#!/usr/bin/env bash
set -euo pipefail

# NovaStrike uses Java Sound, which needs the system ALSA library. The
# PulseAudio/PipeWire bridge is installed too so desktop audio routing works.
if ldconfig -p 2>/dev/null | grep -q 'libasound\.so\.2'; then
    exit 0
fi

if ! command -v apt-get >/dev/null 2>&1; then
    echo "Audio library libasound.so.2 is missing." >&2
    echo "Install your distribution's ALSA and PulseAudio packages, then try again." >&2
    exit 1
fi

SUDO=""
if [ "$(id -u)" -ne 0 ]; then
    SUDO="sudo"
fi

echo "NovaStrike: installing Linux audio packages..."
$SUDO apt-get update
if ! $SUDO apt-get install -y libasound2-plugins libpulse0; then
    # Older releases expose the ALSA library as libasound2.
    $SUDO apt-get install -y libasound2 libpulse0
fi
