"""Mock-ups for the Moon Chakram: every style is three parts (grip, ring, one blade; the other blade is the same turned half round)."""
import math, numpy as np
from PIL import Image
U='/mnt/user-data/uploads/Minecraft/Forge Modding/Quicreate/src/main/resources/assets/quicreate/textures/item/moon_chakram.png'
h=lambda s,a=255:(int(s[:2],16),int(s[2:4],16),int(s[4:],16),a)
new=lambda:np.zeros((16,16,4),np.uint8)
turn=lambda a:a[::-1,::-1].copy()
def over(*ls):
    o=np.zeros((16,16,4),float)
    for l in ls:
        l=l.astype(float); a=l[...,3:]/255; b=o[...,3:]/255; oa=a+b*(1-a)
        o[...,:3]=np.where(oa>0,(l[...,:3]*a+o[...,:3]*b*(1-a))/np.maximum(oa,1e-9),0); o[...,3:]=oa*255
    return np.round(o).astype(np.uint8)
def fade(a,k,tint=None):
    a=a.copy()
    if tint:
        g=a[...,:3].astype(float).mean(-1,keepdims=True)/255; a[...,:3]=np.clip(np.array(h(tint)[:3])*(0.45+0.75*g),0,255)
    a[...,3]=(a[...,3]*k).astype(np.uint8); return a
MINT=['f2fefd','d3fcf9','c5f8f4','aff2ee']; DARK='2b2d31'; PLUM='4d4459'; PLUM2='423b4b'; PLAT='c5dbf0'
ECHO=['034150','052a32','043743','08505a','075764','04585d']
Y,X=np.mgrid[0:16,0:16]; x=X-7.5; y=Y-7.5
u=(x-y)/math.sqrt(2); v=(x+y)/math.sqrt(2); r=np.hypot(x,y); th=np.degrees(np.arctan2(-v,u))   # 0 = upper right end of the grip, 90 = towards the upper left blade
def edge(m):                                     # the pixels of m that touch the outside
    p=np.pad(m,1); return m&~(p[:-2,1:-1]&p[2:,1:-1]&p[1:-1,:-2]&p[1:-1,2:])
def grow(m):
    p=np.pad(m,1); return m|p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:]
def paint(a,m,c): a[m]=h(c)
def grip(style):
    g=new()
    his=np.array(Image.open(U).convert('RGBA'))
    if style=='his':
        ks=[h(c) for c in('08505a','111b21','034150','052a32','043b48','043743','075764','054d5b','04585d','043c4a','0a4952')]
        for k in ks: g[(his==k).all(-1)]=k
        return g
    L,W=(5.2,1.25) if style!='shard' else (5.9,1.7)
    m=(abs(u)<L)&(abs(v)<W*(1.05-0.35*abs(u)/L))
    paint(g,m,'034150'); paint(g,m&(v<-0.4),'075764'); paint(g,m&(v>0.5),'052a32')
    if style=='shard':
        paint(g,edge(m),'111b21'); paint(g,m&~edge(m),'054d5b')
        for (px,py,c) in((9,6,'29dfeb'),(8,7,'0a7884'),(6,9,'009295'),(7,8,'034150'),(10,5,'009295')): 
            if m[py,px]: g[py,px]=h(c)
    paint(g,m&(abs(u)>L-0.9),'111b21')
    return g
def style_a():
    his=np.array(Image.open(U).convert('RGBA')); g=grip('his'); rest=his.copy(); rest[g[...,3]>0]=0
    ring=new(); 
    for c in(PLUM,PLUM2,PLAT): k=(rest==h(c)).all(-1); ring[k]=rest[k]
    bl=rest.copy(); bl[ring[...,3]>0]=0; one=bl.copy(); one[(X+Y)>13]=0
    two=bl.copy(); two[(X+Y)<=13]=0
    return dict(name='1  Yours, as you drew it',grip=g,ring=ring,a=one,b=two,his=his)
def shade(m,outer):                               # bright towards the cutting edge, a dark back
    a=new(); paint(a,m,PLAT); 
    for lim,c in((2.4,'aff2ee'),(1.7,'c5f8f4'),(0.95,'f2fefd')): paint(a,m&(outer<lim),c)
    return a
def swap(a,**m):
    b=a.copy()
    for c,d in m.items(): b[(a==h(c[1:])).all(-1)]=h(d)
    return b
LIL,LILW,LILD,NAVY='b0a2dc','e6e0fa','7f76bd','3f3d70'
def style_a2():                                   # his shape: lilac platinum, a real shard to hold, echo veins in the backs of the blades
    A=style_a(); ring=swap(A['ring'],_c5dbf0=LIL,_4d4459=NAVY,_423b4b=NAVY)
    k=(ring==h(LIL)).all(-1); ring[k&((X+Y)%5==1)]=h(LILW); ring[k&(X+Y>17)&((X+Y)%5!=1)]=h(LILD)
    a=A['a'].copy(); d=(a==h(DARK)).all(-1); ve=d&(Y>1)&(X>1)&(X+Y>8); a[ve]=h('075764')
    for px,py,c in((6,4,'29dfeb'),(4,6,'009295'),(5,5,'0a7884')):
        if d[py,px]: a[py,px]=h(c)
    return dict(name='2  Yours, lilac platinum + shard',grip=grip('shard'),ring=ring,a=a,b=turn(a))
def style_b():                                    # two moons and nothing between them but the shard
    q=abs(th-90); d=np.hypot(u,v-2.6); m=(r<8.0)&(d>7.55)&(q<74)&(v<0.2)
    back=grow(m)&~m&(d<=7.55)&(q<66)&(r<7); a=shade(m,8.0-r); paint(a,m&(d<8.35)&(q<50),PLAT); paint(a,back,DARK)
    ring=new(); m2=(abs(u)<3.0)&(abs(u)>1.6)&(abs(v)<2.6); paint(ring,m2,LIL); paint(ring,m2&(v>0.6),LILD); paint(ring,m2&(v<-1.6),LILW)
    g=grip('shard'); return dict(name='3  Two moons',grip=over(g,ring),ring=new(),a=a,b=turn(a))
def style_c():                                    # hooks that run out of the two ends of the grip
    a=HOOK.copy()
    ring=new(); m2=(abs(abs(u)-4.6)<0.75)&(abs(v)<1.9); paint(ring,m2,LIL); paint(ring,m2&(v>0.4),LILD)
    return dict(name='4  Hooks',grip=over(grip('shard'),ring),ring=new(),a=a,b=turn(a))
def style_d():                                    # a closed halo of platinum, the shears as two axe heads on it
    ring=new(); m2=(r<5.75)&(r>3.7); paint(ring,m2,LILD); paint(ring,m2&(r<5.05)&(r>4.2),LIL); paint(ring,m2&(r<5.05)&(r>4.2)&(x+y<-3),LILW); paint(ring,m2&(r>=5.05),NAVY)
    a=AXE.copy()
    return dict(name='5  Halo',grip=grip('shard'),ring=ring,a=a,b=turn(a))
def drawn(rows):
    k=dict(W='f2fefd',M='c5f8f4',G='aff2ee',P=PLAT,D=DARK); a=new()
    for y,l in enumerate(rows):
        for x,c in enumerate(l):
            if c in k: a[y,x]=h(k[c])
    return a
HOOK=drawn(["WWWWW...........",".GMMMWWWW.......","..DGGMMMMWW.....","...DDPGGGMMW....",".....DDDPGGM....","........DDDD...."])
AXE=drawn([".....WMG........","...WWMGD........","..WMMGD.........",".WMMGPD.........",".WMGPD..........","WMGPD...........","MGDD............","GD.............."])
ALL=[style_a(),style_a2(),style_b(),style_c(),style_d()]
def orb(k=1.0):
    a=new(); R=2.6*k; m=r<R; paint(a,m,'cfdcff'); paint(a,m&(x+y<-0.6),'ffffff'); paint(a,m&(x+y>1.8),'8fa6e6'); return a
def stages(s):
    full=over(s['ring'],s['a'],s['b'],s['grip']) if 'his' not in s else s['his']
    held=over(s['ring'],s['a'],s['b']); ghost=over(s['ring'],s['a'],s['b'])
    out=over(fade(edge_ghost(ghost),0.5),s['grip'])
    return full,held,out
def edge_ghost(a):
    m=np.pad(a[...,3]>0,1); o=np.zeros_like(m); o[0,0]=True                     # only its outer outline
    while True:
        n=np.pad(grow(o),0)[:18,:18]&~m
        if (n==o).all(): break
        o=n|o
    e=(grow(o)&m)[1:-1,1:-1]; g=new(); g[e]=h('0a7884'); g[e&(X+Y>15)]=h('075764'); return g
if __name__=='__main__':
    S=15; W=Image.new('RGB',(5*17*S,len(ALL)*17*S),(70,74,84))
    for j,s in enumerate(ALL):
        f,k,o=stages(s)
        for i,a in enumerate((f,k,o,s['a'],s['grip'])):
            im=Image.fromarray(a).resize((16*S,16*S),0); W.paste(im,(i*17*S,j*17*S),im)
        im=Image.fromarray(f).resize((32,32),0); W.paste(im,(16*S-10,j*17*S),im)
    W.save('st.png')
