from pics import *
import math
VS={k:('r1.json',f'modelT{k}.js') for k in '0123'}
P=Page(VS); W=400; o=Image.new('RGB',(W*4,W*4)); R=json.load(open('r1.json')); i=R['names'].index('head')
for y,k in enumerate('0123'):
    for x,(c,t,yaw,pit,d) in enumerate([('walk',10,35,6,6.5),('walk',10,85,4,6.5),('chomp',19,30,2,7.5),('chomp',28,60,8,7.5)]):
        a=[p for p in R['clips'][c][t] if p[0]==i][0]; base=math.degrees(math.atan2(a[4],a[6]))
        m=P.shot(k,c,t,base+yaw,pit,d,a[2]-.3,[],[a[1]+a[4]*.7,a[3]+a[6]*.7]).resize((W,W)); ImageDraw.Draw(m).text((6,4),('Now' if k=='0' else k),font=f(26),fill='white'); o.paste(m,(x*W,y*W))
o.save('/mnt/user-data/outputs/rat-king-curved-teeth.jpg',quality=88); P.close()
