# go.sh <version dir> <rec.json>
S=/home/claude/quicreate/src/main/java/IGoByJake/quicreate/boss; cd /home/claude/work/rat; rm -rf out_$1; mkdir out_$1
pick(){ [ -f $1/$2.java ] && echo $1/$2.java || echo $3/$2.java; }
sed 's/RatPoses.RAKE/24/g' Rec.java > /tmp/Rec0.java; mkdir -p /tmp/rec_$1; if grep -q "int RAKE\|RAKE =" $(pick $1 RatPoses $S/rat); then cp Rec.java /tmp/rec_$1/Rec.java; else cp /tmp/Rec0.java /tmp/rec_$1/Rec.java; fi
javac -nowarn -d out_$1 stub/net/minecraft/util/Mth.java stub/net/minecraft/world/phys/Vec3.java $(pick $1 Pieces $S/body) $(pick $1 Turning $S/body) $(pick $1 Gait $S/body) $(pick $1 RatPoses $S/rat) $(pick $1 RatBones $S/rat) /tmp/rec_$1/Rec.java 2>&1 | grep -v "^Note\|^Picked" | head -30
java -Dv=${V:-0} -cp out_$1 IGoByJake.quicreate.boss.rat.Rec $2 2>&1 | grep -v "^Picked"
