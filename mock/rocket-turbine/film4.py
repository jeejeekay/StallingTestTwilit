from splash import *
from multiprocessing import Pool
import os
N=450
def one(n):
    c=n>=N//2;t=(n%(N//2))/60;sp={'r':(2*math.pi*(128 if c else 64)/60,0,(0,0))}
    im=Image.new('RGB',(1280,1000),(47,50,58));d=ImageDraw.Draw(im);yaw=-90-36*math.cos(2*math.pi*n/N)
    pos={'5A':(0,0,1280,560,19),'5B':(0,560,640,440,10.6),'5C':(640,560,640,440,10.6)}
    for k,v in SS.items():
        x,y,w,h,s=pos[k];m=v(t,c);m=cold(m) if c else m
        im.paste(render(m,t,sp,yaw,20,(w,h),k=s),(x,y));d.text((x+16,y+10),k,font=f(28),fill='white')
    d.text((900,14),'Cryo fuel, 128 rpm' if c else 'Fuel, 64 rpm',font=f(28),fill=(140,205,255) if c else (255,185,90));im.save(f'/tmp/rt/f4/{n:04d}.png')
if __name__=='__main__':
    os.makedirs('/tmp/rt/f4',exist_ok=True)
    with Pool() as p: p.map(one,range(N))
