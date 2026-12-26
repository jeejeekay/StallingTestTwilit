#!/usr/bin/env bash
# Fetches the mods Quicreate is built against and played with, from where their authors publish them. Nothing is kept in a repository.
set -e
mkdir -p mods quicreate/libs; cd mods
get() { [ -s "$1" ] || curl -fsSL --retry 4 -o "$1" "$2"; }
M=https://cdn.modrinth.com/data
get ad_astra-forge-1.20.1-1.15.21.jar $M/3ufwT9JF/versions/8EwzHQkx/ad_astra-forge-1.20.1-1.15.21.jar
get botarium-forge-1.20.1-2.3.4.jar $M/2u6LRnMa/versions/O7D6FTfW/botarium-forge-1.20.1-2.3.4.jar
get resourcefullib-forge-1.20.1-2.1.29.jar $M/G1hIVOrD/versions/OhsHaCcW/resourcefullib-forge-1.20.1-2.1.29.jar
get resourcefulconfig-forge-1.20.1-2.1.3.jar $M/M1953qlQ/versions/DERs8u7v/resourcefulconfig-forge-1.20.1-2.1.3.jar
get alexscaves-2.0.2.jar $M/U6GY0xp0/versions/lC8HHXOF/alexscaves-2.0.2.jar
get citadel-2.6.3-1.20.1.jar $M/jJfV67b1/versions/lTAAe4sZ/citadel-2.6.3-1.20.1.jar
get L_Enders_Cataclysm-3.31.jar $M/46KJle7n/versions/C3H0azzB/L_Enders_Cataclysm-3.31.jar
get lionfishapi-3.0.jar https://edge.forgecdn.net/files/8095/554/lionfishapi-3.0.jar
get curios-forge-5.14.1+1.20.1.jar "$M/vvuO3ImH/versions/IPQlZkz1/curios-forge-5.14.1%2B1.20.1.jar"
get geckolib-forge-1.20.1-4.8.4.jar $M/8BmcQJ2H/versions/aC5KMoNg/geckolib-forge-1.20.1-4.8.4.jar
get create-1.20.1-6.0.8.jar $M/LNytGWDc/versions/8amzvn9x/create-1.20.1-6.0.8.jar
get create_mecanical_extruder-1.20.1-1.6.11-6.0.6.jar $M/hGAlcCDJ/versions/hXjb2B03/create_mecanical_extruder-1.20.1-1.6.11-6.0.6.jar
get create-new-age-1.2.0+forge-mc1.20.1.jar "$M/FTeXqI9v/versions/7vnwbouk/create-new-age-1.2.0%2Bforge-mc1.20.1.jar"
get createutilities-0.3.2+1.20.1.jar "$M/PRHeWeBs/versions/XZ9y3OVL/createutilities-0.3.2%2B1.20.1.jar"
get createsifter-1.20.1-1.8.6-6.0.6.jar $M/r018adCw/versions/GlQRvUIe/createsifter-1.20.1-1.8.6-6.0.6.jar
get mowziesmobs-1.8.2.jar $M/BFbX9xcm/versions/acYEfsJa/mowziesmobs-1.8.2.jar
get Patchouli-1.20.1-85-FORGE.jar $M/nU0bVIaL/versions/94dtOLgZ/Patchouli-1.20.1-85-FORGE.jar
get jei-1.20.1-forge-15.20.0.130.jar $M/u6dRKJwZ/versions/RTFeXsvE/jei-1.20.1-forge-15.20.0.130.jar
get wab-1.20.1-1.4.2.jar $M/nWC3kyL3/versions/7z1wxoRF/wab-1.20.1-1.4.2.jar
get create_connected-1.2.3-mc1.20.1-all.jar $M/Vg5TIO6d/versions/6gnvaVkN/create_connected-1.2.3-mc1.20.1-all.jar
get easy_skyblock_island-forge-1.20.1-1.0.1.jar https://edge.forgecdn.net/files/10296/351/easy_skyblock_island-forge-1.20.1-1.0.1.jar || echo "no skyblock mod"
L=../quicreate/libs
for f in ad_astra-forge botarium-forge resourcefullib-forge create-1.20.1 create_mecanical create-new-age createutilities; do cp -n $f* $L/; done
for f in flywheel-forge-1.20.1-1.0.5 Ponder-Forge-1.20.1-1.0.91 Registrate-MC1.20-1.3.3; do [ -s "$L/$f.jar" ] || unzip -jo create-1.20.1-6.0.8.jar "META-INF/jarjar/$f.jar" -d $L > /dev/null; done
ls -la $L
