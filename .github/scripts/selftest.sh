#!/usr/bin/env bash
# Starts a real Forge server with the real mods and Quicreate (with the tests inside). The tests run once the server is
# up, write server/selftest.txt and stop it.   usage: selftest.sh <folder> <level settings...>
S=server; mkdir -p $S/mods
if [ ! -f $S/run.sh ]; then
  curl -fsSL --retry 4 -o /tmp/forge.jar https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.0/forge-1.20.1-47.4.0-installer.jar
  (cd $S && java -jar /tmp/forge.jar --installServer > /tmp/forge.log 2>&1) || { tail -40 /tmp/forge.log; exit 1; }
fi
rm -f $S/mods/*; cp mods/*.jar $S/mods/; cp quicreate/build/libs/*-withtests.jar $S/mods/
echo "eula=true" > $S/eula.txt
cat > $S/server.properties <<'P'
level-type=minecraft\:flat
generate-structures=false
online-mode=false
max-tick-time=-1
spawn-protection=0
P
echo "-Xmx6G -Dquicreate.selftest=${ONLY:-all}" > $S/user_jvm_args.txt
(cd $S && timeout ${LIMIT:-1500} bash run.sh nogui) > "$RUNNER_TEMP/selftest-run.log" 2>&1
echo "server exit code $?"
tail -150 "$RUNNER_TEMP/selftest-run.log" > "$OUT/selftest-run.log"
grep -nE "quicreate|Exception|ERROR|FATAL|Caused by|\[selftest\]" "$RUNNER_TEMP/selftest-run.log" | head -300 > "$OUT/selftest-notable.log"
cp $S/crash-reports/*.txt "$OUT/" 2>/dev/null
if [ ! -f $S/selftest.txt ]; then
  echo "::error title=self-test::the server never got as far as the checks (see ci-out: selftest-run.log)"
  exit 1
fi
cp $S/selftest.txt "$OUT/selftest.txt"
grep -q "^RESULT PASS" $S/selftest.txt || { echo "::error title=self-test::$(grep '^FAIL' $S/selftest.txt | head -20 | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}')"; exit 1; }
