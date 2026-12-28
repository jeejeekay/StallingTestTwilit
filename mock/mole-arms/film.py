import sys,subprocess,io
from pics import *
NAMES={'0':'Now','1':'New, same arms','2':'B: animation + slimmer arms'}
def film(out,vs,shots,W=560):
    P=Page({k:VS[k] for k in vs}); H=W+44; ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','30','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-movflags','+faststart',out],stdin=subprocess.PIPE)
    n=0
    for title,c,a,z,speed,cam in shots:
        t=a
        while t<z:
            o=Image.new('RGB',(W*len(vs),H),(28,20,20)); d=ImageDraw.Draw(o)
            for i,k in enumerate(vs): o.paste(P.shot(k,c,t,*cam),(i*W,44)); d.text((i*W+12,9),NAMES[k],font=f(23),fill=(255,190,150)); 
            for i in range(1,len(vs)): d.line((i*W,0,i*W,H),fill=(28,20,20),width=4)
            d.text((12,H-36),title,font=f(22),fill='white',stroke_width=2,stroke_fill='black')
            b=io.BytesIO(); o.save(b,'JPEG',quality=92); ff.stdin.write(b.getvalue()); t+=20/30*speed; n+=1
    ff.stdin.close(); ff.wait(); P.close(); print(out,n/30,'s')
S=(-45,14,15,2.4); Fr=(18,12,16,2.4)
if sys.argv[1]=='rake': film('/mnt/user-data/outputs/mole-rake-fix.mp4','012',[('Rake',"rake",4,108,1,S),('Rake, from the front','rake',4,108,1,Fr),('Rake, a third of the speed','rake',16,42,.33,S),('Rake, a third of the speed','rake',46,72,.33,Fr)])
elif sys.argv[1]=='other': film('/mnt/user-data/outputs/mole-other-moves-fix.mp4','02',[('Cuff','cuff',2,34,1,Fr),('Cuff, slow','cuff',5,24,.4,(-30,14,15,2.6)),('Dive','bore',4,60,1,(20,16,16,2.2)),('Grab: caught somebody','caught',2,100,1,(25,14,16,2.8)),('Slam','slam',4,52,1,(-35,14,18,3)),('Throwing earth','toss',4,44,1,(-35,14,18,3)),('Dizzy','stunned',4,70,1,Fr),('Walking','walk',4,70,1,(35,18,17,2.4))])

if sys.argv[1]=='same':
    film('/mnt/user-data/outputs/mole-moves-same-arms.mp4','01',[('Bite','caught',30,112,1,(15,12,16,2.8)),('Bite, from the side','caught',44,100,1,(-50,14,16,2.8)),('Rake','rake',4,74,1,S),('Rake, slow','rake',16,42,.4,S),('Cuff','cuff',2,34,1,(-25,14,16,2.6)),('Dive','bore',4,56,1,(20,16,16,2.2)),('Slam','slam',4,50,1,(-35,14,18,3)),('Throwing earth','toss',4,44,1,(-30,14,20,3.4)),('Ritual','rite',4,90,1,(20,12,17,3)),('Dizzy','stunned',4,60,1,Fr),('Walking','walk',4,60,1,(35,18,17,2.4))])
