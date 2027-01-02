from machines import *
from multiprocessing import Pool
from PIL import ImageDraw,ImageFont
import os,random
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
N=240
def one(n):
    t=n/30;im=Image.new('RGB',(1280,800),(47,50,58));d=ImageDraw.Draw(im);blue=n>=N//2
    for i,(k,f) in enumerate(ALL.items()):
        random.seed(n//2*10+i);m,s=f(blue);tilt=1+.12*random.random()
        for q in m.q:                                  # the flames flicker
            if q[3]=='f': q[0][:,2]=(q[0][:,2].min() if k!='B' else q[0][:,2].max())+(q[0][:,2]-(q[0][:,2].min() if k!='B' else q[0][:,2].max()))*tilt
        sp={'r':(s['r'][0]*(1.1 if k!='D' else .45)*(1.6 if blue else 1),0,(0,0))}
        kw=dict(mid=(0,0,24),k=11.3) if k!='D' else dict(mid=(0,0,8),k=7.4)
        tt=t if not blue else t
        im.paste(render(m,tt,sp,-50-18*math.sin(t*.78),20,(636,396),**kw),(2+i%2*640,2+i//2*400));d.text((16+i%2*640,10+i//2*400),k,font=F,fill='white')
    d.text((560,385),'Cryo Fuel' if blue else 'Fuel',font=F,fill=(140,205,255) if blue else (255,185,90));im.save(f'/tmp/rt/f/{n:04d}.png')
if __name__=='__main__':
    os.makedirs('/tmp/rt/f',exist_ok=True)
    with Pool() as p: p.map(one,range(N))
