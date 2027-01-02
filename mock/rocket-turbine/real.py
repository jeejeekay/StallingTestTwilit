import sys;sys.path[:0]=['/home/claude/quicreate/tools/turbine','/tmp/rt']
import make_turbine as M
import eng; from eng import *
from PIL import ImageDraw,ImageFont
NA='/tmp/rt/na/assets/create_new_age/textures/block/'
import splash
def scene(cage=('red',)*4,heat='fuel',t=.4,body=None,back=None):
    """the real model as the renderer's quads"""
    m=M.turbine(cage);H={'fuel':M.FUEL,'cryo':M.CRYO,'off':M.OFF}[heat];img,at=M.atlas(m,False);g,ga=M.atlas(m,True,H,32)
    eng._t['A']=img.astype(float);eng._t['G']=g.astype(float)
    for k,p in(('create:block/pipes',C+'pipes.png'),('create_new_age:block/encased_heat_pipe_top',NA+'encased_heat_pipe_top.png'),('create:block/axis',C+'axis.png'),('create:block/axis_top',C+'axis_top.png')): eng._t[k]=np.array(Image.open(p).convert('RGBA')).astype(float)
    o=Mesh()
    for q in m.q:
        f=q[3] in M.FOREIGN;gl=q[3] in M.GLOWS;n='G' if gl else M.FOREIGN[q[3]][0] if f else 'A';s=eng._t[n].shape[0]
        uv=[(a*s,b*s) for a,b in M.uvs(q,ga if gl else at,32 if gl else 128)]
        o.quad(q[0][::-1],uv[::-1],n,'r' if q[4] in('rotor','wheel') else '',gl and heat!='off')
    if heat!='off': splash.fire(o,t,heat=='cryo',reach=10)
    return o
SP={'r':(2*math.pi*64/60,0,(0,0))}
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30)
    R=[('Plain calorite',('red',)*4),('Sooty towards the flame',('red','red','soot','soot')),('Dark steel cage',('dark',)*4)]
    W=Image.new('RGB',(1300,1740),(47,50,58));d=ImageDraw.Draw(W)
    for i,(n,c) in enumerate(R):
        d.text((24,i*580+14),n,font=f,fill='white')
        for j,y in enumerate((-118,-62)): W.paste(render(scene(c),.03,SP,y,22,(645,520),k=11.2),(5+j*645,i*580+55))
    W.save('/mnt/user-data/outputs/turbine-5c-cage.png')
