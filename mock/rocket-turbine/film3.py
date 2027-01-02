from fins import *
from multiprocessing import Pool
import os
N=450
def one(n):
    c=n>=N//2;rpm=128 if c else 64;t=(n%(N//2))/60;sp={'r':(2*math.pi*rpm/60,0,(0,0))}
    im=Image.new('RGB',(1280,800),(47,50,58));d=ImageDraw.Draw(im)
    for i,(k,v) in enumerate(FS.items()):
        m=v();m=cold(m) if c else m
        im.paste(render(m,t,sp,-90-42*math.cos(2*math.pi*n/N),22,(636,396),k=10.8),(2+i%2*640,2+i//2*400));d.text((16+i%2*640,10+i//2*400),k,font=f(26),fill='white')
    s='Cryo fuel, 128 rpm' if c else 'Fuel, 64 rpm';w=d.textlength(s,font=f(24));d.text((640-w/2,386),s,font=f(24),fill=(140,205,255) if c else (255,185,90));im.save(f'/tmp/rt/f3/{n:04d}.png')
if __name__=='__main__':
    os.makedirs('/tmp/rt/f3',exist_ok=True)
    with Pool() as p: p.map(one,range(N))
