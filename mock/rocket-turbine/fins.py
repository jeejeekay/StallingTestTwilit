from turbo import *
own('o:coldblade',[['f4fdff','bdeaff','6cc4ff'],['d8f6ff','8fd6ff','4a98f0'],['a0e4ff','6cc4ff','3f74d8'],['6cc4ff','4a98f0','35509a']])
own('o:incold',band(['f4fdff','bdeaff','7cc8ff','4a98f0','3a62b0','2c3c70'],4))
own('o:core',band(['ffd880','ffb048','f07a30','d85a28','b84424','8a3424'],4))
def body(m,bands=(19.6,26.6)):
    legs(m,(6,30));front(m,cut=(1,));turbine(m,28.5,34);m.tube(18.5,6.4,28.5,6.4,'k:hull',8)
    for z in bands: m.ring(z,z+1.2,6,7.1,'o:brass')
    inlet(m,y0=5.9)
def core(m,r=6,z0=34,z1=44.5): m.tube(z0,r,z1,r,'o:core',8,em=1,vlen=6)
def rods(m,x=6,t='o:copper',z0=34,z1=45):
    for a in(-x,x):
        for b in(-x,x): m.box((a-.6,b-.6,z0),(a+.6,b+.6,z1),t)
own('k:fin',plate('b55151','8f3e3e','733030','733030','411818'))
def F1():
    """red: square fins of calorite, zinc only at the socket"""
    m=Mesh();body(m);core(m)
    for i in range(4): z=35.2+i*2.4;m.box((-7.6,-7.6,z),(7.6,7.6,z+1),'k:fin',ends='k:fin')
    rods(m,6.4,'o:brass');heatplate(m,44.5,48);return m
def F2():
    """flared: round fins that grow, the outline of a rocket nozzle"""
    m=Mesh();body(m);m.tube(34,4.4,45,7,'o:core',8,em=1,vlen=6)
    for i,r in enumerate((5.8,6.5,7.2,7.9)): z=35.4+i*2.4;m.ring(z,z+1,3.6,r/1.0,'z:rib',side='z:fin')
    heatplate(m,45,48);return m
own('z:fin',plate(Z[5],Z[4],Z[3],Z[3],Z[1]))
def F3():
    """long: fins run along the hot core like the ribs of an engine"""
    m=Mesh();body(m);core(m,4.8,34,45)
    for i in range(16): m.box((-.45,4.2,35.4),(.45,7.5,44),'z:fin',rot=22.5*i)
    m.ring(34.4,35.6,4,7.7,'k:rib');m.ring(39.2,40.3,6.6,7.9,'o:brass');m.ring(43.8,45,4,7.7,'k:rib');heatplate(m,45,48);return m
def F4():
    """piped: the fuel runs in copper pipes along the casing and through the fins first, as in a real rocket, which cools it"""
    m=Mesh();body(m);core(m)
    for i in range(4): z=35.2+i*2.4;m.box((-7.2,-7.2,z),(7.2,7.2,z+1),'z:fin',ends='z:fin')
    for s in(-1,1):
        m.box((s*7.1-.9,-1,24),(s*7.1+.9,1,45),'o:copper');m.box((s*7.1-.9,-1,22.2),(s*7.1+.9,6.9,24.2),'o:copper');m.box((min(s*5,s*8),5,22.2),(max(s*5,s*8),6.9,24.2),'o:copper')
        for z in(30.2,): m.box((s*7.1-1.3,-1.5,z),(s*7.1+1.3,1.5,z+1.4),'o:brass')
    rods(m,5.8);heatplate(m,44.5,48);return m
FS={'3A':F1,'3B':F2,'3C':F3,'3D':F4}
COLD={'o:hotblade':'o:coldblade','o:core':'o:incold','o:inner':'o:incold','o:flame':'o:blue'}
def cold(m):
    m.q=[(q[0],q[1],COLD.get(q[2],q[2]),*q[3:]) for q in m.q];return m
NN={'3A':('3A  Red fins','Calorite fins, brass rods.'),'3B':('3B  Flared fins','Round fins that grow, like a rocket nozzle.'),'3C':('3C  Long fins','Ribs along the hot core.'),'3D':('3D  Piped','Fuel cools the fins first, as in a real rocket.')}
if __name__=='__main__':
    H=590;W=Image.new('RGB',(1300,4*H),(47,50,58));d=ImageDraw.Draw(W)
    for i,(k,v) in enumerate(FS.items()):
        y=i*H;d.rectangle((0,y,1300,y+3),fill=(100,105,118));a,b=NN[k];d.text((24,y+16),a,font=f(36),fill='white');d.text((420,y+24),b,font=f(24,False),fill=(205,208,216))
        W.paste(render(v(),.03,SP,-122,27,(640,500),k=11.8),(5,y+80));m=v();hooked(m);W.paste(render(m,.03,SP,-58,24,(640,500),k=9.6,mid=(0,3,24)),(652,y+80));print(k,len(v().q))
    W.save('/mnt/user-data/outputs/turboshaft-fins.png')
