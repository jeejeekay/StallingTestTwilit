import sys,subprocess,io,json
from pics import *
W=480; H=W+0
def track(k,c):
    R=json.load(open('r%s.json'%k)); i=R['names'].index('chest'); p=[[a for a in f if a[0]==i][0] for f in R['clips'][c]]; xs=[]
    for t in range(len(p)): q=p[max(0,t-7):t+8]; xs.append((sum(a[1] for a in q)/len(q),sum(a[3] for a in q)/len(q)))
    return xs
def film(out,names,shots):
    ks='0123'; P=Page({k:VS[k] for k in ks}); ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','30','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','21','-movflags','+faststart',out],stdin=subprocess.PIPE); n=0
    for title,c,a,z,speed,cam,prey in shots:
        T={k:track(k,c) for k in ks}
        for k in ks: P.g.evaluate('a=>__prey(...a)',[k,prey,3.14])
        t=a
        while t<z:
            o=Image.new('RGB',(W*2,W*2+40),(24,28,34)); d=ImageDraw.Draw(o)
            for j,k in enumerate(ks):
                u=min(t,len(T[k])-1.01); i=int(u); g=u-i; q=[T[k][i][m]*(1-g)+T[k][i+1][m]*g for m in (0,1)]
                x,y=(j%2)*W,40+(j//2)*W; o.paste(P.shot(k,c,u,*cam,[],q).resize((W,W)),(x,y)); d.text((x+10,y+8),names[j],font=f(20),fill=(255,214,140),stroke_width=2,stroke_fill='black')
            d.line((W,40,W,W*2+40),fill=(24,28,34),width=4); d.line((0,40+W,W*2,40+W),fill=(24,28,34),width=4); d.text((10,8),title,font=f(21),fill='white')
            b=io.BytesIO(); o.save(b,'JPEG',quality=90); ff.stdin.write(b.getvalue()); t+=20/30*speed; n+=1
    ff.stdin.close(); ff.wait(); P.close(); print(out,n/30,'s')
pr=[0,0,9]
if 'k' in sys.argv[1]: film('/mnt/user-data/outputs/rat-swipe-versions.mp4',['Now','1: hook from the side','2: down from above','3: low, on three feet'],[('Swipe, real speed','rake',2,60,1,(-40,10,11,1.7),pr),('Swipe, a quarter of the speed','rake',15,48,.25,(22,8,11.5,1.7),pr),('Swipe from the side, a quarter of the speed','rake',15,48,.25,(-65,8,11.5,1.7),pr)])
pr=[0,0,10]
if 'z' in sys.argv[1]: film('/mnt/user-data/outputs/rat-three-jumps-versions.mp4',['Now','1: hops, eyes on you','2: bounds, nose leads','3: hops, then a high slam'],[('Three jumps, real speed','zigzag',2,78,1,(25,18,17,1.6),pr),('Three jumps, a quarter of the speed','zigzag',8,68,.25,(15,14,13.5,1.7),pr),('From the side, a quarter of the speed','zigzag',8,68,.25,(75,14,13.5,1.7),pr)])
