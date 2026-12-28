"""python3 gen.py: model0.js (as it is) and 1 to 3, other lips on the same head"""
import sys,json,re,os,base64,io
sys.path.insert(0,'/home/claude/quicreate/tools/bosses'); sys.path.insert(1,'../rat'); import bestiary as B, model as MJ
def strip(m,names):
    m.root.kids=[k for k in m.root.kids if k.name not in names]
def v1(m):                                    # one broad lip above, one scoop below, small teeth inside of both
    strip(m,('mouth','lip')); r=m.root
    q=r.part('mouth'); q.box(-9,-3,-13,18,7,3,'dark').box(-7,-1.5,-13.6,14,5,2,'gullet')
    q=r.part('lipup'); q.box(-12,-3,-7,24,4,9,'pearl').part('lu_n',(0,-.4,-6.5),(-14,0,0)).box(-8.5,-2,-5,17,3,6,'pearl')
    for i in range(6): x=(i-2.5)*3.5; q.part(f'ut_{i}',(x,.6,-5.2+abs(i-2.5)*.5)).box(-1.1,0,-1.1,2.2,3,2.2,'ivory')
    q=r.part('lip'); q.box(-11,0,-13,22,3,14,'pearl').box(-9,-.9,-11.5,18,2,12,'gullet').part('ll_n',(0,1,-12.5),(12,0,0)).box(-8,-1,-4,16,3,5,'pearl')
    for i in range(5): x=(i-2)*3.5; q.part(f'lt_{i}',(x,.2,-11.6+abs(i-2)*.5)).box(-1.1,-3,-1.1,2.2,3,2.2,'ivory')
def v2(m):                                    # a beak of a lip above, and below it two that open to the sides
    strip(m,('mouth','lip')); r=m.root
    q=r.part('mouth'); q.box(-9,-3,-13,18,8,3,'dark').box(-6.5,-1.5,-13.6,13,6,2,'gullet')
    q=r.part('lipup'); q.box(-12,-3,-6,24,4,8,'pearl').box(-8,-2.6,-10,16,4,5,'pearl').box(-4,-2.2,-13,8,4,4,'pearl')
    for s,n in B.SIDES:
        q=r.part(f'flap_{n}'); x=lambda a,w:(a if s>0 else -a-w)          # its hinge is on the outside; from there it reaches in to the middle
        q.box(x(-10,10.5) if s>0 else -.5,-1.5,-9,10,5,11,'pearl').box(-9 if s>0 else 0,-1.9,-7.6,9,2,9,'gullet').part(f'fl_n{n}',(-s*4.6,.8,-8.6),(0,s*16,0)).box(-4.4,-2,-4,8.8,4,5,'pearl')
        for i in range(3): q.part(f'ft_{n}{i}',(-s*9.3,-.6,-7.5+i*3.4),(0,0,-s*16)).box(-1.6 if s>0 else -.6,-1,-1,2.2,2,2,'ivory')
def v3(m):                                    # all round: six lips, and when it opens they fold back like a flower
    strip(m,('mouth','lip')); r=m.root
    q=r.part('mouth'); q.part('mo_a').box(-6,-3.5,-13,12,10,3,'dark'); q.part('mo_b',rot=(0,0,45)).box(-3.5,-3.5,-13.3,8,8,3,'gullet'); q.part('mo_c',rot=(0,0,20)).box(-4,-4,-13.8,8,8,2,'dark')
    q=r.part('petal'); q.box(-4.6,-1.6,-7,9.2,3,8,'pearl').box(-3.6,.8,-6.4,7.2,1.2,7,'gullet').part('pe_n',(0,0,-6.6),(10,0,0)).box(-3,-1.3,-4,6,2.6,5,'pearl')
    q.part('pe_t',(0,1.4,-3)).box(-1.1,0,-1.1,2.2,2.6,2.2,'ivory')
def save(k,f):
    m=B.cratershear(); f and f(m); m.pack(); t,g=m.paint(); d=f'/tmp/shear{k}'; os.makedirs(d,exist_ok=True); open(d+'/XGeometry.java','w').write(m.java('x','XGeometry'))
    def b(i): o=io.BytesIO(); i.save(o,'PNG'); return 'data:image/png;base64,'+base64.b64encode(o.getvalue()).decode()
    open(f'model{k}.js','w').write('window.MODEL='+json.dumps(dict(m=MJ.parse(open(d+'/XGeometry.java').read()),t=b(t),g=b(g)),separators=(',',':'))+';')
if __name__=='__main__':
    for k,f in enumerate((None,v1,v2,v3)): save(k,f)
