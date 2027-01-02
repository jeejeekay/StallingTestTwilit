import cal
from cal import *
NA='/tmp/rt/na/assets/create_new_age/textures/block/'
def load(k,p): eng._t[k]=np.array(Image.open(p).convert('RGBA')).astype(float)
load('n:plate',NA+'encased_heat_pipe_top.png');load('n:hp',NA+'heat_pipe.png');load('n:pipes','/tmp/rt/t/assets/create/textures/block/pipes.png')
sub('n:mouth','n:pipes',22,22,10,10);sub('n:pbody','n:pipes',0,0,8,16);sub('n:prim','n:pipes',2,22,10,10)
sub('n:hside','n:hp',0,0,8,8);sub('n:hend','n:hp',8,0,8,8)
Z=['4b5448','5f6651','80816a','9c9a85','a9b79f','b6d6bd']
own('z:rib',plate(Z[5],Z[4],Z[3],Z[2],Z[1]));own('z:dark',band([Z[1],Z[0]],4))
own('z:coil',band(['ffb060','f07a38','d85a28','a84420'],4))
RED,TOP,DRK='q:machine_side','q:machine_top','q:machine_bottom'
def face(m,a,b,t,tex_ends,g=''):
    """a box whose sides each show one whole face of the block"""
    k=len(m.q);m.box(a,b,t,g,ends=tex_ends)
    for i in range(k,len(m.q)):
        q=m.q[i];u=q[1];m.q[i]=(q[0],u/np.maximum(u.max(0),1)*16,*q[2:])
def inlet(m,z=24,y0=5,r=5):
    """where the copper pipe docks: a square copper collar with the pipe's own mouth, bolted down"""
    m.box((-r-1,y0,z-r-1),(r+1,y0+1.2,z+r+1),'k:rib');m.box((-4,y0+1.2,z-4),(4,7,z+4),'n:pbody')
    m.box((-5,6.6,z-5),(5,8,z+5),'n:prim',skip='u');m.quad([(-5,8,z+5),(5,8,z+5),(5,8,z-5),(-5,8,z-5)],[(0,10),(10,10),(10,0),(0,0)],'n:mouth')
    for x in(-r-.4,r-.6):
        for w in(z-r-.4,z+r-.6): m.box((x,y0+1.2,w),(x+1,y0+1.9,w+1),'o:brass')
def heatplate(m,z0=44,z1=48,r=8):
    """the back: New Age's socket for heat pipes"""
    m.box((-r,-r,z0),(r,r,z1),'z:rib',ends='n:plate')
def hooked(m):
    m.box((-2,-2,-14),(2,2,0),'o:shaft','r',ends='o:axis')
    m.box((-4,9.6,20),(4,22,28),'n:pbody');m.box((-5,8.02,19),(5,9.6,29),'n:prim')
    m.box((-4,-4,48),(4,4,62),'n:hside',ends='n:hend')
def front(m,cut=(0,1,2),fan=True,zc=17):
    shaft(m,0,36)
    if fan:
        m.ring(1.5,5,6.6,7.8,'o:brass');m.tube(.6,1.4,3,2.6,'o:brass',8,'r');m.blades(3.9,2.4,6.5,10,'o:blade','r',3.4,48)
        for a in(45,135,225,315): m.box((-.5,0,5.2),(.5,7,6),'o:dark',rot=a)
    m.tube(5,7.5,zc,5.6,'k:hull',8,gaps=cut);m.tube(5,7.2,zc,5.3,'o:dark',8,inner=True)
    for z,r in((7.6,6.8),(10.8,6.3),(14,5.8)): m.tube(z-1,2.9,z+1,2.9,'o:dark',8,'r');m.blades(z,2.6,r,12,'o:blade','r',2.1,38)
    m.ring(zc-.5,zc+1.5,3,6.6,'o:brass')
def cans(m,z0=18.5,z1=29):
    for i in range(6):
        a=math.radians(60*i+30);x,y=4.3*math.cos(a),4.3*math.sin(a)
        m.tube(z0,1.3,z0+2,2.1,'o:steel',6,at=(x,y));m.tube(z0+2,2.1,z1-2.5,2.1,'o:steel',6,at=(x,y));m.tube(z1-2.5,2.1,z1,1.5,'o:bell',6,at=(x,y))
def turbine(m,z0=29,z1=35.5,bars=8):
    m.ring(z0,z0+1.2,2.6,7,'k:rib');m.ring(z1-1.2,z1,4,7,'k:rib')
    for i in range(bars): m.box((-.5,6,z0+1.2),(.5,6.9,z1-1.2),'k:hull',rot=360/bars*i)
    c=(z0+z1)/2;m.blades(c,2.4,5.9,10,'o:hotblade','r',3.6,-45,em=1);m.tube(z0+1,2.6,z1-1,2.6,'o:hotblade',8,'r',em=1,vlen=3)
def V1():
    """Open: the exhaust widens into a zinc heat block, glowing slits round it"""
    m=Mesh();legs(m,(6,33));front(m);cans(m);turbine(m);inlet(m)
    m.tube(35.5,6.2,38,4.6,'o:bell',8,v0=3);m.tube(38,4.6,40.5,6.2,'o:bell',8,v0=0,vlen=5);m.tube(39,4,43.2,5.6,'o:flame',8,em=1,vlen=4)
    for i in range(8): m.box((-.6,5.6,40),(.6,6.9,43.2),'k:rib',rot=45*i)
    heatplate(m,43,48);return m
def V2():
    """Framed: his calorite machine block at both ends, rails between, the engine open inside"""
    m=Mesh();legs(m,(6,42))
    face(m,(-8,-6,0),(8,8,11),RED,DRK)
    m.ring(-.01,1,2.2,4.4,'o:brass');shaft(m,-.02,36)
    for s in(-1,1): m.box((8*s-(0 if s>0 else .0),-1,3.5),(8*s+.01*s,3,7.5),'o:brass') if 0 else None
    for x in(-7.6,6.2):
        for y in(-5.6,6.2): m.box((x,y,11),(x+1.4,y+1.4,38),'o:dark')
    m.ring(11,12.5,3,6.4,'o:brass')
    for z,r in((14,5.8),(17,5.4)): m.tube(z-1.2,2.9,z+1.2,2.9,'o:dark',8,'r');m.blades(z,2.6,r,12,'o:blade','r',2.1,38)
    m.ring(18.5,19.7,2.8,6,'k:rib');cans(m,19.7,29);turbine(m,29,36);inlet(m)
    m.tube(36,5.6,38,6,'o:bell',8);face(m,(-8,-6,38),(8,8,45),RED,DRK);m.box((-7,-6,45),(7,8,48),'z:rib',ends='n:plate');return m
def V3():
    """Finned: closed casing with windows, a stack of cooling fins, heat sockets"""
    m=Mesh();legs(m,(6,30));front(m,cut=(1,));turbine(m,28.5,34)
    m.tube(18.5,6.4,28.5,6.4,'k:hull',8);
    for z in(19.6,26.6): m.ring(z,z+1.2,6,7.1,'o:brass')
    inlet(m,y0=5.9)
    m.tube(34,4.6,44.5,4.6,'o:inner',8,em=1,vlen=4)
    for i in range(5): z=34.8+i*2;r=7.6;m.box((-r,-r,z),(r,r,z+1),'z:rib',ends='z:dark')
    for x in(-6.5,5.5):
        for y in(-6.5,5.5): m.box((x,y,34),(x+1,y+1,45),'o:copper')
    heatplate(m,44.5,48);return m
def V4():
    """Rocket: the bell and its flame stay, blowing into a cage of glowing coils"""
    m=Mesh();legs(m,(6,30,45));front(m);cans(m,18.5,27.5);turbine(m,27.5,33)
    inlet(m);m.tube(33,5.6,35,3.2,'o:bell',8,v0=4);m.tube(35,3.2,39,5.8,'o:bell',8,v0=0,vlen=6);m.tube(33,5,35,2.9,'o:inner',8,inner=True,em=1);m.tube(35,2.9,39,5.5,'o:inner',8,inner=True,em=1)
    flame(m,36,2.9,9,'o:flame')
    for z in(39.6,41.8,44): m.ring(z,z+1.1,6,7.1,'z:coil',em=1)
    for i in range(4): a=45+90*i;m.box((6.9,-.7,38.6),(8,.7,45.4),'o:steel',rot=a)
    heatplate(m,45.4,48);return m
VS={'1':V1,'2':V2,'3':V3,'4':V4}
SP={'r':(2*math.pi*128/60,0,(0,0))}
NM={'1':('1  Open','Exhaust widens into the heat block.'),'2':('2  Framed','Your machine block at both ends.'),'3':('3  Finned','Closed casing, hot core between cooling fins.'),'4':('4  Rocket','Keeps the nozzle; its flame heats the coils.')}
f=lambda s,b=True:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
if __name__=='__main__':
    H=590;W=Image.new('RGB',(1300,4*H),(47,50,58));d=ImageDraw.Draw(W)
    for i,(k,v) in enumerate(VS.items()):
        y=i*H;d.rectangle((0,y,1300,y+3),fill=(100,105,118));a,b=NM[k];d.text((24,y+16),a,font=f(36),fill='white');d.text((270,y+24),b,font=f(24,False),fill=(205,208,216))
        W.paste(render(v(),.03,SP,-128,30,(640,500),k=11.8,mid=(0,0,24)),(5,y+80))
        m=v();hooked(m);W.paste(render(m,.03,SP,-48,24,(640,500),k=9.6,mid=(0,3,24)),(652,y+80))
        print(k,len(v().q))
    W.save('/mnt/user-data/outputs/turboshaft-versions.png')
