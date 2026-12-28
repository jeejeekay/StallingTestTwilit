import json,sys,numpy as np
from clip import *
ARM=('humerus','ulna','hand')
def run2(rec,clip,rng=None):
    R=json.load(open(rec)); K=load('model1.js'); N=R['names']; rows=[]
    for fr in R['clips'][clip]:
        g={}; n={}
        for a in fr:
            nm=N[a[0]]
            if nm in ARM: s=n.get(nm,0); n[nm]=s+1; g.setdefault((nm,s),[]).extend(obbs(K,a,nm))
            elif nm in K and not nm.startswith('tail'): 
                c=[(A,o,h) for A,o,h in obbs(K,a,nm) if min(h)>1.2]; g.setdefault(nm,[]).extend(c)
        pts=lambda k: np.concatenate([A@(G*h[:,None])+o[:,None] for A,o,h in g[k]],1)
        face=g['head']+g['jaw']+g['incisor']; tr=g['chest']+g['vertebra']+g.get('neck',[])+g['ruff']; r={}
        for k in ARM[1:]:
            r[k+'>face']=max(depth(pts((k,s)),face) for s in (0,1)); r[k+'>trunk']=max(depth(pts((k,s)),tr) for s in (0,1))
        r['arm><arm']=max(depth(pts((k,0)),[b for x in ARM[1:] for b in g[(x,1)]]) for k in ARM[1:])
        r['face>floor']=0; r['ruff']=0
        r['hind>trunk']=0
        rows.append(r)
    return rows
if __name__=='__main__':
    for c in ('rake','zigzag'):
        for k in sys.argv[1]:
            w=run2('r%s.json'%k,c); print(c,k,' '.join('%s %.2f %3d%% |'%(q,max(r[q] for r in w),100*np.mean([r[q]>.12 for r in w])) for q in ('ulna>face','ulna>trunk','hand>face','hand>trunk','arm><arm')), 'worst at',{q:int(np.argmax([r[q] for r in w])) for q in ('ulna>trunk','hand>trunk','hand>face')})
