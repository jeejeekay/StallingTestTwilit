from turbo import *
import random
V='/tmp/rt/cu/assets/createutilities/textures/block/'
for k,p in dict(casing='void_casing',steel='void_steel_block',mcas='void_motor_casing',top='void_tank_top',bside='void_battery/void_battery_sides',slots='void_slots',motor='void_motor').items():
    import glob
    ff_=glob.glob(V+p+'.png')+glob.glob(V+'*/'+p+'.png');load("v:"+k,ff_[0])
sub('v:f1','v:slots',0,0,4,4);sub('v:f2','v:slots',4,0,4,4);sub('v:edge','v:slots',0,4,8,1)
TEAL=['001a14','04342c','0c4a40','126255','268574','3aa08e','3fd4b4'];PUR=['3c2468','553a8c','7350b4','9470d8','b690f4','d4a4f4']
own('v:teal',plate(TEAL[5],TEAL[4],TEAL[3],TEAL[3],TEAL[1]));own('v:pur',plate(PUR[4],PUR[3],PUR[2],PUR[2],PUR[0]));own('v:dark',plate('2a2838','1a1828','151424','12111f','07060f'))
own('h:cold',plate('9c5038','84402c','743626','6a3020','4a2016'));own('h:hot',plate('ffd0a0','ff9a70','f07048','e05c34','a84022'));own('h:zinc',plate(Z[5],Z[4],Z[3],Z[2],Z[1]))
def stars(t):
    """the void, as in Create Utilities' blocks: layers of drifting stars"""
    a=np.zeros((32,32,4));a[...,:3]=(5,8,20);a[...,3]=255;R=random.Random(4)
    for i in range(170):
        x,y,s=R.random()*32,R.random()*32,R.choice((1,2,4));c=R.choice(((60,200,180),(130,90,210),(40,110,140),(200,220,240),(30,70,100)))
        a[int(y+t*s*1.6)%32,int(x+t*s*.8)%32,:3]=c
    eng._t['v:void']=a
def slots(m,z,y=2.5):
    """two slots for the frequency and one for whose it is, as on every void block"""
    for x0,y0,t in((-4.5,y-2,'v:f2'),(.5,y-2,'v:f2'),(-2,y-7,'v:f1')): m.box((x0,y0,z-.5),(x0+4,y0+4,z+.5),'v:edge',ends=t,skip='n')
def sock(m,z,r=4):
    """New Age's pipe end, towards -z"""
    m.box((-r,-r,z),(r,r,z+2.5),'h:zinc',ends='n:hend')
def P1(t,hot=True):
    """cube: sister of the void battery, a heat pipe's band round the middle"""
    m=Mesh();face(m,(-8,-8,-7.5),(8,8,7.5),'v:top','v:top');m.box((-8,-8,7.5),(8,8,8),'v:teal',ends='v:casing');m.box((-8.0,-8.0,-8),(8.0,8.0,-7.5),'v:teal',ends='v:top')
    h='h:hot' if hot else 'h:cold'
    for a,b in(((-8.5,-2.5,-6),(8.5,2.5,5)),((-2.5,-8.5,-6),(2.5,8.5,5))):
        m.box(a,b,'h:zinc')
    for a,b in(((-8.9,-1.3,-5),(8.9,1.3,4)),((-1.3,-8.9,-5),(1.3,8.9,4))): m.box(a,b,h,em=hot)
    sock(m,-9.5);slots(m,8.2);return m
def P2(t,hot=True):
    """pump: a heat pipe that runs into a hole in space, held by a void steel ring"""
    m=Mesh();h='h:hot' if hot else 'h:cold'
    m.box((-4,-4,-8),(4,4,1),'n:hside',ends='n:hend');
    m.ring(1,5,5.8,8,'v:teal');m.disc(1.6,0,5.9,'v:void',8,back=True,em=1);m.disc(4.4,0,5.9,'v:void',8,em=1)
    for a in range(0,360,90): m.box((-1,7.2,.6),(1,8.3,5.4),'v:pur',rot=a+45)
    for z in(-4.6,-1.4): m.ring(z,z+1.6,4,5.6,h,em=hot)
    m.box((-7,-8,-3),(7,-6,8),'v:teal');m.box((-7,-6,5.6),(7,-1.6,7.4),'v:dark')
    for x0,tt in((-6.5,'v:f2'),(-2,'v:f1'),(2.5,'v:f2')): m.box((x0,-5.8,7),(x0+4,-1.8,8),'v:edge',ends=tt)
    return m
def P3(t,hot=True):
    """heart: open frame, a hot core afloat in the void, two rings that turn about it"""
    m=Mesh();h='h:hot' if hot else 'h:cold'
    for x in(-8,5.5):
        for y in(-8,5.5): m.box((x,y,-8),(x+2.5,y+2.5,8),'v:teal')
    for z in(-8,5.5):
        for y in(-8,5.5): m.box((-5.5,y,z),(5.5,y+2.5,z+2.5),'v:teal')
        for x in(-8,5.5): m.box((x,-5.5,z),(x+2.5,5.5,z+2.5),'v:teal')
    m.box((-5.5,-7.4,-5.5),(5.5,-6.6,5.5),'v:void',em=1)
    m.box((-5.5,-5.5,5.8),(5.5,5.5,7.5),'v:dark',ends='v:mcas');m.box((-4,-4,-8),(4,4,-3.8),'n:hside',ends='n:hend')
    m.box((-3,-3,-3),(3,3,3),h,em=hot);R=Mesh();R.ring(-.6,.6,5,6,'v:pur')
    for k,(ax,sp) in enumerate((('y',1.7),('x',-1.3))):
        a=t*sp+k;c,s=math.cos(a),math.sin(a)
        for v,uv,tt,g,em,tw in R.q:
            w=v.copy();x,y,z=v.T
            if ax=='y': w[:,0]=x*c+z*s;w[:,2]=-x*s+z*c
            else: w[:,1]=y*c-z*s;w[:,2]=y*s+z*c
            m.quad(w*(1 if k==0 else .84),uv,tt,g,0,tw)
    slots(m,7.8);return m
def P4(t,hot=True):
    """dish: half a block deep, coils that glow round a hole in space; sits at the end of a pipe like a plate"""
    m=Mesh();h='h:hot' if hot else 'h:cold'
    m.box((-4,-4,-8),(4,4,-4),'n:hside',ends='n:hend');m.box((-8,-8,-4),(8,8,0),'v:teal',ends='v:casing')
    m.ring(0,2.5,6.3,7.8,h,em=hot);m.ring(0,1.6,4.6,5.8,'h:zinc');m.disc(.6,0,4.7,'v:void',8,em=1)
    for a in range(0,360,90): m.box((-1.2,4.6,0),(1.2,7.9,3.2),'v:teal',rot=a)
    for x0,y0,tt in((-7.9,3.9,'v:f2'),(3.9,3.9,'v:f2'),(3.9,-7.9,'v:f1')): m.box((x0,y0,-.2),(x0+4,y0+4,3.4),'v:edge',ends=tt)
    return m
PS={'1':P1,'2':P2,'3':P3,'4':P4}
NP={'1':('1  Cube','Sister of the Void Battery, with a hot band round it.'),'2':('2  Portal','A heat pipe that runs into a hole in space.'),'3':('3  Heart','Open frame, hot core, two rings that turn about it.'),'4':('4  Dish','Half a block deep, hot coil round a hole in space.')}
import sys;sys.path.insert(0,'/home/claude/quicreate/tools/turbine')
import make_turbine as MT
MT.MAT.update({'v:teal':['01211a','07382f','0c4a40','176052','268574','3aa08e'],'v:pur':PUR,'v:dark':['07060f','0d0c18','151424','1c1a2c','2a2838','343246'],'h:zinc':MT.ZINC,'h:hot':['a84022','d0502c','ec6a40','ff8a5c','ffb488','ffd8b0'],'h:cold':['3a1a12','4a2016','5c281a','743626','8a4630','9c5038']})
def whole(m):
    for i,q in enumerate(m.q):
        if q[2] not in MT.MAT or q[2] in('red',): continue
        u=q[1];lo=u.min(0);d=np.maximum(u.max(0)-lo,.5);w,h=max(1,round(d[0])),max(1,round(d[1]));n=f'{q[2]}|{w}|{h}'
        if n not in eng._t: a=MT.panel(w,h,q[2]);eng._t[n]=np.dstack([a,np.full(a.shape[:2],255.)])
        m.q[i]=(q[0],(u-lo)/d*[w-.01,h-.01],n,*q[3:])
    return m
def piped(m): m.box((-4,-4,-22),(4,4,-8.01),'n:hside',ends='n:hend');return m
if __name__=='__main__':
    H=450;W=Image.new('RGB',(1300,4*H+290),(47,50,58));d=ImageDraw.Draw(W);stars(.3)
    for i,(k,v) in enumerate(PS.items()):
        y=i*H;d.rectangle((0,y,1300,y+3),fill=(100,105,118));d.text((24,y+14),NP[k][0],font=f(34),fill='white');d.text((330,y+22),NP[k][1],font=f(23,False),fill=(205,208,216))
        for j,(yaw,hot,pp,kk) in enumerate(((-32,True,0,13.5),(-132,True,1,10.5),(-58,False,0,13.5))):
            m=whole(v(.6,hot));m=piped(m) if pp else m;W.paste(render(m,.0,{},yaw,28,(425,330),k=kk,mid=(0,0,-6 if pp else 0)),(5+j*432,y+92))
        for x,s in((20,'Hot, frequency side'),(450,'On a heat pipe'),(885,'Cold')): d.text((x,y+66),s,font=f(18,False),fill=(160,165,176))
    y=4*H;d.rectangle((0,y,1300,y+3),fill=(100,105,118));d.text((24,y+14),'Recipe, like the other void machines',font=f(28),fill='white')
    import glob
    def flat(p): a=Image.open(p).convert('RGBA');s=min(a.size);return a.crop((0,0,s,s)).resize((60,60),0)
    def icon(m): a=np.array(render(whole(m),0,{},45,30,(60,60),k=2.3,ss=4,bg=(1,2,3),mid=(0,0,0)).convert('RGBA'));a[np.abs(a[...,:3].astype(int)-[1,2,3]).sum(2)<8]=0;return Image.fromarray(a)
    hp=Mesh();hp.box((-4,-4,-4),(4,4,8),'n:hside',ends='n:hend');hp.box((-5,-5,-8),(5,5,-4),'o:dark')
    ca=Mesh();face(ca,(-8,-8,-8),(8,8,8),'v:casing','v:casing')
    for n,(ic,nm) in enumerate(((flat(glob.glob('/tmp/rt/cu/assets/createutilities/textures/item/graviton_tube.png')[0]),'Graviton Tube'),(icon(hp),'Heat Pump'),(icon(ca),'Void Casing'))):
        Y=y+62+n*70;d.rectangle((40,Y,108,Y+66),fill=(139,139,139),outline=(55,55,55),width=2);W.paste(ic,(44,Y+3),ic);d.text((130,Y+20),nm,font=f(24,False),fill=(225,227,233))
    W.save('/mnt/user-data/outputs/void-heat-pump-mockups.png')
