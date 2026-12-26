#!/usr/bin/env bash
# The rest of the pack, from where its authors publish it (pack.txt), when a commit asks for it with [pack]. Left out: what only draws menus.
# Nothing of it is kept anywhere.
mkdir -p pack-both pack-client
while read -r side url; do
  [ -n "$url" ] || continue
  f=$(basename "$url"); f=${f//%2B/+}
  curl -fsSL --retry 4 -o "pack-$side/$f" "$url" || echo "::warning title=pack::$f could not be fetched"
done < .github/scripts/pack.txt
ls pack-both pack-client > "$OUT/pack.txt"
