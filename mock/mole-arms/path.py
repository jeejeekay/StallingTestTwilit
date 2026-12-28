import json,sys,numpy as np
R=json.load(open(sys.argv[1])); N=R['names']; F=R['clips'][sys.argv[2]]; a,b=int(sys.argv[3]),int(sys.argv[4])
for nm in ('hand','fore'):
    for s in (0,1):
        P=np.array([[x[1:4] for x in fr if x[0]>=0 and N[x[0]]==nm][s] for fr in F]); v=np.diff(P,axis=0); j=np.linalg.norm(np.diff(v,axis=0),axis=1); print(nm,s,'speed',' '.join('%.1f'%x for x in np.linalg.norm(v,axis=1)[a:b]),'| jolt',' '.join('%.1f'%x for x in j[a:b]))
