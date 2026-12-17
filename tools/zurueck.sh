#!/bin/sh
# Notfall: vorherige Live-Version wiederherstellen.
cd "$(dirname "$0")/.." || exit 1
cp tools/letzte-live.html.bak index.html && cp tools/letzte-live-demos.js.bak demos.js && echo "Vorherige Live-Version wiederhergestellt"
