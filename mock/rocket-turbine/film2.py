from turbo import *
from multiprocessing import Pool
import os,random
N=225
def one(n):
    t=n/60;im=Image.new('RGB',(1280,800),(47,50,58));d=ImageDraw.Draw(im)
    for i,(k,v) in enumerate(VS.items()):
        random.seed(n//4*10+i);m=v();s=1+.12*random.random()
        for q in m.q:
            if q[3]=='f': b=q[0][:,2].min();q[0][:,2]=b+(q[0][:,2]-b)*s
        im.paste(render(m,t,SP,-90-42*math.cos(2*math.pi*n/N),24,(636,396),k=10.8,mid=(0,0,24)),(2+i%2*640,2+i//2*400));d.text((16+i%2*640,10+i//2*400),k,font=f(26),fill='white')
    im.save(f'/tmp/rt/f2/{n:04d}.png')
if __name__=='__main__':
    os.makedirs('/tmp/rt/f2',exist_ok=True)
    with Pool() as p: p.map(one,range(N))
