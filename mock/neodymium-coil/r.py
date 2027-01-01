import numpy as np, math
from PIL import Image
OBJ='/home/claude/quicreate/src/main/resources/assets/quicreate/models/block/neodymium_generator_coil/generator_coil.obj'
def load():
    V=[];T=[];F=[];o=''
    for l in open(OBJ):
        p=l.split()
        if not p: continue
        if p[0]=='v': V.append(list(map(float,p[1:4])))
        elif p[0]=='vt': T.append(list(map(float,p[1:3])))
        elif p[0]=='o': o=p[1]
        elif p[0]=='f': F.append((o,[(int(a.split('/')[0])-1,int(a.split('/')[1])-1) for a in p[1:]]))
    return np.array(V),np.array(T),F
V,T,F=load()
def render(tex,yaw=35,pitch=28,size=420,scale=None,ss=2,spin=0,tilt=True,bg=(54,58,66)):
    t=np.array(tex.convert('RGBA')).astype(float); th,tw=t.shape[:2]
    S=size*ss; c=(V.min(0)+V.max(0))/2; P=V-c
    if spin: a=math.radians(spin); P=P@np.array([[math.cos(a),0,-math.sin(a)],[0,1,0],[math.sin(a),0,math.cos(a)]]).T
    # axis y -> lie on its side (axis z)
    if tilt: P=P@np.array([[1,0,0],[0,0,1],[0,-1,0]]).T
    N0=P
    a=math.radians(yaw);b=math.radians(pitch)
    Ry=np.array([[math.cos(a),0,math.sin(a)],[0,1,0],[-math.sin(a),0,math.cos(a)]]);Rx=np.array([[1,0,0],[0,math.cos(b),-math.sin(b)],[0,math.sin(b),math.cos(b)]])
    Q=P@Ry.T@Rx.T
    k=scale or 0.9*S/(np.abs(Q[:,:2]).max()*2)
    X=Q[:,0]*k+S/2;Y=S/2-Q[:,1]*k;Z=Q[:,2]
    img=np.zeros((S,S,3))+np.array(bg);zb=np.full((S,S),-1e9)
    for o,f in F:
        n=np.cross(N0[f[1][0]]-N0[f[0][0]],N0[f[2][0]]-N0[f[0][0]]);l=np.linalg.norm(n)
        if l<1e-9: continue
        n/=l; lit=min(1,(1.0 if n[1]>0 else .5)*n[1]**2+.8*n[2]**2+.6*n[0]**2)
        for i in range(1,len(f)-1):
            tri=[f[0],f[i],f[i+1]];x=[X[v] for v,_ in tri];y=[Y[v] for v,_ in tri]
            d=(y[1]-y[2])*(x[0]-x[2])+(x[2]-x[1])*(y[0]-y[2])
            if abs(d)<1e-6: continue
            x0,x1=max(0,int(min(x))),min(S-1,int(max(x))+1);y0,y1=max(0,int(min(y))),min(S-1,int(max(y))+1)
            if x1<x0 or y1<y0: continue
            gx,gy=np.meshgrid(np.arange(x0,x1+1)+.5,np.arange(y0,y1+1)+.5)
            A=((y[1]-y[2])*(gx-x[2])+(x[2]-x[1])*(gy-y[2]))/d;B=((y[2]-y[0])*(gx-x[2])+(x[0]-x[2])*(gy-y[2]))/d;C=1-A-B
            z=A*Z[tri[0][0]]+B*Z[tri[1][0]]+C*Z[tri[2][0]]
            uv=[T[w] for _,w in tri];u=A*uv[0][0]+B*uv[1][0]+C*uv[2][0];v=A*uv[0][1]+B*uv[1][1]+C*uv[2][1]
            tx=np.clip((u*tw).astype(int),0,tw-1);ty=np.clip(((1-v)*th).astype(int),0,th-1);px=t[ty,tx]
            m=(A>=-1e-6)&(B>=-1e-6)&(C>=-1e-6)&(z>zb[y0:y1+1,x0:x1+1])&(px[...,3]>128)
            zb[y0:y1+1,x0:x1+1][m]=z[m];img[y0:y1+1,x0:x1+1][m]=(px[...,:3]*lit)[m]
    return Image.fromarray(img.clip(0,255).astype('uint8')).resize((size,size),Image.BOX)
def islands():
    d={}
    for o,f in F:
        uv=np.array([T[w] for _,w in f]);a=(uv[:,0].min()*64,(1-uv[:,1].max())*64,uv[:,0].max()*64,(1-uv[:,1].min())*64)
        p=np.array([V[v] for v,_ in f]);n=np.cross(p[1]-p[0],p[2]-p[0]);n=n/(np.linalg.norm(n)+1e-9);c=p.mean(0)
        d.setdefault(tuple(round(x,1) for x in a),[]).append((o,tuple(c.round(2)),tuple(n.round(1)),tuple((p.max(0)-p.min(0)).round(2))))
    return d
