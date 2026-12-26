#!/usr/bin/env bash
# Starts a real client with the same mods on a virtual screen, in the world the self-test made; the Demo classes take the pictures.
sudo apt-get update -qq > /dev/null 2>&1
sudo apt-get install -y -qq xvfb imagemagick libgl1-mesa-dri libglx-mesa0 libopenal1 > /dev/null 2>&1
pip install -q "portablemc[certifi]==4.4.1"
C=$PWD/client; mkdir -p "$OUT/shots"
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe MESA_GL_VERSION_OVERRIDE=4.5 MESA_GLSL_VERSION_OVERRIDE=450
Xvfb :99 -screen 0 1280x720x24 +extension GLX +render -nolisten tcp > /dev/null 2>&1 &
export DISPLAY=:99; sleep 2; bad=0
for W in $(cat "$RUNNER_TEMP/worlds"); do
rm -rf $C; mkdir -p $C/saves $C/mods $C/config
cp server/mods/*.jar $C/mods/; cp -r server/$W $C/saves/$W; rm -f $C/saves/$W/session.lock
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
maxFps:30
P
echo 'earlyWindowControl = false' > $C/config/fml.toml
timeout ${LIMIT:-1700} portablemc --main-dir $PWD/mc --work-dir $C start forge:1.20.1-47.4.0 --jvm "$(which java)" --jvm-args "-Xmx5G -Dquicreate.demo=${ONLY:-all} -Dquicreate.world=$W" --resolution 1280x720 -u Tester > "$RUNNER_TEMP/demo-$W.log" 2>&1 &
pid=$!
last=0; still=0
for i in $(seq 1 175); do
  sleep 10; kill -0 $pid 2>/dev/null || break
  now=$(ls $C/screenshots 2>/dev/null | wc -l); if [ "$now" = "$last" ]; then still=$((still + 1)); else still=0; last=$now; fi
  { [ "$i" = 18 ] || [ "$i" = 36 ]; } && import -window root "$OUT/at-$W-$i.png" 2>/dev/null
  if { [ "$still" -ge 12 ] && [ "$now" -gt 0 ]; } || [ "$still" -ge 60 ]; then
    import -window root "$OUT/stuck-$W.png" 2>/dev/null
    for j in $(pgrep -f 'java.*quicreate.demo'); do jstack "$j" 2>/dev/null | grep -A28 -E '"(Render|Server) thread'; done > "$OUT/stuck-$W.txt"
    pkill -9 -f 'java.*quicreate.demo'; break
  fi
done
tail -150 "$RUNNER_TEMP/demo-$W.log" > "$OUT/demo-$W.log"
grep -nE "quicreate|Exception|ERROR|FATAL|Caused by|\[demo\]" "$RUNNER_TEMP/demo-$W.log" $C/logs/latest.log | head -200 > "$OUT/demo-$W-notable.log"
grep -hE -A12 "Star Nose|\[demo\]" "$RUNNER_TEMP/demo-$W.log" | cut -c1-300 | tail -400 > "$OUT/demo-$W-said.log"
for f in $C/screenshots/*.png; do [ -f "$f" ] && convert "$f" -quality 88 "$OUT/shots/$(basename "${f%.png}").jpg"; done
cp $C/demo-*.txt "$OUT/" 2>/dev/null; cp $C/crash-reports/*.txt "$OUT/" 2>/dev/null
[ -f $C/demo-done.txt ] || { echo "::warning title=screenshots::the demo ($W) did not finish (see ci-out: demo-$W.log)"; bad=1; }
done
exit $bad
