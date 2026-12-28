import sys
from pics import *
# strip.py out k clip a z n yaw pit dist [cy] [fix x z]
def strip(out,ks,rows,n,W=300,prey=None):
    P=Page({k:VS[k] for k in ks}); o=Image.new('RGB',(n*W,len(rows)*len(ks)*W)); y=0
    for c,a,z,yaw,pit,dist,cy,t0,pr in rows:
        for k in ks:
            P.g.evaluate('a=>__prey(...a)',[k,pr,3.14])
            for i in range(n):
                t=a+(z-a)*i/(n-1); m=P.shot(k,c,t,yaw,pit,dist,cy,[],t0).resize((W,W)); ImageDraw.Draw(m).text((4,3),f'{k} {c} {t:.1f}',font=f(14),fill='white'); o.paste(m,(i*W,y))
            y+=W
    o.save(out,quality=86); P.close()
