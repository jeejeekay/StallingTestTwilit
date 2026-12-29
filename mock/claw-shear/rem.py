import sys,math; sys.path.insert(0,'/tmp/sat')
from PIL import Image,ImageDraw
from draw import f
P=dict(O='141c29',o='243045',S='394a64',M='455875',L='657a96',H='92a5ba',W='cfdae4',t='a28f74',y='d2c2a3',z='f6efdb',g='241f27',k='3a353d',n='534e56',m='77727a',w='a5a1a8',e='c9562a',f='f29a34',h='ffeca0',
 A='1c212b',a='363c48',B='4e5663',b='6c7581',C='8e979f',c='b4babe',D='dfe3e5',i='0d4a68',j='1c93b0',q='3cc4d4',Q='97f0eb',v='cffbf6',V='ffffff',p='d9cbe8',r='a99bc6',R='6f6190')
def im(s):
    m=Image.new('RGBA',(16,16)); rows=s.strip('\n').split('\n'); assert len(rows)==16,len(rows)
    for y,l in enumerate(rows):
        if len(l)!=16: print('len',y,len(l),l)
        for x,ch in enumerate(l[:16]):
            if ch!='.': u=P[ch]; m.putpixel((x,y),(int(u[:2],16),int(u[2:4],16),int(u[4:],16),255))
    return m
R1="""
....OOO...OO....
...OHLMO..OLO...
..OHLMO....OMO..
..OLLMO...OLMO..
.OHLMMzO.zOMMSO.
.OLLMMyO.yOMMSO.
.OLHMMSOOOMMSSO.
.OLMMMMSOMMMSSO.
..OSMHMMOMHMSO..
...OOOOOOOOOO...
....gnwmnnkg....
.....gkkkkg.....
....gnwmnnkg....
...gnwmmnnkkg...
..gnwmmnnnkkkg..
..ggefhhhhfegg..
"""
R2="""
.....OO..OO.....
...OOHO..OLOO...
..OHLO....OMMO..
.OHLO.gggg.OMSO.
.OLMOgwwmngOMSO.
.OLMzgwmnnkzMSO.
.OLMOgmmnnkOMSO.
.OLMygmnnkkySSO.
.OSMOggggggOMSO.
..OSMOnmnkOMSO..
...OOgkkkkgOO...
....gnwmnnkg....
.....gggggg.....
...ggnwmnnkgg...
..gnwmmnnnkkkg..
..ggefhhhhfegg..
"""
R3="""
.....gggggg.....
....gwwmnnkg....
...gwwmmnnkkg...
..kgmmmnnnkkgk..
.k..gnnnnkkg..k.
.k...gggggg...k.
.kkggnwmnnkggkk.
...OOOOOOOOOO...
..OHLMMOOMMMSO..
.OHLHMMOOMMHMSO.
.OLLMMzffzMMMSO.
.OLMMOfhhfOMMSO.
.OLMMyfhhfyMSSO.
.OLMMOefheOMSSO.
..OMMzO..OzMSO..
...OOO....OOO...
"""
R4="""
........OOOOO...
.......OWHLLMO..
......OHLLMMO...
.....OHLLMMO....
.....OLHMMz..OO.
....OHLMMOy.OLMO
....OLMMMMzOyLMO
..ggOLMHMMMOLMSO
.gwngOMMMMMMMMSO
gwmnkgOMMMHMMSO.
gmmnnkgOSMMMSO..
gfnnnkkgOOOOO...
.hfnnkkg........
.fhfnkg.........
..fhfg..........
...ff...........
"""
import random
def shear(cx,cy,ro,wid,a0,a1,step,tooth,seed,gum=.0,ink=True):
    """Outer edge rock, then the diamond rail, square teeth inwards."""
    K=11; lab={}
    rnd=random.Random(seed); cell={}
    for y in range(16):
        for x in range(16):
            votes={}
            for sy in range(K):
                for sx in range(K):
                    X=x+(sx+.5)/K-cx; Y=y+(sy+.5)/K-cy; r=math.hypot(X,Y); a=math.degrees(math.atan2(-Y,X))%360
                    t=(a0-a)/(a0-a1); 
                    if not 0<=t<=1: k='.'
                    else:
                        w=wid*(1-t**2.2*.72); d=ro-r
                        arc=(a0-a)*math.pi/180*ro
                        if d<0: k='.'
                        elif d<w: k='rock' if t>gum else 'gum'
                        elif d<w+1.15: k='rail' if t>gum*.6 else '.'
                        elif d<w+1.15+tooth*(1-.45*t) and t>.1 and t<.93 and (arc%step)<step*.5: k='tooth'
                        else: k='.'
                    votes[k]=votes.get(k,0)+1
            lab[x,y]=max(votes,key=votes.get) if votes.get('.',0)<K*K*.55 else '.'
    m=Image.new('RGBA',(16,16)); G=lambda x,y:lab.get((x,y),'.')
    def col(u): return (int(u[:2],16),int(u[2:4],16),int(u[4:],16),255)
    for (x,y),k in lab.items():
        if k=='.': continue
        light=(x+y)
        out=G(x-1,y)=='.' or G(x,y-1)=='.'; low=G(x+1,y)=='.' or G(x,y+1)=='.'
        if k=='rock':
            h=rnd.random(); s='c' if out else 'CbCBb'[int(h*5)]
            if out and h<.3: s='D'
            if out and h>.8: s='C'
        elif k=='gum': s='p' if out else ('r' if not low else 'R')
        elif k=='rail': s='V' if (x+y*2)%5<2 else 'v'
        else: s='q' if low else 'Q'
        m.putpixel((x,y),col(P[s]))
    if ink: # dark rim where the canvas allows
        n=m.copy()
        for y in range(16):
            for x in range(16):
                if lab[x,y]=='.':
                    nb=[G(x+1,y),G(x-1,y),G(x,y+1),G(x,y-1)]
                    if any(q!='.' for q in nb): n.putpixel((x,y),col(P['i' if all(q in('.','tooth','rail') for q in nb) else 'A']))
        m=n
    return m
S=[('1  Sickle: one saw of the jaw',shear(16,16,14.6,3.8,174,97,4.3,2.3,3)),
   ('2  Bigger teeth, thinner rock',shear(16.5,16.5,15.1,2.9,175,96,5.6,3.4,8)),
   ('3  Broad blade, straighter',shear(23.6,23.6,23.6,4.6,161,110,4.6,2.4,5)),
   ('4  With a piece of its lip',shear(16,16,14.6,3.8,174,97,4.3,2.3,11,gum=.24))]
Rm=[('1  Claw on a rocket nozzle',im(R1)),('2  Engine held in the claw',im(R2)),('3  The claw is the nozzle',im(R3)),('4  Torn off, lying slanted',im(R4))]
if __name__=='__main__':
    T='/home/claude/quicreate/src/main/resources/assets/quicreate/textures/item/'
    def sheet(title,L,now,out,extra):
        s=20; W=16*s+60; o=Image.new('RGB',(W*2+30,70+2*(16*s+110)+210),(58,62,72)); d=ImageDraw.Draw(o); d.text((20,16),title,font=f(28,1),fill='white')
        def paste(m,x,y,k): z=m.resize((m.width*k,m.height*k),0); o.paste(z,(x,y),z)
        def slot(x,y,m,k):
            d.rectangle((x,y,x+18*k-1,y+18*k-1),fill=(139,139,139)); d.rectangle((x,y,x+18*k-1,y+k-1),fill=(55,55,55)); d.rectangle((x,y,x+k-1,y+18*k-1),fill=(55,55,55)); paste(m,x+k,y+k,k)
        for i,(n,m) in enumerate(L):
            x=15+i%2*W; y=66+i//2*(16*s+110); d.rounded_rectangle((x,y,x+W-10,y+16*s+100),10,fill=(74,79,91)); d.text((x+12,y+8),n,font=f(17,1),fill='white'); paste(m,x+25,y+40,s); slot(x+W-70,y+16*s+44,m,3); slot(x+W-120,y+16*s+60,m,2)
        y=66+2*(16*s+110)+8; d.text((20,y),extra,font=f(16),fill=(200,206,220)); paste(now,20,y+30,9)
        return o,d,y
    o,d,y=sheet('Rocket Claw Remnant',Rm,Image.open(T+'rocket_claw_remnant.png').convert('RGBA'),0,'Now, and the plating on the hermit\'s claw')
    c=Image.open(T+'../entity/boss/wreckhermit.png').convert('RGBA').crop((0,28,124,56)).resize((496,112),0); o.paste(c,(210,y+40),c); o.save('/mnt/user-data/outputs/rocket-claw-mockups.png')
    o,d,y=sheet('Shear Edge',S,Image.open(T+'shear_edge.png').convert('RGBA'),0,'Now, and the saws in the Cratershear\'s mouth')
    c=Image.open('/tmp/sat/mouth.png').convert('RGB').crop((0,530,480,890)).crop((0,130,480,360)); c=c.resize((400,192)); o.paste(c,(210,y+26)); o.save('/mnt/user-data/outputs/shear-edge-mockups.png')
    a=[Image.open('/mnt/user-data/outputs/'+n) for n in('rocket-claw-mockups.png','shear-edge-mockups.png')]; z=Image.new('RGB',(a[0].width*2,a[0].height)); z.paste(a[0],(0,0)); z.paste(a[1],(a[0].width,0)); z.save('/tmp/sat/both.png')
