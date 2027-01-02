from machines import *
from PIL import ImageDraw,ImageFont
import glob
IT={'a':'/tmp/rt/t/assets/ad_astra/textures/item/','c':'/tmp/rt/t/assets/create/textures/item/','q':'/home/claude/quicreate/src/main/resources/assets/quicreate/textures/item/'}
BG=(139,139,139)
def flat(p): i=Image.open(p).convert('RGBA');s=min(i.size);return i.crop((0,0,s,s)).resize((64,64),0)
def solid(build,k=6):
    m=Mesh();build(m);i=render(m,0,{},45,30,(64,64),k=k*.55,ss=4,bg=(1,2,3),mid=(0,0,0)).convert('RGBA');a=np.array(i);d=np.abs(a[...,:3].astype(int)-[1,2,3]).sum(2)<8;a[d]=0;return Image.fromarray(a)
def cube(t,e=None): return solid(lambda m:m.box((-8,-8,-8),(8,8,8),t,ends=e),4.3)
def wheel(m): m.ring(-2,2,6.5,9,'o:brass',16);m.box((-7,-1,-1),(7,1,1),'o:brass');m.box((-1,-7,-1),(1,7,1),'o:brass');m.box((-2,-2,-4),(2,2,4),'o:shaft',ends='o:axis')
def pump(m): m.box((-5,-5,-5),(5,5,5),'c:industrial_iron_block');m.box((-4,-4,-8),(4,4,8),'o:copper');m.box((-6,-6,-3),(6,6,3),'o:brass')
I={'S':('Shaft',solid(lambda m:m.box((-2,-2,-9),(2,2,9),'o:shaft',ends='o:axis'),5)),'P':('Fluid Pipe',solid(lambda m:(m.box((-4,-4,-8),(4,4,8),'o:copper'),m.box((-5,-5,-8),(5,5,-6),'o:copper'),m.box((-5,-5,6),(5,5,8),'o:copper')),5)),
 'O':('Ostrum Plate',flat(IT['a']+'ostrum_plate.png')),'K':('Calorite Plate',flat(IT['a']+'calorite_plate.png')),'F':('Steel Rocket Propeller',flat(IT['a']+'fan.png')),'E':('Ostrum Engine',flat(IT['a']+'ostrum_engine.png')),'D':('Desh Engine',flat(IT['a']+'desh_engine.png')),
 'C':('Ancient Metal Circuit',flat(IT['q']+'ancient_metal_circuit.png')),'B':('Brass Casing',cube('c:brass_casing')),'V':('Vent',cube('a:vent')),'W':('Flywheel',solid(wheel,5)),'U':('Mechanical Pump',solid(pump,5))}
R={'A':['OOPKK','SFEF ','OOCKK'],'B':['BVVPO','SWKEC','BVVPO'],'C':['POPEO','SUUFK','OOOCK'],'D':['  D  ',' OPO ','DPWPD',' OPO ','  D  ']}
T={'A':('A  Turboshaft','Like a helicopter engine. A fan pulls air in, six burner cans heat it,','a hot turbine wheel turns the shaft, the rest leaves as thrust.'),
 'B':('B  Rocket on a wheel','A whole rocket motor turned round, blowing into one big turbine wheel.','The gas leaves through the slats. Gearbox and shaft in front.'),
 'C':('C  Turbopump','The pump that feeds a real rocket. A small burner on top spins the hot','wheel; two snail-shell pumps sit on the same shaft.'),
 'D':('D  Fire wheel','Four small rocket motors push the wheel round, like a big water wheel.','3 by 3 and one deep, not 3 long.')}
f=lambda s,b=True:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
H=900;W=Image.new('RGB',(1200,4*H),(47,50,58));d=ImageDraw.Draw(W)
from collections import Counter
for n,(k,fn) in enumerate(ALL.items()):
    y=n*H;m,s=fn();kw=dict(mid=(0,0,24),k=11.5) if k!='D' else dict(mid=(0,0,8),k=7.6)
    d.rectangle((0,y,1200,y+3),fill=(100,105,118));d.text((28,y+18),T[k][0],font=f(38),fill='white')
    d.text((30,y+70),T[k][1],font=f(23,False),fill=(205,208,216));d.text((30,y+100),T[k][2],font=f(23,False),fill=(205,208,216))
    for i,yaw in enumerate((-50,-128)): W.paste(render(m,.03,s,yaw,22,(590,400),**kw),(5+i*600,y+138))
    r=R[k];c=62 if len(r)==3 else 62;x0=40;y0=y+548+(0 if len(r)==5 else 50)
    for a,row in enumerate(r):
        for b,q in enumerate(row):
            if q==' ': continue
            X,Y=x0+b*c,y0+a*c;d.rectangle((X,Y,X+c-3,Y+c-3),fill=BG,outline=(55,55,55),width=2);W.paste(I[q][1].resize((54,54),0),(X+3,Y+3),I[q][1].resize((54,54),0))
    cnt=Counter(''.join(r).replace(' ',''));tx=x0+5*c+40
    d.text((tx,y+552),'Mechanical Crafters',font=f(24),fill='white')
    for a,(q,num) in enumerate(cnt.most_common()):
        cx,cy=tx+(a//5)*400,y+594+(a%5)*54;ic=I[q][1].resize((44,44),0);W.paste(ic,(cx,cy),ic);d.text((cx+56,cy+8),f'{num}  {I[q][0]}',font=f(23,False),fill=(225,227,233))
W.save('/mnt/user-data/outputs/rocket-turbine-mockups.png')
