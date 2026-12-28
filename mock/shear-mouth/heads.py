from pics import *
import json
P=Page(VS); W=400; o=Image.new('RGB',(W*6,W*4)); R={k:json.load(open(f'r{k}.json')) for k in '0123'}
sh=[('cycle',0,25,8,7),('cycle',10,25,8,7),('cycle',22,25,8,7),('cycle',22,0,-12,7),('daze',40,None,20,7),('snip',18,30,10,7)]
for y,k in enumerate('0123'):
    for x,(c,t,yaw,pit,d) in enumerate(sh):
        i=R[k]['names'].index('head'); a=[p for p in R[k]['clips'][c][t] if p[0]==i][0]; import math
        base=math.degrees(math.atan2(a[4],a[6])); m=P.shot(k,c,t,base+(yaw if yaw is not None else 25),pit,d,a[2]+a[5]*1.2,[],[a[1]+a[4]*1.2,a[3]+a[6]*1.2]).resize((W,W)); ImageDraw.Draw(m).text((6,4),f'{k} {c} {t}',font=f(16),fill='white'); o.paste(m,(x*W,y*W))
o.save('h.jpg',quality=88); P.close()
