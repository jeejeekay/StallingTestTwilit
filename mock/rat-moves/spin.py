import json,sys,numpy as np
for k in sys.argv[1]:
    R=json.load(open('r%s.json'%k)); N=R['names']
    for c in ('rake','zigzag'):
        w={}; prev=None
        for t,f in enumerate(R['clips'][c]):
            n={}; cur={}
            for a in f: i=n.get(a[0],0); n[a[0]]=i+1; cur[(a[0],i)]=np.array(a[4:10])
            if prev:
                for q,v in cur.items():
                    p=prev[q]; f1=v[:3]; u=p[3:]-f1*(p[3:]@f1); u/=np.linalg.norm(u)+1e-9
                    d=np.degrees(np.arccos(np.clip(u@v[3:],-1,1))); m=np.degrees(np.arccos(np.clip(p[:3]@f1,-1,1)))
                    if d>w.get(N[q[0]],(0,))[0]: w[N[q[0]]]=(round(d),t,round(m))
            prev=cur
        print(k,c,sorted(((v,n) for n,v in w.items()),reverse=True)[:6])
