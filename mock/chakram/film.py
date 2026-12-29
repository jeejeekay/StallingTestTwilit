from sheet import *
import subprocess, sys
W,HL=1100,212; HT=40; FPS=25; N=int(6.4*FPS); cam=rx(.62); SC=112
ease=lambda x:(lambda x:x*x*(3-2*x))(min(1,max(0,x)))
XL,XR=-3.7,3.6
def state(t):
    """x of the blades, turn, gap in pixels, phase"""
    if t<.7: return XL,0,0
    turn=lambda a:-(a-.7)*2*math.pi*(1.15)
    if t<2.8: p=(t-.7)/2.1; g=5.2*min(1,(p/.22)) if p<.22 else 5.2; g+=1.6*math.sin(min(1,p/.22)*math.pi) if p<.22 else 0; return XL+(XR-XL)*(p**.9),turn(t),g
    if t<3.2: return XR,turn(t),5.2
    if t<5.0: p=(t-3.2)/1.8; return XR+(XL-XR)*p**1.5,turn(t),5.2*(1-ease((p-.45)/.55))
    return XL,0,0
def lane(s,t,k):
    im=Image.new('RGB',(W*2,HL*2),CARD); hold=rx(-.0)@ry(-.35); fs=[]; bob=.03*math.sin(t*2); H=np.array([XL,bob,0])
    x,a,g=state(t); fly=rx(-.95)@rz(a); at=np.array([x,.05,0])
    if t<.7 or t>=5.0:
        c=0 if t<.7 else max(0,1-(t-5.0)/.45); wind=rz(.5*ease(t/.6)) if t<.7 else rz(.35*c*math.cos((t-5)*18))
        fs+=layered(s,hold@wind,H,glow=c)
        if c>0:
            R=.55+1.0*(1-c)
            for i in range(26): q=i/26*2*math.pi; fs+=cube(H+np.array([math.cos(q)*R,math.sin(q)*R,0]),.075*c+.01,(41,223,235),alpha=min(1,c*1.4))
    else:
        out=over(s['grip']); fs+=faces(s['grip'],3.2,hold,H)
        gh=edge_ghost(over(s['ring'],s['a'],s['b'])); fs+=faces(gh,.6,hold,H,.55*min(1,(t-.7)/.3),1)
        if t>=3.2:                              # echoes: where the blades were a moment ago
            for n in range(4,0,-1):
                tt=t-n*.085
                if tt<3.2: continue
                X2,A2,G2=state(tt); fs+=layered(s,rx(-.95)@rz(A2),np.array([X2,.05,-.02*n]),gap=max(G2,.01),grip=False,ring=False,alpha=.62-.13*n,glow=1,echo='29dfeb')
        ringfly=False
        fs+=layered(s,fly,at,gap=max(g,.01),grip=False,ring=False,moon=t<2.8,glow=.25)
        if .7<=t<2.8:
            for i in range(9):
                xx=x-.16*i-.15
                if xx>XL+.3: import colorsys; col=[int(255*v) for v in colorsys.hsv_to_rgb((t*1.1-i*.06)%1,.45,1)]; fs+=cube(np.array([xx,.05,0]),.13*(1-i/10),col,alpha=.9-.08*i)
        if 2.8<=t<3.25:
            p=(t-2.8)/.45
            for i in range(60):
                import colorsys; q=i*2.39996; zc=1-2*(i+.5)/60; rr=math.sqrt(1-zc*zc); D=np.array([rr*math.cos(q),zc,rr*math.sin(q)])
                fs+=cube(at+D*(.2+.95*(1-(1-p)**2)),.13*(1-p)+.02,[int(255*v) for v in colorsys.hsv_to_rgb(i/60,.45,1)],alpha=1-p*.6)
    draw(im,fs,cam,SC*2,W,HL*1.0,dist=14)
    im=im.resize((W,HL),Image.LANCZOS); ImageDraw.Draw(im).text((W-330,8),s["name"],font=f(16,1),fill='white'); return im
def frame(i):
    t=i/FPS; F=Image.new('RGB',(W+16,HT+(HL+8)*len(ALL)),BG); d=ImageDraw.Draw(F)
    lab='In hand' if t<.7 else 'Thrown: the blades leave the grip' if t<1.3 else 'Two blades round the moon' if t<2.8 else 'The moon goes off' if t<3.2 else 'They echo back to the grip' if t<5 else 'Whole again'
    d.text((12,9),lab+'   (slow motion)',font=f(18,1),fill='white')
    for k,s in enumerate(ALL): F.paste(lane(s,t,k),(8,HT+k*(HL+8)))
    return F
if __name__=='__main__':
    if len(sys.argv)>1:
        T=[float(x) for x in sys.argv[1:]]; fr=[frame(int(t*FPS)).resize((558,570)) for t in T]
        o=Image.new('RGB',(558*3,570*((len(fr)+2)//3)))
        for i,g in enumerate(fr): o.paste(g,(i%3*558,i//3*570))
        o.save('ff.png')
    else:
        from multiprocessing import Pool
        import os; os.makedirs('fr',exist_ok=True)
        def w(i): frame(i).save(f'fr/{i:04d}.png')
        with Pool() as p: p.map(w,range(N))
        subprocess.run('ffmpeg -y -loglevel error -framerate 25 -i fr/%04d.png -vf "pad=ceil(iw/2)*2:ceil(ih/2)*2" -c:v libx264 -pix_fmt yuv420p -crf 19 -movflags +faststart /mnt/user-data/outputs/chakram-throw.mp4',shell=True,check=True)
