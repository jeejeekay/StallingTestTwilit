from pics import *
N={'walk0':'Now','now':'Now','speeds0':'Now'}
for k,n in ((1,'1  Trot'),(2,'2  High step'),(3,'3  Low and winding')): N['walk%d'%k]=N['speeds%d'%k]=N['C%d'%k]=n
SI=dict(open=1,follow=1,off=[-9,2.4,-1]); HI=dict(open=1,follow=1,off=[-7,8,4])
S1=dict(at=[0,3.6,-4],off=[-13.5,3,-7]); S2=dict(at=[1,3.6,-3.6],off=[-3,4,-16.5])
P=Page('r.json'); ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','60','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','25','-movflags','+faststart','/mnt/user-data/outputs/toxolotl-walks-2.mp4'],stdin=subprocess.PIPE)
def part(title,cells,ticks,speed,hold=0):
    last={}
    n=int(ticks/(60/60*speed))
    for j in range(n+hold):
        t=min(j,n-1)*60/60*speed; o=Image.new('RGB',(2*W,2*H+44),(24,26,18)); d=ImageDraw.Draw(o); d.text((14,8),title,font=f(24),fill=(230,240,170))
        for i,(c,cam,a) in enumerate(cells):
            m=P.shot(c,min(P.len(c)-1.01,a+t),cam); x,y=i%2*W,44+i//2*H; o.paste(m,(x,y)); d.text((x+14,y+10),N[c],font=f(26),fill='white',stroke_width=2,stroke_fill='black')
        d.line((W,44,W,2*H+44),fill=(24,26,18),width=4); d.line((0,H+44,2*W,H+44),fill=(24,26,18),width=4)
        b=io.BytesIO(); o.save(b,'JPEG',quality=92); ff.stdin.write(b.getvalue())
TOP=dict(TOP); T=lambda c,cam:(c,cam,0)
part('Walks, real speed',[T('walk%d'%k,RUN) for k in range(4)],200,1)
part('Walks, from above',[T('walk%d'%k,TOP) for k in range(4)],150,1)
part('Walks, from the side, half speed',[T('walk%d'%k,SI) for k in range(4)],100,.5)
part('Standing, creeping, running, a turn, stopping',[T('speeds0',HI)]+[T('speeds%d'%k,HI) for k in range(1,4)],325,1)
part('Up the wall your way (C), with each walk',[('now',S1,0)]+[('C%d'%k,S2,0) for k in range(1,4)],150,1)
part('The same at a third of the speed',[('now',S1,60)]+[('C%d'%k,S2,24) for k in range(1,4)],100,.33)
ff.stdin.close(); ff.wait(); P.close(); print('done')
