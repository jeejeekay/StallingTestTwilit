"""How evenly the hands and elbows go: the largest change of speed from one tick to the next, and the largest step. Blocks."""
import json,sys,numpy as np
for f in sys.argv[1:]:
    R=json.load(open(f)); N=R['names']; print(f)
    for c,F in R['clips'].items():
        out=[]
        for nm in ('hand','fore'):
            for s in (0,1):
                P=np.array([[a[1:4] for a in fr if a[0]>=0 and N[a[0]]==nm][s] for fr in F]); v=np.diff(P,axis=0); a=np.diff(v,axis=0); out+=[np.linalg.norm(v,axis=1).max(),np.linalg.norm(a,axis=1).max(),(np.linalg.norm(a,axis=1)>.5).sum()]
        print('  %-10s hands step %.2f jolt %.2f (%d)   elbows step %.2f jolt %.2f (%d)'%(c,max(out[0],out[3]),max(out[1],out[4]),out[2]+out[5],max(out[6],out[9]),max(out[7],out[10]),out[8]+out[11]))
