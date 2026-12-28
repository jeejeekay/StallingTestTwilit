import math
from PIL import Image,ImageDraw,ImageFont
f=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
h=lambda s:tuple(int(s[i:i+2],16) for i in(1,3,5))+(255,)
CAT=[h(c) for c in('#51635c','#83917f','#b3b89c','#d6d4b6','#eae6cb','#f7f4e2')]
SC=[h(c) for c in('#04141a','#0b2a33','#0f4650','#12707a')]
EC=[h(c) for c in('#0a3a45','#0e6f78','#18a5a8','#29dfeb','#c8fbff')]
DW=[h('#7ff5e6'),h('#3ecfc4')]
def curve(p,n=60): 
    a,b,c=p; return [((1-t)**2*a[0]+2*t*(1-t)*b[0]+t*t*c[0],(1-t)**2*a[1]+2*t*(1-t)*b[1]+t*t*c[1]) for t in [i/n for i in range(n+1)]]
def tusk(im,p,wide,pal,taper=lambda t:1-t**1.6,light=(-.7,-.7),S=16):
    C=curve(p); hit={}
    for y in range(S):
        for x in range(S):
            b=None
            for i,(cx,cy) in enumerate(C):
                t=i/60; w=max(.42,wide*taper(t)); d=math.hypot(x+.5-cx,y+.5-cy)
                if d<=w and(b is None or d/w<b[0]): b=(d/w,((x+.5-cx)*light[0]+(y+.5-cy)*light[1])/w,t)
            if b: hit[x,y]=b
    for (x,y),(d,s,t) in hit.items():
        edge=any((x+a,y+c) not in hit for a,c in((1,0),(-1,0),(0,1),(0,-1)))
        k=min(len(pal)-1,max(1,int(round((len(pal)-1)*(.62+.42*s)))))
        if edge and s<.1: k=0 if s<-.3 else 1
        im.putpixel((x,y),pal[k])
    return hit
def px(im,pts,c):
    for x,y in pts:
        if 0<=x<im.width and 0<=y<im.height: im.putpixel((x,y),c)
def tooth(k):
    im=Image.new('RGBA',(16,16)); 
    p,w={1:(((3.6,3.6),(6,10.5),(13.4,12.6)),2.7),2:(((2.8,2.6),(2.6,12.6),(14.2,13.6)),2.5),3:(((4.4,3.6),(4.6,11.8),(13,11)),3.5)}[k]
    tusk(im,p,w,CAT)
    a=p[0]; px(im,[(int(a[0]-1.6+i),int(a[1]-1.6+(i%2==0)*0)) for i in range(4)],SC[2]); px(im,[(int(a[0]-1.6+i),int(a[1]-.6)) for i in (0,2)],SC[1]); px(im,[(int(a[0]+.4),int(a[1]-.6))],EC[3])
    return im
def line(im,a,b,c):
    n=int(max(abs(a[0]-b[0]),abs(a[1]-b[1])))
    for i in range(n+1): x=round(a[0]+(b[0]-a[0])*i/max(1,n)); y=round(a[1]+(b[1]-a[1])*i/max(1,n)); px(im,[(x,y)],c if not isinstance(c,list) else c[i%len(c)])
def shard(im,x,y,dx,dy,n):
    for i in range(n): px(im,[(x+dx*i,y+dy*i)],EC[min(4,1+i*4//max(1,n-1))]); px(im,[(x+dx*i+(1 if i<n-1 else 0)*abs(dy),y+dy*i)],EC[2]) if i<n-1 else None
def bow(k,pull):
    im=Image.new('RGBA',(16,16)); top,bot=(14,2),(2,14); d=[0,2,3,5][pull]; q=(8+d,8+d) if pull else None
    if pull: line(im,top,q,DW); line(im,q,bot,DW)
    else: line(im,(14,3),(3,14),DW)
    if k==1:                                   # the one tooth is the whole limb
        tusk(im,((2.2,14.2),(1.6,1.8),(14.6,1.9)),1.75,CAT,lambda t:1-.62*t); px(im,[(5,4),(4,5),(5,5),(6,4),(4,6)],SC[2]); px(im,[(5,4),(4,5)],SC[1]); px(im,[(4,4)],EC[3]); px(im,[(1,14),(2,15),(1,15)],SC[1]); shard(im,2,13,-1,-1,2)
    if k==2:                                   # tooth above, echo shards below
        tusk(im,((4.4,6),(4.6,1.9),(14.4,1.7)),1.8,CAT,lambda t:1-.75*t); tusk(im,((4,6.4),(1.9,8),(2,14.4)),1.5,EC[:4],lambda t:1-.55*t); px(im,[(4,5),(5,4),(5,5),(4,6),(6,4)],SC[1]); px(im,[(5,5)],SC[3]); px(im,[(1,9),(1,12)],EC[4])
    if k==3:                                   # tooth limb with shards standing out of its back
        tusk(im,((2.4,14.2),(2.6,2.7),(14.4,2.3)),1.45,CAT,lambda t:1-.5*t)
        for x,y in((8,2),(5,4),(3,7)): px(im,[(x,y)],EC[1]); px(im,[(x-1,y-1)],EC[2]); px(im,[(x-2,y-2)],EC[3])
        px(im,[(5,5),(4,6),(6,5)],SC[2]); px(im,[(14,1),(1,14)],SC[1])
    if pull:                                   # the arrow on it
        line(im,q,(q[0]-7,q[1]-7),h('#c9b48a')); e=(q[0]-8,q[1]-8); px(im,[e,(e[0]+1,e[1]),(e[0],e[1]+1)],EC[4]); px(im,[(e[0]+2,e[1]),(e[0],e[1]+2)],EC[3]); px(im,[(q[0]+1,q[1]),(q[0],q[1]+1)],h('#e8e8e8'))
    return im
if __name__=='__main__':
    U=9; W=1180; o=Image.new('RGB',(W,1290),(43,47,56)); d=ImageDraw.Draw(o)
    def put(im,x,y,u=U): z=Image.new('RGB',(16*u,16*u),(63,68,80)); b=im.resize((16*u,16*u),0); z.paste(b,(0,0),b); o.paste(z,(x,y))
    d.text((20,14),'Curved tooth, the item  (1 to 3, like the three teeth on him)',font=f(22),fill='white')
    for k in(1,2,3): put(tooth(k),190+(k-1)*330,52,10); d.text((150+(k-1)*330,52),str(k),font=f(30),fill=(255,214,140))
    d.text((20,232),'Echo bow: 1 curved tooth + echo shards + 3 overcharged diamond wire',font=f(22),fill='white')
    for r,(k,t) in enumerate(((1,'A: the tooth is the whole limb'),(2,'B: tooth above, echo shards below'),(3,'C: tooth limb, shards on its back'))):
        y=272+r*180; d.text((20,y),t.split(':')[0],font=f(30),fill=(255,214,140)); 
        for p in range(4): put(bow(k,p),70+p*160,y)
        d.multiline_text((730,y+50),t[3:]+'\nat rest, and three pulls',font=f(20),fill='white')
    y=830; d.text((20,y),'Its arrow: an echo ring stays round it in flight; where it lands, the scream goes off',font=f(22),fill='white')
    import random; random.seed(4)
    def sq(x,y,s,c): d.rectangle((x,y,x+s,y+s),fill=c[:3])
    def ring(cx,cy,rx,ry,s,c,n):
        for i in range(n): a=2*math.pi*i/n; sq(int(cx+math.cos(a)*rx),int(cy+math.sin(a)*ry),s,c)
    cy=1070
    for j,(x,c) in enumerate(((60,(24,66,76,255)),(120,(22,96,106,255)),(185,(22,130,138,255)))): ring(x,cy,14+j*2,40+j*6,6,c,16+j*3)
    ring(300,cy,26,74,9,EC[3],26); ring(300,cy,20,58,6,EC[4],16)
    for x in range(180,400,8): sq(x,cy,8,h('#8a6a42') if x%16 else h('#6e5232'))
    for a in range(4): sq(172-a*8,cy-8-a*8,8,h('#e6e6e6')); sq(172-a*8,cy+8+a*8,8,h('#cfcfcf'))
    for a,c in((0,EC[2]),(8,EC[3]),(16,EC[4])): d.polygon(((400+a,cy-14+a*.7),(400+a,cy+22-a*.7),(430,cy+4)),fill=c[:3])
    d.text((215,cy+110),'in flight',font=f(18),fill='white')
    d.rectangle((880,900,1130,1240),fill=(74,78,92)); X=860
    for r,s,c,n in((40,10,EC[4],18),(85,10,EC[3],30),(130,9,EC[2],40),(168,7,EC[1],44)): ring(X,cy,r,r,s,c,n)
    for i in range(60): a=random.random()*6.28; r=random.random()**.6*150; sq(int(X+math.cos(a)*r),int(cy+math.sin(a)*r),random.choice((4,6,8)),random.choice(EC[1:]))
    d.text((800,1250),'on contact',font=f(18),fill='white')
    o.save('/mnt/user-data/outputs/curved-tooth-and-echo-bow.png')
