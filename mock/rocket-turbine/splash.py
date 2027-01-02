from fins import *
import random
OIL=['fffbe0','fff0a0','ffd45a','ffae3a','ff8030','e8502a','a83a24'];ICE=['ffffff','d8f6ff','a0e4ff','6cc4ff','4a98f0','3f74d8','33509a']
def flame_tex(t,blue):
    """squares of fire that run along the surface (32 round, 32 along), ragged towards the end"""
    C=[[int(c[i:i+2],16) for i in(0,2,4)] for c in(ICE if blue else OIL)];rng=np.random.RandomState(7);n=rng.rand(32,48)
    n=(n+np.roll(n,1,1)+np.roll(n,-1,1)*.8+np.roll(n,1,0)*.4)/3.2;a=np.zeros((32,32,4));s=int(t*51.2)
    for v in range(32):
        for u in range(32):
            k=n[u,(v-s)%48];h=v/31;q=h*6.2+(k-.5)*3.4;a[v,u,:3]=C[int(min(6,max(0,q)))];a[v,u,3]=0 if h>.5 and k<(h-.5)*1.05+.12 else 255
    return a
def surf(m,pts,tex,g='',n=12):
    L=[0]
    for (z,r),(y,q) in zip(pts,pts[1:]): L.append(L[-1]+math.hypot(y-z,q-r))
    for (i,((z0,r0),(z1,r1))) in enumerate(zip(pts,pts[1:])):
        for k in range(n):
            a,b=2*math.pi*k/n,2*math.pi*(k+1)/n;P=lambda r,w,z:(r*math.cos(w),r*math.sin(w),z)
            m.quad([P(r0,a,z0),P(r0,b,z0),P(r1,b,z1),P(r1,a,z1)],[(32*k/n,31.9*L[i]/L[-1]),(32*(k+1)/n,31.9*L[i]/L[-1]),(32*(k+1)/n,31.9*L[i+1]/L[-1]),(32*k/n,31.9*L[i+1]/L[-1])],tex,g,1,True)
def fire(m,t,blue,z0=36.5,plate=44.9,reach=9.6,r=3.2):
    eng._t['f:fire']=flame_tex(t,blue);p=plate
    surf(m,[(z0,r*.8),(z0+3,r*1.12),(p-2.2,r*1.2),(p-.8,r*1.5),(p-.35,r*2.1),(p-.8,reach*.86),(p-2.4,reach)],'f:fire')
    C=ICE if blue else OIL
    for c in range(1,7): own(f'f:{c}',[[C[c]]*2]*2)
    m.tube(z0-.2,r*.5,p-.5,r*.62,'f:hot',8,em=1);own('f:hot',[[C[0],C[1]],[C[1],C[0]]])
    R=random.Random(3)
    for j in range(46):                       # the splash: squares flung outwards along the plate, bent back and up
        ph,a,v,bk=R.random(),R.random()*2*math.pi,.75+.5*R.random(),R.random();s=(t*16/7.5+ph)%1;d=5+v*8.5*s**.8
        x,y,z=d*math.cos(a),d*math.sin(a)+3.2*s*s,p-.8-4.5*bk*s;h=(1.25-.95*s)*.5*(1.2 if bk>.5 else .9);m.box((x-h,y-h,z-h),(x+h,y+h,z+h),f'f:{min(6,1+int(s*6))}',em=1)
def frame(m,z,t='k:fin',o=7.7,i=5.7,w=1.1):
    m.box((-o,i,z),(o,o,z+w),t,ends=t);m.box((-o,-o,z),(o,-i,z+w),t,ends=t);m.box((-o,-i,z),(-i,i,z+w),t,ends=t);m.box((i,-i,z),(o,i,z+w),t,ends=t)
def burners(m,z0=18.5,z1=28.5,lit='o:flame'):
    """eight cans, their middles glow"""
    for i in range(8):
        a=math.radians(45*i);at=(4.6*math.cos(a),4.6*math.sin(a))
        m.tube(z0,1.2,z0+1.6,1.75,'o:steel',6,at=at);m.tube(z0+1.6,1.75,z0+3.2,1.75,'o:steel',6,at=at);m.tube(z0+3.2,1.5,z1-3.4,1.5,'o:core',6,at=at,em=1,vlen=5);m.tube(z1-3.4,1.75,z1-1.4,1.75,'o:bell',6,at=at,v0=2);m.tube(z1-1.4,1.75,z1,1.2,'o:bell',6,at=at)
        for z in(z0+4.9,):
            if z<z1-3.6: m.tube(z,1.85,z+.6,1.85,'o:steel',6,at=at);m.disc(z,1.4,1.85,'o:steel',6,back=True,at=at);m.disc(z+.6,1.4,1.85,'o:steel',6,at=at)
def panels(m,gaps,z0=18.5,z1=28.5,r=6.9,slot=None):
    """calorite plates over the burners; the sides in `gaps` stay open (whole, or only a slot)"""
    for i in range(8):
        a=45*(i+1);w=r*math.tan(math.pi/8)
        if i in gaps and slot is None: continue
        parts=[(z0,z1)] if i not in gaps else [(z0,slot[0]),(slot[1],z1)]
        for p,q in parts: m.box((r-.9,-w,p),(r,w,q),'k:fin',rot=a,ends='k:rib')
    for z in(z0,z1-1.2): m.ring(z,z+1.2,5.9,7.3,'o:brass')
def engine(m,gaps,slot=None):
    legs(m,(6,30));front(m,cut=(1,));burners(m);panels(m,gaps,slot=slot);turbine(m,28.5,33.5)
    inlet(m,y0=6);m.tube(33.5,5.8,35,3.4,'o:bell',8,v0=4);m.tube(35,3.4,37.6,4.9,'o:bell',8,v0=0,vlen=5);m.tube(35,3.1,37.6,4.6,'o:inner',8,inner=True,em=1);m.disc(37.6,4.6,4.9,'o:dark')
def rods4(m,x=6.7,z0=33,z1=45.5,t='o:brass',w=.65):
    for a in(-x,x):
        for b in(-x,x): m.box((a-w,b-w,z0),(a+w,b+w,z1),t)
def S1(t=0,blue=False):
    m=Mesh();engine(m,(7,3));frame(m,33.2);rods4(m);fire(m,t,blue,reach=10.6);heatplate(m,45,48);return m
def S2(t=0,blue=False):
    m=Mesh();engine(m,(0,2,4,6));frame(m,33.2);frame(m,37.2);frame(m,41.2);rods4(m);fire(m,t,blue,reach=10);heatplate(m,45,48);return m
def S3(t=0,blue=False):
    m=Mesh();engine(m,(0,2,3,4,6,7),slot=(20.9,26.1))
    for i in range(4): frame(m,33.2+2.5*i,w=1)
    rods4(m);fire(m,t,blue,reach=10);heatplate(m,45,48);return m
SS={'5A':S1,'5B':S2,'5C':S3}
NS={'5A':('5A  Open flame','Only rods round the flame. Wide gap on each side.'),'5B':('5B  Framed flame','Three open calorite frames. Every other panel left out.'),'5C':('5C  Caged flame','Four frames, closest to 3A. Short slots over the burners.')}
COLD.update({'o:core':'o:incold'})
if __name__=='__main__':
    H=620;W=Image.new('RGB',(1300,3*H),(47,50,58));d=ImageDraw.Draw(W)
    for i,(k,v) in enumerate(SS.items()):
        y=i*H;d.rectangle((0,y,1300,y+3),fill=(100,105,118));a,b=NS[k];d.text((24,y+16),a,font=f(36),fill='white');d.text((470,y+24),b,font=f(24,False),fill=(205,208,216))
        W.paste(render(v(.4),.03,SP,-118,22,(640,530),k=11.4),(5,y+84));m=v(.4);hooked(m);W.paste(render(m,.03,SP,-62,26,(640,530),k=9.6,mid=(0,3,24)),(652,y+84));print(k,len(v().q))
    W.save('/mnt/user-data/outputs/turboshaft-open-flame.png')
