#!/usr/bin/env bash
# Starts a real client on a virtual screen (software rendering) in the world the self-test made. src/selftest's Demo
# plays through the fight's views and takes the pictures itself.
sudo apt-get update -qq > /dev/null 2>&1
sudo apt-get install -y -qq xvfb imagemagick libgl1-mesa-dri libglx-mesa0 libopenal1 > /dev/null 2>&1
mkdir -p run/demo/saves "$OUT/shots"
cat > run/demo/options.txt <<'P'
onboardAccessibility:false
skipMultiplayerWarning:true
tutorialStep:none
narrator:0
soundCategory_master:0.0
guiScale:2
fullscreen:false
pauseOnLostFocus:false
renderDistance:6
simulationDistance:6
maxFps:30
P
# Forge's own loading window sometimes falls over on the virtual screen
mkdir -p run/demo/config; echo 'earlyWindowControl = false' > run/demo/config/fml.toml
rm -rf run/demo/saves/demo
cp -r run/selftest/world run/demo/saves/demo
rm -f run/demo/saves/demo/session.lock
export LIBGL_ALWAYS_SOFTWARE=1 GALLIUM_DRIVER=llvmpipe MESA_GL_VERSION_OVERRIDE=4.5 MESA_GLSL_VERSION_OVERRIDE=450
Xvfb :99 -screen 0 1280x720x24 +extension GLX +render -nolisten tcp > /dev/null 2>&1 &
export DISPLAY=:99
sleep 2
timeout 1700 ./gradlew runDemoClient --console=plain > "$RUNNER_TEMP/demo-run.log" 2>&1 &
pid=$!
# no new picture for two minutes means it is stuck: say where, and go on
last=0; still=0
for i in $(seq 1 175); do
  sleep 10; kill -0 $pid 2>/dev/null || break
  now=$(ls run/demo/screenshots 2>/dev/null | wc -l); if [ "$now" = "$last" ]; then still=$((still + 1)); else still=0; last=$now; fi
  [ "$i" = 30 ] && import -window root "$OUT/at-5-minutes.png" 2>/dev/null
  if [ "$still" -ge 12 ] && [ "$now" -gt 0 ] || [ "$still" -ge 30 ]; then
    import -window root "$OUT/stuck.png" 2>/dev/null
    for j in $(pgrep -f 'java.*(demo|Demo)'); do jstack "$j" 2>/dev/null | grep -A28 -E '"(Render|Server) thread' ; done > "$OUT/stuck.txt"
    pkill -f runDemoClient; pkill -9 -f 'java.*demo'; break
  fi
done
tail -120 "$RUNNER_TEMP/demo-run.log" > "$OUT/demo-run.log"
grep -nE "forlornfossil|Exception|ERROR|FATAL|Caused by|WARN" "$RUNNER_TEMP/demo-run.log" | head -150 > "$OUT/demo-notable.log"
for f in run/demo/screenshots/*.png; do [ -f "$f" ] && convert "$f" -quality 88 "$OUT/shots/$(basename "${f%.png}").jpg"; done
cp run/demo/demo-*.txt "$OUT/" 2>/dev/null
[ -f run/demo/demo-done.txt ] || { echo "::warning title=screenshots::the demo did not finish (see ci-out: demo-run.log)"; exit 1; }
