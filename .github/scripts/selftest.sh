#!/usr/bin/env bash
# Starts a real Forge server with the real mods and Quicreate (with the tests inside). The tests run once the server is
# up, write selftest.txt and stop it. Twice: the fights on flat ground ("demo"), and the homes in a world as the pack makes it,
# a skyblock's sea and the planets ("homes"). [only ...] with names of the one kind leaves the other world out.
S=server; mkdir -p $S/mods
HOMES=" isles counts canyons spin arrive moon mars venus mercury sinkholes throws vision wave speed roots water sand often volcano lava spires shore crater holes veins under mouths land calm chasm audit features scenery quick perf living film entries batch retake dive fanfare strangers "
if [ ! -f $S/run.sh ]; then
  curl -fsSL --retry 4 -o /tmp/forge.jar https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.0/forge-1.20.1-47.4.0-installer.jar
  (cd $S && java -jar /tmp/forge.jar --installServer > /tmp/forge.log 2>&1) || { tail -40 /tmp/forge.log; exit 1; }
fi
rm -f $S/mods/*; cp mods/*.jar $S/mods/; cp quicreate/build/libs/*-withtests.jar $S/mods/
[ -d pack-both ] && cp pack-both/*.jar $S/mods/
ls mods > "$OUT/mods.txt"
echo "eula=true" > $S/eula.txt
want() { # does the list ask for anything of this world?
  [ -z "$ONLY" ] && return 0
  for one in ${ONLY//_/ }; do
    if [[ "$HOMES" == *" $one "* ]]; then [ "$1" = homes ] && return 0; else [ "$1" = demo ] && return 0; fi
  done
  return 1
}
bad=0; : > "$OUT/selftest.txt"; lscpu | grep "Model name" > "$OUT/cpu.txt"
for W in demo homes; do
  want $W || continue
  echo "$W" >> "$RUNNER_TEMP/worlds"
  if [ $W = demo ]; then
    printf 'level-type=minecraft\\:flat\ngenerate-structures=false\n' > $S/server.properties
  else
    printf 'level-type=easy_skyblock_island\\:islands\ngenerate-structures=true\nlevel-seed=20261225\n' > $S/server.properties
    mkdir -p $S/config/easy_skyblock_island; cp .github/scripts/skyblock.json $S/config/easy_skyblock_island/config.json
  fi
  printf "level-name=$W\nonline-mode=false\nmax-tick-time=-1\nspawn-protection=0\n" >> $S/server.properties
  echo "-Xmx6G -Dquicreate.selftest=${ONLY:-all}" > $S/user_jvm_args.txt
  rm -f $S/selftest.txt
  L="$RUNNER_TEMP/selftest-$W.log"
  (cd $S && exec timeout ${LIMIT:-1500} bash run.sh nogui) > "$L" 2>&1 &
  pid=$!; over=0; long=0
  while kill -0 $pid 2>/dev/null; do                       # nothing more comes out of it, but it does not come to an end either: say where it hangs
    sleep 5; now=$(stat -c %s "$L"); if [ "$now" = "$long" ]; then over=$((over + 5)); else over=0; long=$now; fi
    if [ $over -ge 180 ]; then
      echo "::warning title=self-test::the server ($W) hangs"
      for j in $(pgrep -f 'java.*quicreate.selftest'); do jstack "$j" 2>/dev/null; done > "$OUT/hang-$W.txt"
      echo "FAIL $W: the server hangs" >> $S/selftest.txt; bad=1
      pkill -9 -f 'java.*quicreate.selftest'; break
    fi
  done
  wait $pid; echo "$W: server exit code $?"
  grep -m2 -A70 "Preparing crash report\|ReportedException: Feature placement" "$L" | cut -c1-240 > "$OUT/worldgen-$W.txt"
  tail -150 "$L" > "$OUT/selftest-$W.log"
  grep -nE "quicreate|Exception|ERROR|FATAL|Caused by|\[selftest\]" "$L" | head -400 > "$OUT/selftest-$W-notable.log"
  cp $S/crash-reports/*.txt "$OUT/" 2>/dev/null
  if [ ! -f $S/selftest.txt ]; then
    echo "::error title=self-test::the server ($W) never got as far as the checks (see ci-out: selftest-$W.log)"; echo "FAIL $W: never got as far as the checks" >> "$OUT/selftest.txt"; bad=1
  else
    cat $S/selftest.txt >> "$OUT/selftest.txt"; cp $S/mercury_land.png "$OUT/" 2>/dev/null || true
    grep -q "^RESULT PASS" $S/selftest.txt || { echo "::error title=self-test::$(grep '^FAIL' $S/selftest.txt | head -20 | sed 's/%/%25/g' | awk '{printf "%s%%0A", $0}')"; bad=1; }
  fi
done
exit $bad
