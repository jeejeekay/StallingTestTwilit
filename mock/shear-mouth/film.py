import subprocess,io,json,math
from pics import *
W=480; ks='0123'; names=['Now','1: broad lip above, scoop below','2: beak above, two lips open sideways','3: six lips, like a flower']
P=Page(VS); R={k:json.load(open(f'r{k}.json')) for k in ks}
out='/mnt/user-data/outputs/cratershear-mouth-versions.mp4'
ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','30','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','21','-movflags','+faststart',out],stdin=subprocess.PIPE)
for title,c,a,z,speed,yaw,pit,dist in [('Mouth opening and closing','cycle',0,60,.5,25,10,7.5),('From the front, a little below','cycle',0,60,.5,0,-10,7.5),('Stunned','daze',10,80,.8,30,14,7.5),('A snip, half speed','snip',0,44,.5,35,14,9)]:
    t=a
    while t<z:
        o=Image.new('RGB',(W*2,W*2+40),(24,28,34)); d=ImageDraw.Draw(o)
        for j,k in enumerate(ks):
            i=R[k]['names'].index('head'); fr=R[k]['clips'][c]; u=min(t,len(fr)-1.01); n=int(u); g=u-n; A,B=[[p for p in fr[n+e] if p[0]==i][0] for e in (0,1)]; h=[x*(1-g)+y*g for x,y in zip(A,B)]
            if j==0: base=math.degrees(math.atan2(h[4],h[6]))
            m=P.shot(k,c,u,base+yaw,pit,dist,h[2]+h[5]*1.2,[],[h[1]+h[4]*1.2,h[3]+h[6]*1.2]).resize((W,W)); x,y=(j%2)*W,40+(j//2)*W; o.paste(m,(x,y)); d.text((x+10,y+8),names[j],font=f(19),fill=(255,214,140),stroke_width=2,stroke_fill='black')
        d.text((10,8),title,font=f(21),fill='white'); b=io.BytesIO(); o.save(b,'JPEG',quality=90); ff.stdin.write(b.getvalue()); t+=20/30*speed
ff.stdin.close(); ff.wait(); P.close()
