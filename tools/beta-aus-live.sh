#!/bin/sh
# Einmalig/Notfall: Testversion aus der Live-Version neu erstellen.
cd "$(dirname "$0")/.." || exit 1
cp demos.js beta/demos.js
sed -e 's#<head>#<head>\n<base href="../"><!--BETA-ONLY-->#' \
    -e 's#<script src="demos.js"></script>#<script src="beta/demos.js"></script>#' \
    -e 's#</body>#<div id="betatag" style="position:fixed;left:12px;top:12px;z-index:99;background:\#e5484d;color:\#fff;font:800 14px/1 sans-serif;letter-spacing:2px;padding:6px 10px;border-radius:6px;pointer-events:none">TEST</div><!--BETA-ONLY-->\n</body>#' \
    index.html > beta/index.html
echo "beta/ neu erstellt"
