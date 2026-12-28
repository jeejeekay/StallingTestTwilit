# go.sh <version> <recording> [clips]: compiles this folder's body and records it
S=/home/claude/quicreate/src/main/java/IGoByJake/quicreate/boss; v=$1; o=$2; shift 2
if [ ! -d out ] || [ -n "$(find *.java -newer out/.ok 2>/dev/null)" ]; then rm -rf out; mkdir out; javac -nowarn -d out stub/net/minecraft/util/Mth.java stub/net/minecraft/world/phys/Vec3.java $S/body/{Pieces,Turning,Gait}.java MoleBody.java Rec.java 2>&1 | grep -v "^Note\|^Picked" | head -30; touch out/.ok; fi
java -Dv=$v -cp out IGoByJake.quicreate.boss.mars.Rec $o "$@" 2>&1 | grep -v "^Picked"
