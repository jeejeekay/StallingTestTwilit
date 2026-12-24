# Five flying takes on the star crawler, to pick from (0.10.0). python3 star_flyers.py [12345] draws star1.png ... Not part of the mod.
import sys, math, numpy as np
import os; sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..'))
import modelkit as K
from PIL import Image, ImageDraw, ImageFont
hexr=lambda c: np.array([[int(x[i:i+2],16) for i in (1,3,5)] for x in c],float)
K.RAMPS['crust']=hexr(['#1b1e26','#2b303b','#414855','#5c6572','#7c8691','#a0a8ae','#c8ccce'])
K.RAMPS['soft']=hexr(['#0a3550','#115f80','#1c93b0','#3cc4d4','#76e8e6','#b8f8f0','#f2fffc'])
K.RAMPS['dusk2']=hexr(['#130d24','#20163a','#322356','#483577','#654e9b','#8a72bf','#b9a4de'])
K.EMISSIVE.add('soft'); K.SHINE['soft']=.6
K.ROCK=K.ROCK+('crust','dusk2')
op=K.paint_face
def pf(w,h,mat,style,face,seed,cracks):
    if mat=='soft':
        rng=np.random.default_rng(seed); y,x=np.mgrid[0:h,0:w]; t=np.full((h,w),2.6)+(K.smooth_noise(rng,w,h,5)-.5)*1.6
        if min(w,h)>=5:                                   # two rows of suckers down the middle, a groove between
            lv=h>=w; a,b,n=(x,y,w) if lv else (y,x,h); c=(n-1)/2
            t[np.abs(a-c)<.8]-=1.0
            for s in (-1,1):
                d=np.hypot(a-(c+s*n*.25),(b%7)-3); t[d<1.9]=4.4; t[d<1.0]=6; t[(d>=1.9)&(d<2.7)]-=.8
        e=np.minimum(np.minimum(x,w-1-x),np.minimum(y,h-1-y)); t[e==0]-=.6
        return t
    return op(w,h,mat,style,face,seed,cracks)
K.paint_face=pf
R='crust'; S='soft'
def arm(p,nm,at,rot,segs,w0,w1,L,curl=0,bend=0,thick=.55,spine=None,feet=True,tip='eye',rock=R,soft=S,cu=None,flare=0):
    """segs lengths L each; curl per joint in degrees (+ = up), bend sideways"""
    q=p.part(nm,at,rot); W=w0
    for i in range(segs):
        w=w0+(w1-w0)*i/max(1,segs-1); t=w*thick
        q.box(-w/2,-t*.62,-L-1,w,t*.62,L+2,rock); q.box(-w*.36,-t*.62-w*.16,-L*.9,w*.72,w*.17,L*.8,rock)
        q.box(-w*.42,0,-L-.5,w*.84,t*.4,L+1,soft)
        if feet:
            for s in (-1,1):
                q.part(f'{nm}f{i}{s}',(s*w*.44,t*.2,-L*.5),(0,0,s*-32)).box(-1,0,-2,2,w*.36,4,soft)
        if spine and i<segs-1 or spine and tip!='eye':
            q.part(f'{nm}s{i}',(0,-t*.62-w*.12,-L*.5),(24,0,45)).box(-w*.13,-w*.13,-w*.1,w*.26,w*.26,w*.2,spine) if False else q.part(f'{nm}s{i}',(0,-t*.6-w*.1,-L*.45),(-28,45,0)).box(-w*.11,-w*.55,-w*.11,w*.22,w*.6,w*.22,spine)
        if i==segs-1:
            if tip=='eye': q.part(nm+'e',(0,-t*.3,-L-1),(0,45,0)).box(-w*.34,-w*.34,-w*.34,w*.68,w*.68,w*.68,'moonlit')
            elif tip=='claw': q.part(nm+'e',(0,-t*.3,-L-1),(0,45,0)).box(-w*.3,-w*.4,-w*.3,w*.6,w*.7,w*.6,'diamond')
            break
        c=cu[i] if cu else curl
        q=q.part(f'{nm}{i}',(0,0,-L),(c,bend,0))
    return q
def disc(p,rad,h,rock=R,soft=S):
    k=rad*.924
    for a in (0,45): d=p.part(f'dk{a}{rad}',rot=(0,a,0)); d.box(-k*.76,-h,-k*.76,k*1.52,h,k*1.52,rock); d.box(-k*.64,0,-k*.64,k*1.28,h*.45,k*1.28,soft)
    p.box(-k*.42,-h*1.35,-k*.42,k*.84,h*.5,k*.84,rock)
def maw(p,r,y):
    for i in range(5): a=i*72; p.part(f'mw{i}',rot=(0,a,0)).part(f'mx{i}',(0,y,-r),(38,0,0)).box(-r*.32,-1,-1.5,r*.64,r*1.0,3,'ivory')
    p.part('mwt',(0,y,0),(0,45,0)).box(-r*.7,-1,-r*.7,r*1.4,2,r*1.4,'blood')
def model(): m=K.Model('star',(1024,1024)); return m,m.root.part('all',(0,-24,0))

def one(pose):                                            # Starfall
    m,b=model(); f=pose=='dive'
    if f: b.rot=(0,0,0)
    disc(b,17,9); maw(b,8,4)
    b.part('gem',(0,-14,0),(0,45,0)).box(-5,-5,-5,10,8,10,'diamond')
    for i in range(5):
        if f: arm(b,f'a{i}',(0,0,0),(0,i*72,0),4,17,6,17,cu=(74,14,-6),spine='diamond',tip='claw') if False else arm(b.part(f'h{i}',rot=(0,i*72,0)),f'a{i}',(0,-2,-13),(-62,0,0),4,16,6,17,cu=(-14,-8,-4),spine='diamond')
        else: arm(b.part(f'h{i}',rot=(0,i*72,0)),f'a{i}',(0,-2,-13),(4,0,0),4,17,6,17,cu=(10,-9,-14),bend=9,spine='diamond')
    return m
def two(pose):                                            # Basket star
    m,b=model(); r=np.random.default_rng(4); op_=pose=='open'
    disc(b,13,9); b.part('lamp',(0,9,0),(0,45,0)).box(-6,-4,-6,12,12,12,'moonlit'); 
    for i in range(6): b.part(f'cg{i}',rot=(0,i*60,0)).part(f'cj{i}',(0,3,-9),(20,0,0)).box(-1.5,0,-1.5,3,17,3,R)
    def grow(q,nm,L,w,n,down):
        q.box(-w/2,-w/2,-L-1,w,w,L+2,R); q.box(-w*.34,w*.3,-L,w*.68,w*.4,L,S)
        if n==0: q.part(nm+'t',(0,0,-L),(0,45,0)).box(-w*.55,-w*.55,-w*.55,w*1.1,w*1.1,w*1.1,'moonlit'); return
        for s in (-1,1): grow(q.part(f'{nm}{"ab"[s>0]}',(0,0,-L),(down*(1 if s<0 else 1.35),s*(20+5*n),0)),f'{nm}{"ab"[s>0]}',L*.86,max(2.2,w*.72),n-1,down*1.1)
    for i in range(5): grow(b.part(f'h{i}',rot=(0,i*72,0)).part(f'g{i}',(0,-3,-10),(-20 if op_ else -4,0,0)),f'g{i}_',25,9.5,2,9 if op_ else -30)
    return m
def three(pose):                                          # Swarm: small crawlers make one shape
    m,b=model()
    def small(at,rot,sz,nm,lead=False):
        q=b.part(nm,at,rot); q.box(-sz*.5,-sz*.34,-sz*.5,sz,sz*.5,sz,'dusk2' if lead else R); q.box(-sz*.4,sz*.1,-sz*.4,sz*.8,sz*.22,sz*.8,S)
        if lead: q.part(nm+'g',(0,-sz*.4,0),(0,45,0)).box(-sz*.26,-sz*.3,-sz*.26,sz*.52,sz*.5,sz*.52,'diamond')
        for k in range(5):
            u=q.part(f'{nm}l{k}',rot=(0,k*72+10,0)).part(f'{nm}m{k}',(0,0,-sz*.42),(-12,0,0)); u.box(-sz*.2,-sz*.22,-sz*.55,sz*.4,sz*.3,sz*.6,'dusk2' if lead else R).box(-sz*.15,sz*.05,-sz*.5,sz*.3,sz*.14,sz*.5,S)
    r=np.random.default_rng(3); n=0
    small((0,0,0),(8,0,90 if pose=='wheel' else 0),19,'lead',True)
    if pose=='star':
        for i in range(5):
            a=math.radians(i*72)
            for k,(d,z) in enumerate(((27,15),(45,12.5))): small((math.sin(a)*d,math.sin(k*2+i)*2.5,-math.cos(a)*d),(r.random()*16-8,-math.degrees(a)+36,r.random()*16-8),z,f's{n}'); n+=1
    elif pose=='wheel':
        for i in range(9): a=math.radians(i*40); small((0,math.sin(a)*37,-math.cos(a)*37),(-math.degrees(a)*1.0,0,90),16,f's{i}')
    else:                                                  # a serpent of them behind the big one
        for i in range(8): t=(i+1)/8; small((0,-15*math.sin(t*6.6),6+t*98),(38*math.cos(t*6.6),i*31,0),17-7*t,f's{i}')
    return m
def four(pose):                                           # Manta star
    m,b=model(); d=pose=='bank'
    disc(b,16,9); b.box(-12,-10,-22,24,10,16,R).box(-10,0,-21,20,4,16,S); maw(b.part('mm',(0,0,-6)),7,4)
    for s,n in ((1,'l'),(-1,'r')):
        b.part(f'ey{n}',(s*11,-7,-20),(0,s*-30,0)).box(-2.5,-2.5,-3,5,5,5,'moonlit')
        b.part(f'ln{n}',(s*8,-1,-21),(14,s*-10,0)).box(-3,-3,-13,6,5,14,R).box(-2.2,1.5,-12,4.4,2,12,S)
        up=(26 if d else 14); q=b.part(f'w{n}',(s*12,-3,0),(0,0,s*(-up if not d else -up*(1 if s>0 else -.6))))
        q2=q
        for i,(ln,z0,z1) in enumerate(((22,-20,18),(20,-15,17),(18,-8,17),(12,1,15))):
            x=0 if s>0 else -ln; h=7-1.5*i
            q2.box(x,-h,z0,ln,h,z1-z0,R).box(x,0,z0+2,ln,2.4,z1-z0-4,S)
            q2.part(f'cr{n}{i}',(s*ln*.5,-h,(z0+z1)/2),(0,45,0)).box(-3+i*.4,-2,-3+i*.4,6-i*.8,3,6-i*.8,'diamond' if i%2 else 'geode')
            q2.box(x,-h*.8,z0-3,ln,h*.7,4,R)
            if i<3: q2=q2.part(f'w{n}{i}',(s*ln,0,0),(0,s*-6,s*(-10 if d else 13)))
    for k,a in enumerate((150,180,210)): arm(b.part(f'h{k}',rot=(0,a,0)),f't{k}',(0,-2,-13),(-6,0,0),6 if k==1 else 5,9,3,15,cu=(6,-9,-10,8,10),bend=(k-1)*6+4,tip='eye',feet=False)
    return m
def five(pose):                                           # Crown of thorns, upright like a halo
    m,b=model(); b.rot=(90,0,0)                            # its face (underside) toward us
    b.rot=(-90,0,0); op_=pose=='open'
    disc(b,18,10,'dusk2'); maw(b,11,4)
    b.part('ey',(0,6,0),(0,45,0)).box(-5.5,-1,-5.5,11,5,11,'evileye').box(-1.2,2,-5,2.4,3,10,'dark')
    for i in range(10):
        sp=i%2; arm(b.part(f'h{i}',rot=(0,i*36,0)),f'a{i}',(0,-1-sp*3,-15),(-8 if op_ else 26,0,0),3,10 if sp else 12,4,13 if sp else 17,cu=(-6,-8) if op_ else (30,34),spine='star' if sp else 'diamond',tip='claw' if sp else 'eye',feet=False,rock='dusk2' if sp else R)
        if op_ and i in (2,7): pass
    return m
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30); G=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',21)
def shot(fn,pose,yaw,pitch,scale,c=(0,-24,0)):
    m=fn(pose); m.pack(); t,_=m.paint(0); W,H=620,470
    return m.render(t,yaw,pitch,scale*2,(W*2,H*2),center=c,bg=(20,22,34)).resize((W,H),Image.LANCZOS), sum(1 for _ in m.cubes())
ALL=[('1','Starfall','one star, eyes on its five tips',one,[('fly',30,26,3.6),('fly',20,-34,3.6),('dive',25,6,3.4,(0,-54,0))]),
 ('2','The Net','arms that branch and branch, a lamp in the middle',two,[('open',30,24,3.3),('open',15,-30,3.3),('shut',25,6,3.9,(0,-34,0))]),
 ('3','Constellation','a swarm of small ones that makes shapes',three,[('star',25,38,3.9),('snake',62,16,3.4,(0,-24,42)),('wheel',68,10,3.7)]),
 ('4','Star Ray','two arms have become wings: moon rock on top, light below',four,[('fly',35,28,3.4,(0,-24,8)),('fly',25,-32,3.4,(0,-24,8)),('bank',-30,14,3.4,(0,-34,8))]),
 ('5','Crown','ten arms round one eye, hanging upright',five,[('open',0,0,3.0),('open',42,10,3.2),('shut',30,8,4.4)])]
if __name__=='__main__':
    pick=sys.argv[1] if len(sys.argv)>1 else '12345'
    for n,t,sub,fn,vs in ALL:
        if n not in pick: continue
        im=Image.new('RGB',(1860,470))
        for i,v in enumerate(vs): a,c=shot(fn,*v); im.paste(a,(i*620,0))
        d=ImageDraw.Draw(im); d.text((14,10),f'{n}  {t}',font=F,fill=(255,235,160)); d.text((14,48),sub,font=G,fill=(200,210,225)); im.save(f'star{n}.png'); print(n,c)
