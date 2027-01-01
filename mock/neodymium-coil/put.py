import sys;sys.path.insert(0,'/tmp/coil')
import v,r,numpy as np
im,T,F=v.VAR[sys.argv[1]];A='/home/claude/quicreate/src/main/resources/assets/quicreate/'
src=open(r.OBJ,newline='').read();nl='\r\n' if '\r\n' in src else '\n'
ids={};vt=[];out=[];n=0;done=False
key=lambda t:'vt %.6f %.6f'%tuple(t)
for t in T:
    if key(t) not in ids: ids[key(t)]=len(vt)+1;vt.append(key(t))
for l in src.split(nl):
    if l.startswith('vt '):
        if not done: out+=vt;done=True
        continue
    if l.startswith('f '):
        g=F[n][1];n+=1;q=[]
        for a,(vi,ti) in zip(l.split()[1:],g):
            b=a.split('/');assert int(b[0])-1==vi;b[1]=str(ids[key(T[ti])]);q.append('/'.join(b))
        l='f '+' '.join(q)
    out.append(l)
assert n==len(F);open(r.OBJ,'w',newline='').write(nl.join(out));im.save(A+'textures/block/neodymium_generator_coil.png',optimize=True)
_,r.T,r.F=r.load();a=r.render(im,25,12,500);r.T,r.F=T,F;b=r.render(im,25,12,500);d=np.abs(np.array(a).astype(int)-np.array(b)).max(2);print('different pixels',(d>20).sum())
