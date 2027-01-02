from eng import *
def legs(m,zs,low=-8,hi=-5,w=7):
    for z in zs:
        m.box((-w,low,z-1.5),(w,low+2,z+1.5),'c:industrial_iron_block_top')
        for x in(-5,4): m.box((x,low+2,z-1),(x+1,hi,z+1),'o:dark')
def shaft(m,z0,z1,g='r'): m.box((-2,-2,z0),(2,2,z1),'o:shaft',g,ends='o:axis')
def port(m,z,y=6,t='o:copper'):   # where a Create pipe docks: the middle block's top
    m.box((-4,y,z-4),(4,y+1,z+4),'c:copper_underside');m.box((-3,y+1,z-3),(3,8,z+3),t,ends=t)
def flame(m,z0,r,l,t,way=1,g='f'):
    m.tube(z0,r,z0+way*l*.45,r*.95,t,8,g,em=1,inner=way<0,vlen=3) if way>0 else m.tube(z0-l*.45,r*.95,z0,r,t,8,g,em=1,vlen=3)
    if way>0: m.tube(z0+l*.45,r*.95,z0+l,.15,t,8,g,em=1,v0=3,vlen=3)
def A(blue=False,cut=True):
    """Turboshaft: fan, three rows of compressor, cans round the shaft, turbine, nozzle"""
    m=Mesh();gap=(0,1,2) if cut else ()
    shaft(m,0,36);legs(m,(7,34))
    m.ring(3,6,6.6,7.6,'o:brass');m.tube(1.2,1.2,3.5,2.6,'o:brass',8,'r');m.blades(4.6,2.4,6.5,10,'o:blade','r',3.4,48)
    for a in(45,135,225,315): m.box((-.5,0,6.1),(.5,7,6.9),'o:dark',rot=a)
    # compressor: narrows, cut open on one side so that the rows show
    m.tube(6,7.4,18,5.6,'o:hull',8,gaps=gap);m.tube(6,7.1,18,5.3,'o:dark',8,inner=True)
    for z,r in((8.6,6.7),(11.6,6.2),(14.6,5.8)): m.tube(z-1,2.9,z+1,2.9,'o:dark',8,'r');m.blades(z,2.6,r,12,'o:blade','r',2,38)
    m.ring(17.5,19.5,3,6.6,'o:brass')
    # six cans
    for i in range(6):
        a=math.radians(60*i+30);x,y=4.5*math.cos(a),4.5*math.sin(a)
        m.tube(19.5,1.3,21.5,2.1,'o:copper',6,at=(x,y));m.tube(21.5,2.1,27.5,2.1,'o:copper',6,at=(x,y));m.tube(27.5,2.1,30,1.5,'o:bell',6,at=(x,y))
    m.ring(23.2,24.4,6.4,7.3,'o:brass')                         # the fuel ring that feeds them
    port(m,24,7)
    # turbine: a cage, the hot wheel in it
    m.ring(30,31,2.6,6.8,'o:rib');m.ring(36,37.5,4.5,6.8,'o:rib')
    for i in range(8):
        m.box((-.5,6,31),(.5,6.8,36),'o:hull',rot=45*i)
    m.blades(33.5,2.4,5.9,14,'o:hotblade','r',3.4,-45,em=1);m.tube(31,2.6,36,2.6,'o:hotblade',8,'r',em=1,vlen=3)
    m.tube(37.5,6.4,42,4.6,'o:bell',8,v0=3);m.tube(42,4.6,47.5,5.8,'o:bell',8,v0=0,vlen=5)
    m.tube(37.5,6,42,4.3,'o:inner',8,inner=True,em=1);m.tube(42,4.3,47.5,5.5,'o:inner',8,inner=True,em=1);m.disc(47.5,5.5,5.8,'o:dark',8)
    flame(m,43,3.6,15,'o:blue' if blue else 'o:flame')
    return m,{'r':(2*math.pi,0,(0,0))}
def B(blue=False):
    """Rocket on a wheel: a real rocket motor turned round, blowing into one big turbine wheel; the exhaust leaves through slats"""
    m=Mesh();shaft(m,0,20);legs(m,(5,24,43))
    m.box((-7,-6,2),(7,7,10),'c:industrial_iron_block',ends='c:brass_casing');m.ring(1,2,2.2,4,'o:brass')       # gearbox
    for s in(-1,1): m.box((7*s-(0 if s>0 else .8),-2,4),(7*s+(.8 if s>0 else 0),3,8),'o:brass')
    # the wheel's drum: two hoops with slats between them, the wheel glows behind
    m.ring(10,12,2.3,7.6,'o:rib',side='o:dark');m.ring(20,22,5.9,7.6,'o:rib',side='o:dark')
    for i in range(16): m.box((-.45,6.1,12),(.45,7.5,20),'o:hull',rot=22.5*i+11.25)
    m.tube(13,2.6,19,3.4,'o:hotblade',8,'r',em=1,vlen=4);m.disc(19,0,3.4,'o:hotblade',8,'r',em=1)
    m.blades(14.4,2.5,6,14,'o:hotblade','r',3,40);m.blades(17.8,3,6,14,'o:hotblade','r',3.2,44,em=1)
    # rails that carry it all
    for x in(-7.4,6.2):
        for y in(-6,5): m.box((x,y,22),(x+1.2,y+1.2,46),'o:dark')
    # the motor, its bell towards the wheel
    m.tube(22.6,6,27,5.2,'o:bell',8,v0=0,vlen=3);m.tube(27,5.2,31,3.4,'o:bell',8,v0=3,vlen=3);m.tube(31,3.4,34,1.9,'o:bell',8,v0=6,vlen=3)
    m.tube(22.6,5.7,31,3.1,'o:inner',8,inner=True,em=1,vlen=5);m.ring(22.4,23,5.6,6.2,'o:rib')
    for z,r in((25,5.9),(28.4,4.8)): m.ring(z,z+.8,r-.9,r,'o:copper')                    # cooling coils
    m.tube(34,1.9,36,3.6,'o:hull',8);m.tube(36,3.6,41,3.6,'o:hull',8);m.disc(36,0,1,'o:dark');m.ring(40.4,42,0.1,4.4,'o:brass');m.tube(42,3.2,44.5,1.6,'o:brass',8);m.disc(44.5,0,1.6,'o:brass',8)
    m.tube(19.3,4.6,23,5.2,'o:blue' if blue else 'o:flame',8,'f',em=1,vlen=3)
    # pump beside it and its pipes
    m.pipe([(5.4,0,26),(5.4,0,39),(3,0,39)],'o:copper',1.6);m.pipe([(-5.4,0,26),(-5.4,0,39),(-3,0,39)],'o:copper',1.6)
    m.pipe([(0,5.6,24.5),(0,5.6,38.5)],'o:copper',1.6);port(m,38.5,6.2);m.box((-6.9,-6,45),(6.9,6.9,47.5),'c:industrial_iron_block',ends='c:industrial_iron_block')
    m.disc(47.55,0,3,'a:vent',8)
    return m,{'r':(2*math.pi,0,(0,0))}
def C_(blue=False):
    """Turbopump: a burner's gas turns a small hot turbine, two snail shells on the same shaft push the fuel; the rest of the gas leaves by a bell"""
    m=Mesh();shaft(m,0,40);legs(m,(7,22,37))
    def snail(z0,z1,t,side,hub):
        R=[5.2,5.6,6,6.4,6.9,7.4,7.9,5.0]
        for i in range(8):
            a,b=2*math.pi*(i+.5)/8,2*math.pi*(i+1.5)/8;r,q=R[i]*.98,R[(i+1)%8]*.98
            if i==6: q=7.9
            if i==7: r=5.0
            P=lambda r,w,z:(side*r*math.cos(w),r*math.sin(w),z)
            o=[P(r,a,z0),P(q,b,z0),P(q,b,z1),P(r,a,z1)];uv=[(0,0),(5,0),(5,z1-z0),(0,z1-z0)]
            m.quad(o if side>0 else o[::-1],uv if side>0 else uv[::-1],t)
            for z,f in((z0,-1),(z1,1)):
                c=[P(2.4,a,z),P(r,a,z),P(q,b,z),P(2.4,b,z)];w=[(0,4),(0,0),(5,0),(5,4)]
                if f*side<0: c,w=c[::-1],w[::-1]
                m.quad(c,w,t)
        m.box((side*7.6-1.9,-3,z0+.4),(side*7.6+1.9,8,z1-.4),t,ends=t)                     # the outlet, straight up
        m.ring(z1,z1+1,2.3,4,hub);m.ring(z0-1,z0,2.3,4,hub)
        for i in range(6): a=math.radians(60*i);m.box((3.2*math.cos(a)-.4,3.2*math.sin(a)-.4,z0-1.5),(3.2*math.cos(a)+.4,3.2*math.sin(a)+.4,z0-1),'o:rib')
    snail(4,11,'o:brass',1,'o:rib');snail(17,24,'o:copper',-1,'o:rib')
    for z in(12.5,14.2): m.ring(z,z+.9,2,3.3,'o:hull')
    m.tube(25,2.6,28.5,5.5,'o:hull',8);m.ring(28.5,29.7,2.4,7.2,'o:rib');m.ring(35,36.2,4,7.2,'o:rib')
    for i in range(8): m.box((-.5,6.2,29.7),(.5,7.1,35),'o:hull',rot=45*i+22.5)
    m.blades(32.3,2.4,6.1,14,'o:hotblade','r',4,-42,em=1);m.tube(29.7,2.7,35,2.7,'o:hotblade',8,'r',em=1,vlen=4)
    # the burner lies on top and blows down into it
    m.tube(13.5,1.9,15,2.7,'o:brass',8,at=(0,5.3));m.tube(15,2.7,24.5,2.7,'o:copper',8,at=(0,5.3));m.tube(24.5,2.7,28.6,1.7,'o:bell',8,at=(0,5.3))
    port(m,20,7.2)
    m.tube(36.2,6,40,3.4,'o:bell',8,v0=4);m.tube(40,3.4,47.5,6.6,'o:bell',8,v0=0,vlen=7);m.tube(36.2,5.6,40,3,'o:inner',8,inner=True,em=1);m.tube(40,3.1,47.5,6.3,'o:inner',8,inner=True,em=1);m.disc(47.5,6.3,6.6,'o:dark')
    flame(m,41.5,3,12,'o:blue' if blue else 'o:flame')
    return m,{'r':(2*math.pi,0,(0,0))}
def D(blue=False):
    """Fire wheel: four small rocket motors on the rim push it round, as Hero's ball did with steam; 3 by 3, one deep"""
    m=Mesh();g='r';shaft(m,0,16)
    m.ring(4,12,2.2,5,'o:brass',g=g);m.ring(5.5,10.5,16.5,18,'o:hull',12,g,side='o:dark')
    for i in range(4):
        m.box((-1.4,4,6.6),(1.4,17,9.4),'o:copper',g,rot=90*i)
        m.box((-.7,4,7.2),(.7,17,8.8),'o:dark',g,rot=90*i+45)
        a=math.radians(90*i);c,s=math.cos(a),math.sin(a)
        M=Mesh()                                                    # a motor lying along x at the top of the rim
        M.tube(-5,2.6,-4,3,'o:brass',8);M.tube(-4,3,2,3,'o:hull',8);M.tube(2,3,4,1.6,'o:hull',8);M.tube(4,1.6,9,3.4,'o:bell',8,vlen=6);M.tube(4,1.4,9,3.2,'o:inner',8,inner=True,em=1);M.disc(-5,0,2.6,'o:brass',8,back=True);M.disc(9,3.2,3.4,'o:dark',8);M.ring(-1.5,-.5,2.6,3.5,'o:rib')
        M.tube(5,1.3,10,2.2,'o:blue' if blue else 'o:flame',8,em=1,vlen=3);M.tube(10,2.2,18,.2,'o:blue' if blue else 'o:flame',8,em=1,v0=3,vlen=3)
        for v,uv,t,_,em,two in M.q:
            w=np.stack([v[:,2],v[:,1]+19.5,8-v[:,0]],1)            # along z -> along x
            x,y=w[:,0].copy(),w[:,1].copy();w[:,0]=x*c-y*s;w[:,1]=x*s+y*c
            m.quad(w,uv,t,g,em,two)
    m.box((-6,-6,13),(6,6,16),'c:industrial_iron_block',ends='c:copper_casing');m.ring(12,13,2.3,4,'o:rib')
    m.box((-4,-24,13),(-1,-5,16),'o:dark');m.box((1,-24,13),(4,-5,16),'o:dark');m.box((-9,-25,11),(9,-23,18),'c:industrial_iron_block_top')
    return m,{'r':(-2*math.pi,0,(0,0))}
ALL={'A':A,'B':B,'C':C_,'D':D}
if __name__=='__main__':
    W=Image.new('RGB',(1500,1900),(47,50,58))
    for i,(k,f) in enumerate(ALL.items()):
        m,s=f();print(k,len(m.q));kw=dict(mid=(0,0,24),k=13) if k!='D' else dict(mid=(0,0,8),k=8)
        W.paste(render(m,.03,s,-50,22,(740,460),**kw),(0,i*470));W.paste(render(m,.03,s,-128,22,(740,460),**kw),(750,i*470))
    W.save('/tmp/rt/look.png')
