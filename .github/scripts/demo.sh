#!/usr/bin/env bash
# Starts a real client with the same mods on a virtual screen, in the world the self-test made; the Demo classes take the pictures.
sudo apt-get update -qq > /dev/null 2>&1
sudo apt-get install -y -qq xvfb imagemagick libgl1-mesa-dri libglx-mesa0 libopenal1 > /dev/null 2>&1
pip install -q "portablemc[certifi]==4.4.1"
C=$PWD/client; mkdir -p "$OUT/shots"
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe MESA_GL_VERSION_OVERRIDE=4.5 MESA_GLSL_VERSION_OVERRIDE=450
RES=1280x720; case "_${ONLY}_" in *_film_*|*_batch_*|*_retake_*|*_dive_*) RES=1920x1080;; esac
Xvfb :99 -screen 0 ${RES}x24 +extension GLX +render -nolisten tcp > /dev/null 2>&1 &
export DISPLAY=:99; sleep 2; bad=0
for W in $(cat "$RUNNER_TEMP/worlds"); do
rm -rf $C; mkdir -p $C/saves $C/mods $C/config
cp server/mods/*.jar $C/mods/; cp -r server/$W $C/saves/$W; rm -f $C/saves/$W/session.lock
[ -d pack-client ] && cp pack-client/*.jar $C/mods/
case "$MESSAGE" in *"[embeddium]"*)                      # the way the pack draws: with its three mods for speed
  for want in "embeddium embeddium-0.3.31+mc1.20.1.jar" "immediatelyfast ImmediatelyFast-Forge-1.5.6+1.20.4.jar" "entityculling entityculling-forge-1.12.3-mc1.20.1.jar"; do
    set -- $want; url=$(curl -fsSL -G "https://api.modrinth.com/v2/project/$1/version" --data-urlencode 'loaders=["forge"]' | python3 -c 'import json,sys
print(next((f["url"] for v in json.load(sys.stdin) for f in v["files"] if f["filename"] == sys.argv[1]), ""))' "$2")
    [ -n "$url" ] && curl -fsSL -o "$C/mods/$2" "$url"; ls -la "$C/mods/$2" >> "$OUT/mods-client.txt" 2>&1
  done;; esac
case "_${ONLY}_" in *_film_*|*_chakram_*|*_entries_*|*_fanfare_*|*_strangers_*|*_batch_*|*_retake_*|*_dive_*)                               # with the shader, as in his game
  sudo apt-get install -y -qq ffmpeg > /dev/null 2>&1; LIMIT=3000; TURNS=310; FILM=1
  for want in "oculus oculus-mc1.20.1-1.8.0.jar" "colorwheel colorwheel-forge-1.3.3+mc1.20.1.jar" "iris-caves iriscaves-1.0.0.jar"; do
    set -- $want; url=$(curl -fsSL -G "https://api.modrinth.com/v2/project/$1/version" --data-urlencode 'loaders=["forge"]' | python3 -c 'import json,sys
print(next((f["url"] for v in json.load(sys.stdin) for f in v["files"] if f["filename"] == sys.argv[1]), ""))' "$2")
    [ -n "$url" ] && curl -fsSL -o "$C/mods/$2" "$url"; ls -la "$C/mods/$2" >> "$OUT/mods-client.txt" 2>&1
  done
  rm -rf ink; git clone -q --depth 1 https://github.com/jeejeekay/Quic-Ink-Shader ink
  mkdir -p $C/shaderpacks/Ink; cp -r ink/shaders $C/shaderpacks/Ink/; git -C ink rev-parse HEAD >> "$OUT/mods-client.txt"
  printf 'shaderPack=Ink\nenableShaders=true\ndisableUpdateMessage=true\n' > $C/config/oculus.properties;;
esac
cat > $C/options.txt <<P
onboardAccessibility:false
skipMultiplayerWarning:true
tutorialStep:none
narrator:0
soundCategory_master:0.0
guiScale:2
fullscreen:false
pauseOnLostFocus:false
renderDistance:$([ $W = homes ] && echo 10 || echo 6)
simulationDistance:6
screenEffectScale:0.0
damageTiltStrength:0.0
maxFps:30
P
echo 'earlyWindowControl = false' > $C/config/fml.toml
timeout ${LIMIT:-1700} portablemc --main-dir $PWD/mc --work-dir $C start forge:1.20.1-47.4.0 --jvm "$(which java)" --jvm-args "-Xmx6G -Dquicreate.demo=${ONLY:-all} -Dquicreate.world=$W" --resolution $RES -u Tester > "$RUNNER_TEMP/demo-$W.log" 2>&1 &
pid=$!
last=0; still=0
for i in $(seq 1 ${TURNS:-175}); do
  sleep 10; kill -0 $pid 2>/dev/null || break
  now=$(ls $C/screenshots 2>/dev/null | wc -l); [ -n "$FILM" ] && now=$now$(stat -c %s $C/film/*.mp4 2>/dev/null | tr -d '\n')$(grep -c "DEMO film" "$RUNNER_TEMP/demo-$W.log"); if [ "$now" = "$last" ]; then still=$((still + 1)); else still=0; last=$now; fi
  { [ "$i" = 18 ] || [ "$i" = 36 ]; } && import -window root "$OUT/at-$W-$i.png" 2>/dev/null
  if { [ "$still" -ge 12 ] && [ "$now" -gt 0 ]; } || [ "$still" -ge 60 ]; then
    import -window root "$OUT/stuck-$W.png" 2>/dev/null
    for j in $(pgrep -f 'java.*quicreate.demo'); do jstack "$j" 2>/dev/null | grep -A28 -E '"(Render|Server) thread'; done > "$OUT/stuck-$W.txt"
    pkill -9 -f 'java.*quicreate.demo'; break
  fi
done
tail -150 "$RUNNER_TEMP/demo-$W.log" > "$OUT/demo-$W.log"
grep -nE "quicreate|Exception|ERROR|FATAL|Caused by|\[demo\]" "$RUNNER_TEMP/demo-$W.log" $C/logs/latest.log | head -200 > "$OUT/demo-$W-notable.log"
grep -hE -A12 "Star Nose|DEMO " "$RUNNER_TEMP/demo-$W.log" | cut -c1-300 | tail -400 > "$OUT/demo-$W-said.log"
for f in $C/screenshots/*.png; do [ -f "$f" ] && convert "$f" -quality 88 "$OUT/shots/$(basename "${f%.png}").jpg"; done
[ -d $C/moves ] && { pip install -q numpy; python3 .github/scripts/pack_moves.py $C/moves "$OUT/moves"; }   # recordings for the mod manager
[ -d $C/film ] && { mkdir -p "$OUT/film"; cp $C/film/* "$OUT/film/"; grep -hiE "oculus|iris|shader|film|colorwheel" "$RUNNER_TEMP/demo-$W.log" | cut -c1-300 | head -300 > "$OUT/film/log.txt"; }
for f in $C/demo-*.txt; do cp "$f" "$OUT/$(basename "${f%.txt}")-$W.txt" 2>/dev/null; done; cp $C/demo-done.txt "$OUT/" 2>/dev/null; cp $C/crash-reports/*.txt "$OUT/" 2>/dev/null
[ -f $C/demo-done.txt ] || { echo "::warning title=screenshots::the demo ($W) did not finish (see ci-out: demo-$W.log)"; bad=1; }
done
exit $bad
