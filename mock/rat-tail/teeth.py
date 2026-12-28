import sys,json,os,base64,io,re
sys.path.insert(0,'/home/claude/quicreate/tools/bosses'); import make_models as K, model as MJ
def seg(q,name,z,rx,w,d,l): p=q.part(name,(0,0,z),(rx,0,0)); p.box(-w/2,-d/2,-l,w,d,l+1.2,'catalyst'); return p
def t1(q): q.box(-2.2,-1.7,-6,4.4,3.4,7,'catalyst'); a=seg(q,'t1a',-6,16,3.8,3,5); b=seg(a,'t1b',-5,20,3,2.4,4.5); seg(b,'t1c',-4.5,20,1.7,1.5,2.8)
def t2(q): q.box(-2.2,-1.8,-6,4.4,3.6,7,'catalyst'); a=seg(q,'t2a',-6,14,3.8,3.2,6); b=seg(a,'t2b',-6,18,3.2,2.8,6); c=seg(b,'t2c',-6,20,2.4,2,5); seg(c,'t2d',-5,20,1.3,1.2,3)
def t3(q): q.box(-2.9,-2.3,-6,5.8,4.6,7,'catalyst'); a=seg(q,'t3a',-6,26,4.8,3.8,5); b=seg(a,'t3b',-5,30,3.4,2.8,4.5); seg(b,'t3c',-4.5,26,1.8,1.6,3)
def save(k,f):
    m=K.rat_king()
    if f:
        q=[x for x in m.root.kids if x.name=='incisor'][0]; m.root.kids.remove(q); f(m.root.part('incisor'))
        j=[x for x in m.root.kids if x.name=='jaw'][0]
    m.pack(); t,g=m.paint(); d=f'/tmp/ratm{k}'; os.makedirs(d,exist_ok=True); open(d+'/XGeometry.java','w').write(m.java('x','XGeometry'))
    def b(i): o=io.BytesIO(); i.save(o,'PNG'); return 'data:image/png;base64,'+base64.b64encode(o.getvalue()).decode()
    open(f'modelT{k}.js','w').write('window.MODEL='+json.dumps(dict(m=MJ.parse(open(d+'/XGeometry.java').read()),t=b(t),g=b(g)),separators=(',',':'))+';')
for k,f in enumerate((None,t1,t2,t3)): save(k,f)
