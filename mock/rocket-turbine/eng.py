import numpy as np, math
from PIL import Image
C='/tmp/rt/t/assets/create/textures/block/';A='/tmp/rt/t/assets/ad_astra/textures/block/'
_t={}
def tex(n):
    if n in _t: return _t[n]
    p={'c':C,'a':A}[n[0]]+n[2:]+'.png'
    i=Image.open(p).convert('RGBA');s=min(i.size);_t[n]=np.array(i.crop((0,0,s,s))).astype(float);return _t[n]
def own(n,rows):
    """a tile from rows of hex colours"""
    a=np.array([[[int(c[k:k+2],16) for k in(0,2,4)]+[255] for c in r] for r in rows],float);_t[n]=a
def sub(n,src,x,y,w,h): _t[n]=tex(src)[y:y+h,x:x+w]
# own tiles: bands along the body (v runs along the machine), in Create's greys
G=['3c3b3d','4a494b','5b595b','6b686a','7d7a7c','949193','b0adae']
def band(cols,w=8,seam=None):
    out=[]
    for j,c in enumerate(cols): out.append([c if not(seam is not None and i==0) else seam for i in range(w)])
    return out
own('o:hull',band([G[1],G[4],G[3],G[3],G[2],G[3],G[3],G[2]],6,G[2]))
own('o:rib',band([G[5],G[3],G[1]],4))
own('o:dark',band(['2b2a2e','353438','2f2e32','353438'],4))
own('o:blade',[[G[6],G[5],G[4]],[G[6],G[5],G[3]],[G[5],G[4],G[3]],[G[5],G[4],G[2]]])
own('o:hotblade',[['ffd27a','ff9c3d','e0602a'],['ffb454','f07a30','c04a25'],['f07a30','c04a25','8a3324'],['c04a25','8a3324','5d2a26']])
own('o:bell',band(['8a5a3a','a1704a','9a6f62','7d6580','5f6690','56708f','5b6b78',G[3],G[3],G[2]],5))   # steel that has been hot: straw, purple, blue
own('o:inner',band(['ffcf70','ff9a3c','d85a28','9a3a24','5a2a26','3a2528'],4))
def plate(hi,a,b,c,lo):
    R=[]
    for y in range(8): R.append([hi if y==0 else lo if y==7 else a if x<5-(y//2) else b if x<7 else c for x in range(8)])
    return R
own('o:brass',plate('f2d274','ddb450','d2a748','c79b43','9a7234'))
own('o:copper',plate('e98a6e','cf6e52','c56549','bb5c42','8f4534'))
sub('o:axis','c:axis_top',6,6,4,4)
own('o:flame',band(['fffbe0','fff0a0','ffd45a','ffae3a','ff8030','ff5a28'],4))
own('o:blue',band(['ffffff','d8f6ff','a0e4ff','6cc4ff','4a98f0','3f74d8'],4))
own('o:shaft',[[G[5],G[6],G[5],G[3]]]*2+[[G[4],G[5],G[4],G[2]]])
own('o:black',[['17161a']*2]*2)
class Mesh:
    def __init__(s): s.q=[]
    def quad(s,v,uv,t,g='',em=0,two=False): s.q.append((np.array(v,float),np.array(uv,float),t,g,em,two))
    def box(s,a,b,t,g='',rot=0,at=(0,0),ends=None,em=0,skip=''):
        """rot: about z through at"""
        x0,y0,z0=a;x1,y1,z1=b;c,sn=math.cos(math.radians(rot)),math.sin(math.radians(rot))
        f=lambda x,y,z:(at[0]+(x-at[0])*c-(y-at[1])*sn,at[1]+(x-at[0])*sn+(y-at[1])*c,z)
        L,H,D=x1-x0,y1-y0,z1-z0;e=ends or t
        def q(p,u,v,tt,n):
            if n in skip: return
            s.quad([f(*i) for i in p],[(0,v),(u,v),(u,0),(0,0)],tt,g,em)
        q([(x0,y0,z0),(x0,y0,z1),(x0,y1,z1),(x0,y1,z0)],D,H,t,'w')
        q([(x1,y0,z1),(x1,y0,z0),(x1,y1,z0),(x1,y1,z1)],D,H,t,'e')
        q([(x0,y1,z1),(x1,y1,z1),(x1,y1,z0),(x0,y1,z0)],L,D,t,'u')
        q([(x0,y0,z0),(x1,y0,z0),(x1,y0,z1),(x0,y0,z1)],L,D,t,'d')
        q([(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)],L,H,e,'s')
        q([(x1,y0,z0),(x0,y0,z0),(x0,y1,z0),(x1,y1,z0)],L,H,e,'n')
    def tube(s,z0,r0,z1,r1,t,n=8,g='',at=(0,0),inner=False,em=0,gaps=(),v0=0,turn=.5,vlen=None):
        for i in range(n):
            if i in gaps: continue
            a,b=[2*math.pi*(i+turn+k)/n for k in(0,1)]
            k=1/math.cos(math.pi/n)
            P=lambda r,w,z:(at[0]+r*k*math.cos(w),at[1]+r*k*math.sin(w),z)
            L=2*max(r0,r1)*math.tan(math.pi/n);V=vlen or math.hypot(z1-z0,r1-r0)
            p=[P(r0,a,z0),P(r0,b,z0),P(r1,b,z1),P(r1,a,z1)]
            uv=[(0,v0),(L,v0),(L,v0+V),(0,v0+V)]
            if inner: p=p[::-1];uv=uv[::-1]
            s.quad(p,uv,t,g,em)
    def disc(s,z,r0,r1,t,n=8,g='',back=False,at=(0,0),em=0,turn=.5,gaps=()):
        for i in range(n):
            if i in gaps: continue
            a,b=[2*math.pi*(i+turn+k)/n for k in(0,1)];k=1/math.cos(math.pi/n)
            P=lambda r,w:(at[0]+r*k*math.cos(w),at[1]+r*k*math.sin(w),z)
            L=2*r1*math.tan(math.pi/n)
            p=[P(r0,a),P(r1,a),P(r1,b),P(r0,b)];uv=[(0,r1-r0),(0,0),(L,0),(L,r1-r0)]
            if back: p=p[::-1];uv=uv[::-1]
            s.quad(p,uv,t,g,em)
    def ring(s,z0,z1,r0,r1,t,n=8,g='',at=(0,0),side=None,em=0):
        s.tube(z0,r1,z1,r1,t,n,g,at,em=em);s.tube(z0,r0,z1,r0,side or t,n,g,at,inner=True,em=em);s.disc(z0,r0,r1,side or t,n,g,True,at,em);s.disc(z1,r0,r1,side or t,n,g,False,at,em)
    def blades(s,z,r0,r1,n,t,g,wide=3,pitch=40,at=(0,0),em=0):
        p=math.radians(pitch)
        for i in range(n):
            a=2*math.pi*i/n;r=np.array([math.cos(a),math.sin(a),0]);u=np.array([-math.sin(a),math.cos(a),0]);d=u*math.sin(p)+np.array([0,0,1])*math.cos(p)
            o=np.array([at[0],at[1],z]);w=lambda q,k:o+r*q+d*k*wide/2
            s.quad([w(r0,-.8),w(r0,.8),w(r1,1),w(r1,-1)],[(0,4),(3,4),(3,0),(0,0)],t,g,em,True)
    def pipe(s,pts,t,w=2,g=''):
        for a,b in zip(pts,pts[1:]):
            lo=[min(a[k],b[k])-w/2 for k in range(3)];hi=[max(a[k],b[k])+w/2 for k in range(3)];s.box(lo,hi,t,g)
def spin(v,g,t,sp):
    if g not in sp: return v
    k,ax,at=sp[g];a=k*t;c,s=math.cos(a),math.sin(a);w=v.copy();x,y=v[:,0]-at[0],v[:,1]-at[1];w[:,0]=at[0]+x*c-y*s;w[:,1]=at[1]+x*s+y*c;return w
def render(m,t=0,sp={},yaw=35,pitch=24,size=(900,520),k=None,ss=2,bg=(47,50,58),mid=(0,0,24),up=0):
    W,H=size[0]*ss,size[1]*ss;a,b=math.radians(yaw),math.radians(pitch)
    # the machine lies along z; z is drawn to the right
    R1=np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]]);R2=np.array([[1,0,0],[0,math.cos(b),-math.sin(b)],[0,math.sin(b),math.cos(b)]]);R=R2@R1
    im=np.zeros((H,W,3))+np.array(bg);zb=np.full((H,W),-1e9);k=(k or 14)*ss
    for v,uv,tn,g,em,two in m.q:
        v=spin(v,g,t,sp);n=np.cross(v[1]-v[0],v[2]-v[0]);l=np.linalg.norm(n)
        if l<1e-9:
            n=np.cross(v[2]-v[0],v[3]-v[0]);l=np.linalg.norm(n)
            if l<1e-9: continue
        n/=l;p=(v-np.array(mid))@R.T
        if (R@n)[2]<0:
            if not two: continue
            n=-n
        lit=1 if em else min(1,(1 if n[1]>0 else .5)*n[1]**2+.8*n[0]**2+.64*n[2]**2)
        X=p[:,0]*k+W/2;Y=H/2-(p[:,1]+up)*k;Z=p[:,2];T=tex(tn);th,tw=T.shape[:2]
        for i in((0,1,2),(0,2,3)):
            x,y=X[list(i)],Y[list(i)];d=(y[1]-y[2])*(x[0]-x[2])+(x[2]-x[1])*(y[0]-y[2])
            if abs(d)<1e-6: continue
            x0,x1,y0,y1=max(0,int(x.min())),min(W-1,int(x.max())+1),max(0,int(y.min())),min(H-1,int(y.max())+1)
            if x1<x0 or y1<y0: continue
            gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
            A_=((y[1]-y[2])*(gx-x[2])+(x[2]-x[1])*(gy-y[2]))/d;B_=((y[2]-y[0])*(gx-x[2])+(x[0]-x[2])*(gy-y[2]))/d;C_=1-A_-B_
            z=A_*Z[i[0]]+B_*Z[i[1]]+C_*Z[i[2]];q=uv[list(i)];u=A_*q[0,0]+B_*q[1,0]+C_*q[2,0];w=A_*q[0,1]+B_*q[1,1]+C_*q[2,1]
            px=T[np.floor(w+1e-4).astype(int)%th,np.floor(u+1e-4).astype(int)%tw]
            o=(A_>=-1e-6)&(B_>=-1e-6)&(C_>=-1e-6)&(z>zb[y0:y1+1,x0:x1+1]+1e-4)&(px[...,3]>100)
            zb[y0:y1+1,x0:x1+1][o]=z[o];im[y0:y1+1,x0:x1+1][o]=(px[...,:3]*lit)[o]
    return Image.fromarray(im.clip(0,255).astype('uint8')).resize(size,Image.BOX)
