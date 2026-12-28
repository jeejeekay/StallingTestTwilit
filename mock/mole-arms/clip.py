"""How deep the arms are inside the rest of it, for every tick of a recording. Blocks. clip.py rec.json model.js [clip ...]"""
import sys,json,numpy as np
ARM=('upper','fore','hand','finger'); FACE=('head','jaw','nose'); STAR=('feeler','feeler_tip'); TRUNK=('chest','belly','base')
def rx(r):
    a,b,c=r; X=np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]]); Y=np.array([[np.cos(b),0,np.sin(b)],[0,1,0],[-np.sin(b),0,np.cos(b)]]); Z=np.array([[np.cos(c),-np.sin(c),0],[np.sin(c),np.cos(c),0],[0,0,1]]); return Z@Y@X
def cubes(p,M=np.eye(3),o=np.zeros(3)):
    o=o+M@np.array(p['pos']); M=M@rx(p['rot']); out=[]
    for c in p['cubes']: lo=np.array(c[2:5]);s=np.array(c[5:8]); out.append((M,o+M@(lo+s/2),s/2))
    for k in p['kids']: out+=cubes(k,M,o)
    return out
def load(model): d=json.loads(open(model).read().split('=',1)[1].rstrip().rstrip(';')); return {n:cubes(k) for n,k in d['m']['kids'].items()}
G=np.array(np.meshgrid(*[np.linspace(-1,1,n) for n in (4,4,6)],indexing='ij')).reshape(3,-1)
def obbs(kids,a,name):
    f=np.array(a[4:7]);u=np.array(a[7:10]);u=u-f*(u@f);u/=np.linalg.norm(u);x=np.cross(u,f);B=np.stack([x*a[10]/16,-u*a[10]/16,-f*a[11]/16],1);p=np.array(a[1:4])
    return [(B@M,p+B@o,h) for M,o,h in kids[name]]
def depth(P,bs):
    """greatest depth of any of these points in any of these boxes"""
    best=0
    for A,o,h in bs:
        s=np.linalg.norm(A,axis=0); P=P[:,P[1]>.02]
        if not P.shape[1]: return 0
        q=(A/s).T@(P-o[:,None]); d=((h*s)[:,None]-abs(q)).min(0).max(); best=max(best,d)
    return best
def run(rec,model,want=None):
    R=json.load(open(rec)); K=load(model); N=R['names']; res={}
    for c,F in R['clips'].items():
        if want and c not in want: continue
        rows=[]
        for fr in F:
            g={}; n=0
            for a in fr:
                if a[0]<0 or N[a[0]] not in K: continue
                nm=N[a[0]]
                if nm in ARM: side=0 if n<7 else 1; n+=1; g.setdefault((nm,side),[]).extend(obbs(K,a,nm))
                else: g.setdefault(nm,[]).extend(obbs(K,a,nm))
            pts=lambda k: np.concatenate([A@(G*h[:,None])+o[:,None] for A,o,h in g[k]],1)
            face=[b for x in FACE for b in g[x]]; star=[b for x in STAR for b in g.get(x,[])]; trunk=[b for x in TRUNK for b in g[x]]; r={}
            for k in ARM:
                r[k+'>face']=max(depth(pts((k,s)),face) for s in (0,1)); r[k+'>star']=max(depth(pts((k,s)),star) for s in (0,1))
                if k!='upper': r[k+'>trunk']=max(depth(pts((k,s)),trunk) for s in (0,1))
            other=[b for x in ('fore','hand','finger') for b in g[(x,1)]]; r['hand><hand']=max(depth(pts((k,0)),other) for k in ('fore','hand','finger'))
            rows.append(r)
        res[c]=rows
    return res
def table(res):
    ks=list(next(iter(res.values()))[0]); print('%-10s'%''+' '.join('%11s'%k.replace('finger','fing') for k in ks))
    for c,rows in res.items(): print('%-10s'%c+' '.join('%5.2f %3d%%  '%(max(r[k] for r in rows),100*np.mean([r[k]>.12 for r in rows])) for k in ks))
if __name__=='__main__': table(run(sys.argv[1],sys.argv[2],sys.argv[3:]))
