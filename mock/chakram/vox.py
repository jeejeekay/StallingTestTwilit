"""Boxes for pixels, drawn back to front. Each part has its own thickness: that is the 'layered' model."""
import numpy as np, math
from PIL import Image, ImageDraw
def rx(a):c,s=math.cos(a),math.sin(a);return np.array([[1,0,0],[0,c,-s],[0,s,c]])
def ry(a):c,s=math.cos(a),math.sin(a);return np.array([[c,0,s],[0,1,0],[-s,0,c]])
def rz(a):c,s=math.cos(a),math.sin(a);return np.array([[c,-s,0],[s,c,0],[0,0,1]])
F=[((0,0,1),[(0,0,1),(1,0,1),(1,1,1),(0,1,1)]),((0,0,-1),[(0,0,0),(1,0,0),(1,1,0),(0,1,0)]),((1,0,0),[(1,0,0),(1,1,0),(1,1,1),(1,0,1)]),((-1,0,0),[(0,0,0),(0,1,0),(0,1,1),(0,0,1)]),((0,1,0),[(0,1,0),(1,1,0),(1,1,1),(0,1,1)]),((0,-1,0),[(0,0,0),(1,0,0),(1,0,1),(0,0,1)])]
L=np.array([-0.35,0.75,0.56]);L=L/np.linalg.norm(L)
def faces(tex,thick,M,at,alpha=1,glow=0,off=(0,0)):
    """tex 16x16; M turns, at places (world units: 1 = the item's width); off = shift within its own plane, in pixels"""
    out=[];A=tex[...,3]>0;t=thick/16
    for j in range(16):
        for i in range(16):
            if not A[j,i]: continue
            c=tex[j,i,:3].astype(float);al=tex[j,i,3]/255*alpha
            for n,q in F:
                if n[0] and 0<=i+n[0]<16 and A[j,i+n[0]]: continue
                if n[1] and 0<=j-n[1]<16 and A[j-n[1],i]: continue
                P=np.array([[(i+a+off[0])/16-.5,.5-(j+1-b+off[1])/16,(d-.5)*t] for a,b,d in q])@M.T+at
                N=M@np.array(n,float); k=0.62+0.42*max(0,N@L); k=k+(1.05-k)*glow
                out.append((P,N,np.clip(c*k,0,255),al))
    return out
def cube(at,s,c,M=np.eye(3),glow=1,alpha=1):
    out=[]
    for n,q in F:
        P=(np.array(q,float)-.5)*s@M.T+at;N=M@np.array(n,float);k=0.7+0.35*max(0,N@L);k=k+(1-k)*glow;out.append((P,N,np.clip(np.array(c,float)*k,0,255),alpha))
    return out
def draw(im,fs,cam,scale,cx,cy,dist=7,ss=1):
    """cam: rotation world -> view (z towards you)"""
    d=ImageDraw.Draw(im,'RGBA');L2=[]
    for P,N,c,a in fs:
        V=P@cam.T;n=cam@N;mid=V.mean(0)
        if n@(np.array([0,0,dist])-mid)<=0: continue
        L2.append((mid[2],V,c,a))
    L2.sort(key=lambda f:f[0])
    for _,V,c,a in L2:
        k=dist/(dist-V[:,2]); pts=[(cx+x*s*scale,cy-y*s*scale) for (x,y,_),s in zip(V,k)]
        d.polygon(pts,fill=(*[int(v) for v in c],int(255*a)),outline=(*[int(v) for v in c],int(255*a)) if a>.99 else None)
