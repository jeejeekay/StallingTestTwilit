from art import *; from vox import *
from PIL import ImageFont
f=lambda s,b=0:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
BG=(58,62,72);CARD=(74,79,91)
def pic(a,s): return Image.fromarray(a).resize((16*s,16*s),0)
def flight(s,S,gap,echo=False,size=26):
    """two blades and the little moon, seen flat"""
    im=Image.new('RGBA',(size*S,size*S)); g=gap/math.sqrt(2); base=(size-16)/2
    def put(tex,dx,dy): p=pic(tex,S); im.alpha_composite(p,(round((base+dx)*S),round((base+dy)*S)))
    if echo:
        for k,al,g2 in((3,.22,g+3),(2,.38,g+1.6),(1,.55,g+.6)):
            for t,sg in((s['a'],-1),(s['b'],1)): put(fade(t,al,'29dfeb'),sg*g2,sg*g2)
        put(s['a'],-g*.55,-g*.55); put(s['b'],g*.55,g*.55)
    else:
        put(s['a'],-g,-g); put(s['b'],g,g); put(orb(),0,0)
    return im
def sheet():
    S=11; cw=[210,210,210,300,300]; rowh=304; x0=20; W=Image.new('RGB',(x0+sum(cw)+20+110,96+rowh*len(ALL)),BG); d=ImageDraw.Draw(W)
    d.text((20,14),'Moon Chakram: the pictures for every stage',font=f(28,1),fill='white')
    x=x0
    for t,c in zip(('Inventory','In hand (with moon)','In hand, thrown','In flight: two blades','Coming back: echoes'),cw): d.text((x+4,58),t,font=f(17),fill=(200,206,220)); x+=c
    d.text((x+4,58),'Real size',font=f(17),fill=(200,206,220))
    for j,s in enumerate(ALL):
        y=96+j*rowh; d.rounded_rectangle((10,y,W.width-10,y+rowh-10),10,fill=CARD); d.text((22,y+8),s['name'],font=f(20,1),fill='white')
        full,held,out=stages(s); held=over(held,orb()); x=x0
        for a,c in zip((full,held,out),cw): p=pic(a,S+1); W.paste(p,(x+4,y+64),p); x+=c
        for p,c in((flight(s,S-1,4.5),cw[3]),(flight(s,S-1,2.6,True),cw[4])): W.paste(p,(x+14,y+34),p); x+=c
        for k,(a,z) in enumerate(((full,2),(full,4),(out,2))): p=pic(a,z); W.paste(p,(x+14,y+[50,100,190][k]),p)
    W.save('/mnt/user-data/outputs/chakram-stages.png'); print(W.size)
def parts(s): return ('grip' in s and s['grip']),s['ring'],s['a'],s['b']
def layered(s,M,at,gap=0,grip=True,moon=False,flat=False,ring=True,alpha=1,glow=0,echo=None):
    g=gap/math.sqrt(2); T=(1,1,1) if flat else (1.2,2.0,3.2); fs=[]
    q=(lambda t:fade(t,1,echo)) if echo else (lambda t:t)
    over_=s['grip'][...,3]>0 if grip and gap==0 else np.zeros((16,16),bool)
    cut=lambda t:np.where(over_[...,None],0,t).astype(np.uint8)
    if ring and s['ring'][...,3].any(): 
        rg=cut(s['ring']); bl=(s['a'][...,3]>0)|(s['b'][...,3]>0)
        if gap==0: rg[bl]=0
        fs+=faces(q(rg),T[1],M,at,alpha,glow)
    fs+=faces(q(cut(s['a'])),T[0],M,at,alpha,glow,(-g,-g))+faces(q(cut(s['b'])),T[0],M,at,alpha,glow,(g,g))
    if grip: fs+=faces(s['grip'],T[2],M,at,alpha,glow)
    if moon: fs+=cube(at,.2,(225,232,255),M@rx(.7)@ry(.7))
    return fs
def models():
    cols=('As it is made now: flat','Layered: blade thin, ring 2, grip 3 thick','Split, as thrown','Edge on'); cw=330; rh=300
    W=Image.new('RGB',(40+cw*4,96+rh*len(ALL)),BG); d=ImageDraw.Draw(W); d.text((20,14),'Moon Chakram: the model',font=f(28,1),fill='white')
    for i,c in enumerate(cols): d.text((24+i*cw,58),c,font=f(15),fill=(200,206,220))
    cam=rx(.32)@ry(-.62)
    for j,s in enumerate(ALL):
        y=96+j*rh; d.rounded_rectangle((10,y,W.width-10,y+rh-10),10,fill=CARD); d.text((22,y+8),s['name'],font=f(20,1),fill='white')
        sub=Image.new('RGB',(cw*4*2,(rh-46)*2),CARD); cy=(rh-46)
        for i in range(4):
            c=cam if i<3 else rx(.12)@ry(-1.25); cx=(i*cw+cw/2)*2; O=np.zeros(3)
            fs=layered(s,np.eye(3),O,flat=i==0) if i<2 else layered(s,np.eye(3),O,gap=4.5,grip=False,moon=True,ring=False) if i==2 else layered(s,np.eye(3),O)
            draw(sub,fs,c,410 if i!=2 else 285,cx,cy)
        W.paste(sub.resize((cw*4,rh-46),Image.LANCZOS),(20,y+34))
    W.save('/mnt/user-data/outputs/chakram-models.png')
if __name__=='__main__': sheet(); models()
