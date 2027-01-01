import sys;sys.path.insert(0,'/tmp/coil')
import r, random, math, numpy as np
from PIL import Image,ImageDraw,ImageFont
OLD=Image.open('/home/claude/quicreate/src/main/resources/assets/quicreate/textures/block/neodymium_generator_coil.png').convert('RGBA')
h=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
R=[h(x) for x in('2b1314','451a1b','702021','bb1919','ff1a33')];B=[h(x) for x in('141a30','1b2550','203070','1937bb','1a6cf5')]
W=[h(x) for x in('0a8f96','12bcc4','35e2ea','7cf7ee','dcfff9')];S=[h(x) for x in('3c3c42','55565c','74767c','a3a6ad','dde0e6')]
T0,F0=r.T.copy(),list(r.F)
def strands(im,x,y,w,hh,core=None,seed=0):
    """wire running along y, one strand for each column; with core every third column shows what it is wound on"""
    for i in range(w):
        for j in range(hh):
            e=min(j,hh-1-j)
            if core and i%3==2: im.putpixel((x+i,y+j),core[1] if e<1 else core[2] if (j+i)%5 else core[3]);continue
            k=(2 if i%2==0 else 1) if not core else (2 if i%3==0 else 1)
            mid=abs(j-(hh-1)*.42)/hh
            k+= (2 if mid<.1 else 1 if mid<.24 else 0) if k==2 else (1 if mid<.16 else 0)
            if e==0:k-=1
            im.putpixel((x+i,y+j),W[max(0,min(4,k))])
def rings(im,x,y,w,hh,core,gap=False):
    for i in range(w):
        for j in range(hh):
            e=min(i,j,w-1-i,hh-1-j)
            if gap: c={0:W[2],1:W[1],2:core[2]}.get(e,core[3])
            else: c={0:W[3],1:W[1],2:W[2]}.get(e,core[3])
            if e==0 and (i<w*.4 and j<hh*.5) : c=W[4]
            im.putpixel((x+i,y+j),c)
def ore(im,x,y,w,hh,C,seed=1,edge=True,glow=1.0):
    """neodymium: dark, with bright seams running aslant"""
    rnd=random.Random(seed);off=rnd.randrange(9)
    for i in range(w):
        for j in range(hh):
            s=(i+j*1+off+ (1 if (i*3+j)%7==0 else 0))%8
            k=3 if s==0 else 2 if s in(1,7) else 1 if s in(2,6,3) else 0
            if k==3 and (i*5+j*3+off)%6==0 and glow: k=4
            if edge:
                if i==0 or j==0:k=max(k,3)
                elif i==w-1 or j==hh-1:k=0
            im.putpixel((x+i,y+j),C[k])
def mag(im,x,y,w,hh,C):
    """smooth magnet face: bevel, bright frame, dark middle with a bright heart"""
    for i in range(w):
        for j in range(hh):
            e=min(i,j,w-1-i,hh-1-j);m=(min(w,hh)-1)//2
            lit=(i<w-1-i or j<hh-1-j)
            k=3 if e==0 and lit else 1 if e==0 else 2 if e==1 else 1 if e<m-1 else 3
            if e==0 and i+j<5:k=4
            if e>=2 and (i+j)%7==0 and e<m-1:k=2
            im.putpixel((x+i,y+j),C[k])
def steel(im,x,y,w,hh):
    for i in range(w):
        for j in range(hh):
            e=min(i,j,w-1-i,hh-1-j);k=2 if e==0 and(i==0 or j==0) else 0 if e==0 else 1
            im.putpixel((x+i,y+j),S[k])
def base(P,gaps,tube,cap,hub,plate,tip):
    im=OLD.copy();px=im.putpixel;core=P if gaps else None
    rings(im,0,0,8,13,P,gaps);rings(im,9,0,8,13,P,gaps)
    for a in((18,0,6,13),(14,14,6,13),(21,14,6,8),(21,23,6,8)): strands(im,*a,core=core)
    # the small poles inside: wound sides, bare magnet at the tip
    for a in((25,0,4,11),(28,12,4,9)): tip(im,*a)
    for a in((28,22,3,11),(14,28,3,11),(30,0,4,3),(2,30,4,3)):
        x,y,w,hh=a
        for i in range(w):
            for j in range(hh): px((x+i,y+j),W[(2,3,1,2)[i]] if hh>3 else W[(2,3,1,2)[(i)]])
    for x,y in((8,30),(21,32)):   # clips: the strip on the wire
        for j in range(5): px((x,y+j),W[2])
    tube(im);cap(im);hub(im)
    if plate:
        for a in((0,14,6,15),(7,14,6,15)): plate(im,*a)
        for a in((32,22,1,6),(18,28,1,15),(0,30,1,15),(23,32,1,6)):
            x,y,w,hh=a
            for j in range(hh): px((x,y+j),P[3 if j%4 else 2])
    return im
def moved(u,v): return (u-19,v-14)   # the outer caps get a place of their own
def build(rule,left,right):
    """left/right: the two sets of pictures side by side; rule(object, centre) -> which one"""
    im=Image.new('RGBA',(128,64));im.paste(left,(0,0));im.paste(right,(64,0))
    T=[];F=[]
    oc={}
    for o,f in F0: oc.setdefault(o,[]).extend(r.V[v] for v,_ in f)
    oc={o:np.mean(p,0) for o,p in oc.items()}
    caps={o for o,f in F0 if any(True for _ in [0]) and o.startswith('cube') and min((1-T0[w][1])*64 for _,w in f)>43}
    for o,f in F0:
        c=np.mean([r.V[v] for v,_ in f],0) if o=='tube' else oc[o]
        s=rule(o,c);g=[]
        for v,w in f:
            u,t=T0[w][0]*64,(1-T0[w][1])*64
            if o in caps and t>43: u,t=moved(u,t)
            T.append(((u+64*s)/128,1-t/64));g.append((v,len(T)-1))
        F.append((o,g))
    return im,np.array(T),F
def ang(c): return (math.degrees(math.atan2(c[2]-.5,c[0]-.5))+360)%360
sect=lambda c:int(((ang(c)+22.5)%360)//45)
def steelcap(im): [im.putpixel((28+i,33+j),OLD.getpixel((47+i,47+j))) for i in range(14) for j in range(14)]
def tubeOf(f): return lambda im:f(im,44,44,20,20)
VAR={}
# A: each piece of the ring is a magnet, half scarlet and half azure
def tA(im,x,y,w,hh):
    ore(im,x,y,w//2,hh,R,3);ore(im,x+w//2,y,w//2,hh,B,3)
def hA(im): ore(im,28,48,3,10,R,2);ore(im,31,48,3,10,B,2)
def tipA(im,x,y,w,hh): ore(im,x,y,w,hh//2+1,R,1,edge=False);ore(im,x,y+hh//2+1,w,hh-hh//2-1,B,1,edge=False)

def one(P,gaps,cap,plate,tube=None,hub=None):
    return base(P,gaps,tube or tubeOf(lambda im,*q:ore(im,*q,P,3)),cap or steelcap,hub or hA,plate,lambda im,*q:ore(im,*q,P,1,edge=False,glow=1))
VAR['A']=build(lambda o,c:sect(c)%2,one(R,False,None,None),one(B,False,None,None))
# B: one half of the wheel scarlet, the other azure, as in the recipe
VAR['B']=build(lambda o,c:int(c[0]>.5+1e-3),one(R,False,None,None),one(B,False,None,None))
# C: loose windings, the magnets show between the strands and at the outer ends; scarlet and azure in turn
cp=lambda P:(lambda im:mag(im,28,33,14,14,P))
old=lambda im:None
VAR['C']=build(lambda o,c:sect(c)%2,one(R,True,cp(R),lambda im,*q:steel(im,*q),old,old),one(B,True,cp(B),lambda im,*q:steel(im,*q),old,old))
# D: everything that is not wire is neodymium, in turn
VAR['D']=build(lambda o,c:sect(c)%2,one(R,False,cp(R),lambda im,*q:ore(im,*q,R,4)),one(B,False,cp(B),lambda im,*q:ore(im,*q,B,4)))
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30)
    names={'now':'Now','A':'A  Magnets in the ring, caps stay steel','B':'B  One half scarlet, one half azure','C':'C  Loose wire, magnets show between it','D':'D  Magnets in the ring and as caps'}
    H=560;sh=Image.new('RGB',(1240,5*H),(54,58,66));d=ImageDraw.Draw(sh)
    for n,k in enumerate(names):
        if k=='now': im,r.T,r.F=OLD,T0,F0
        else: im,r.T,r.F=VAR[k]; im.save(f'/tmp/coil/tex_{k}.png')
        sh.paste(r.render(im,25,12,500),(10,n*H+50));sh.paste(r.render(im,35,28,500,tilt=False),(530,n*H+50))
        ic=r.render(im,45,30,48,tilt=False,ss=6);sh.paste(ic.resize((144,144),0),(1070,n*H+220))
        d.text((24,n*H+14),names[k],font=f,fill='white')
        if n: d.line((0,n*H,1240,n*H),fill=(90,95,105),width=2)
    sh.save('/mnt/user-data/outputs/neodymium-coil-mockups.png')
