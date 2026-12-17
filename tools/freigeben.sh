#!/bin/sh
# Freigabe: getestete Version (beta/) wird zur Live-Version für alle Kunden.
cd "$(dirname "$0")/.." || exit 1
grep -q 'BETA-ONLY' beta/index.html || { echo "beta/index.html sieht falsch aus"; exit 1; }
cp index.html tools/letzte-live.html.bak   # für Rückgängig
cp demos.js tools/letzte-live-demos.js.bak
grep -v 'BETA-ONLY' beta/index.html | sed 's#<script src="beta/demos.js"></script>#<script src="demos.js"></script>#' > index.html
cp beta/demos.js demos.js
echo "Live aktualisiert. Rückgängig: tools/zurueck.sh"
