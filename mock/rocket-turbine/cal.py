import eng
from machines import *
from PIL import ImageDraw,ImageFont
P='/home/claude/quicreate/src/main/resources/assets/ad_astra/textures/block/'
for n in('machine_side','machine_top','machine_bottom'): eng._t['q:'+n]=np.array(Image.open(P+n+'.png').convert('RGBA')).astype(float)
pal=sorted({tuple(int(v) for v in c[:3]) for c in eng._t['q:machine_side'].reshape(-1,4)},key=sum);print(['%02x%02x%02x'%c for c in pal])
h=['%02x%02x%02x'%c for c in pal];K=lambda f:h[round(f*(len(h)-1))]
own('k:hull',band([K(.2),K(.75),K(.6),K(.6),K(.4),K(.6),K(.6),K(.4)],6,K(.4)))
own('k:rib',band([K(.85),K(.6),K(.3)],4))
MAP={'c:industrial_iron_block':'q:machine_side','o:hull':'k:hull','o:rib':'k:rib','c:brass_casing':'q:machine_top','o:copper':'o:steel','c:copper_underside':'o:steel','c:copper_casing':'q:machine_side'}
own('o:steel',plate('b0adae','8f8c8e','7d7a7c','6b686a','4a494b'))
def cal(m):
    for i,q in enumerate(m.q):
        t=MAP.get(q[2],q[2]);uv=q[1]
        if t.startswith('q:'): uv=uv/np.maximum(uv.max(0),1)*16       # one whole face of the block per side
        m.q[i]=(q[0],uv,t,*q[3:])
    return m
if __name__=='__main__':
    F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',34)
    W=Image.new('RGB',(1200,1640),(47,50,58));d=ImageDraw.Draw(W)
    for i,(k,f) in enumerate(ALL.items()):
        for j,yaw in enumerate((-50,-128)):
            m,s=f();kw=dict(mid=(0,0,24),k=11.5) if k!='D' else dict(mid=(0,0,8),k=7.4)
            W.paste(render(cal(m),.03,s,yaw,22,(590,400),**kw),(5+j*600,i*410+5))
        d.text((16,i*410+10),k,font=F,fill='white')
    W.save('/mnt/user-data/outputs/rocket-turbine-calorite.png')
