from pics import *
N={'walk0':'Now','walk1':'1  Skitter','walk2':'2  Burst and freeze','walk3':'3  Low sprint','now':'Now','A':'A  Runs straight up','B':'B  Springs onto it','C':'C  Sweeps up sideways'}
S1=dict(at=[0,3.6,-4],off=[-13.5,3,-7]); S2=dict(at=[1,3.6,-3.6],off=[-3,4,-16.5])
P=Page('r.json'); ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','30','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','21','-movflags','+faststart','/mnt/user-data/outputs/toxolotl-walks-and-wall.mp4'],stdin=subprocess.PIPE)
def part(title,cells,ticks,speed,hold=0):
    last={}
    n=int(ticks/(20/30*speed))
    for j in range(n+hold):
        t=min(j,n-1)*20/30*speed; o=Image.new('RGB',(2*W,2*H+44),(24,26,18)); d=ImageDraw.Draw(o); d.text((14,8),title,font=f(24),fill=(230,240,170))
        for i,(c,cam,a) in enumerate(cells):
            m=P.shot(c,min(P.len(c)-1.01,a+t),cam); x,y=i%2*W,44+i//2*H; o.paste(m,(x,y)); d.text((x+14,y+10),N[c],font=f(26),fill='white',stroke_width=2,stroke_fill='black')
        d.line((W,44,W,2*H+44),fill=(24,26,18),width=4); d.line((0,H+44,2*W,H+44),fill=(24,26,18),width=4)
        b=io.BytesIO(); o.save(b,'JPEG',quality=92); ff.stdin.write(b.getvalue())
walks=['walk0','walk1','walk2','walk3']; T4=[('now',S1,0),('A',S1,0),('B',S1,0),('C',S2,0)]
part('Walks, from the front',[(c,RUN,0) for c in walks],72,1)
part('Walks, from above',[(c,TOP,0) for c in walks],72,1)
part('Floor to wall, real speed',T4,68,1)
part('Floor to wall, real speed',T4,68,1)
part('Floor to wall, a third of the speed',[('now',S1,20),('A',S1,10),('B',S1,9),('C',S2,8)],30,.33)
ff.stdin.close(); ff.wait(); P.close(); print('done')
