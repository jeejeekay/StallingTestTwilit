import sys,subprocess,io
from pics import *; from folk import *
P=Page({'1':VS['1']}); P.g.evaluate("a=>{__prey('1',a,3.14159);window.OZ=4.0}",list(PREY))
def shot(c,t,cam): P.g.evaluate("a=>__folk('1',a[0],a[1])",[folk(c,t),dust(c,t)]); return P.shot('1',c,t,*cam)
if sys.argv[1]=='still':
    W=330; rows=[(c,cam,ts) for c,cam,ts in (('drum',(52,17,21,2.2),range(10,64,6)),('strings',(52,17,21,2.2),range(12,66,6)),('haul',(52,17,21,2.2),range(12,66,6)))]
    o=Image.new('RGB',(W*5,W*6)); 
    for r,(c,cam,ts) in enumerate(rows):
        for i,t in enumerate(ts): m=shot(c,t,cam).resize((W,W)); ImageDraw.Draw(m).text((5,4),f'{c} {t}',font=f(15),fill='white'); o.paste(m,(i%5*W,(r*2+i//5)*W))
    o.save('s.jpg',quality=88)
else:
    TT={'drum':'1: Drum','strings':'2: Strings','haul':'3: Haul and throw'}
    for c in sys.argv[2:]:
        A,B=(52,15,23,3.1),(12,15,23,3.1); z=P.len('1',c)-3; A,B=((52,15,26,3.9),(12,15,26,3.9)) if c=='haul' else (A,B); out=f'/mnt/user-data/outputs/mole-summon-{TT[c][0]}-{c}.mp4'
        ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','30','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-movflags','+faststart',out],stdin=subprocess.PIPE); n=0
        for title,a,e,speed,cam in ((', real speed',4,z,1,A),(', real speed, from the front',4,z,1,B),(', a quarter of the speed',10,58,.25,A)):
            t=a
            while t<e:
                m=shot(c,t,cam); ImageDraw.Draw(m).text((14,12),TT[c]+title,font=f(22),fill='white',stroke_width=2,stroke_fill='black'); b=io.BytesIO(); m.save(b,'JPEG',quality=92); ff.stdin.write(b.getvalue()); t+=20/30*speed; n+=1
        ff.stdin.close(); ff.wait(); print(out,n/30)
P.close()
