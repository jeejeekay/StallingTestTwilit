cd /home/claude/work/rat; python3 - <<'P'
s=open('v/RatPoses.tpl').read().replace('@@NEW@@\n',open('v/new.txt').read()); open('v/RatPoses.java','w').write(s)
P
sed -i 's/^java -cp/java -Dv=${V:-0} -cp/' go.sh; V=1 bash go.sh v r1.json; for i in 2 3; do java -Dv=$i -cp out_v IGoByJake.quicreate.boss.rat.Rec r$i.json 2>&1 | grep -v ^Picked; done
