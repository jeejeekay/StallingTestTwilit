#!/usr/bin/env bash
# What the client needs to draw without a screen, fetched while the build runs.
sudo apt-get update -qq
sudo apt-get install -y -qq xvfb imagemagick libgl1-mesa-dri libglx-mesa0 libopenal1 ffmpeg
pip install -q "portablemc[certifi]==4.4.1"
touch "$RUNNER_TEMP/tools-done"
