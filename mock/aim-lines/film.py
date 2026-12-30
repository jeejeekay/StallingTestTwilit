import io,base64,subprocess,os,sys
from playwright.sync_api import sync_playwright
from PIL import Image,ImageDraw,ImageFont
f=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
W,H=640,400
N=[('now','Now: white specks'),('fangs','1  Fangs running at you'),('rails','2  Rails that close'),('fuse','3  Burning fuse'),('gates','4  Gates that shut'),('floor','5  Shadow on the floor'),('strands','6  Strands pulled tight')]
p=sync_playwright().start(); b=p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--allow-file-access-from-files']); g=b.new_page(); g.on('pageerror',lambda e:print('E',e)); g.goto('file://'+os.path.abspath('page.html')); g.wait_for_timeout(500)
shot=lambda n,t,v:Image.open(io.BytesIO(base64.b64decode(g.evaluate('a=>__shot(...a)',[n,t,v]).split(',')[1]))).convert('RGB')
def pair(n,name,t):
    o=Image.new('RGB',(W,2*H+52),(24,18,18)); d=ImageDraw.Draw(o); d.text((14,11),name,font=f(26),fill=(255,232,212)); o.paste(shot(n,t,'side'),(0,52)); o.paste(shot(n,t,'eye'),(0,52+H)); d.line((0,52+H,W,52+H),fill=(24,18,18),width=4); d.text((10,60+H),'your own eyes',font=f(15),fill=(230,220,215),stroke_width=2,stroke_fill='black'); return o
if sys.argv[1]=='sheet':
    T=[8,20,28]; w,h=W//2,H//2; o=Image.new('RGB',(6*w,len(N)*h))
    for y,(n,m) in enumerate(N):
        for i,t in enumerate(T):
            for j,v in enumerate(('side','eye')): o.paste(shot(n,t,v).resize((w,h)),((i*2+j)*w,y*h))
        ImageDraw.Draw(o).text((6,y*h+4),m,font=f(15),fill='white',stroke_width=2,stroke_fill='black')
    o.save('/tmp/aim.jpg',quality=90)
elif sys.argv[1]=='film':
    ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','40','-c:v','mjpeg','-i','-','-c:v','libx264','-pix_fmt','yuv420p','-crf','22','-movflags','+faststart','/mnt/user-data/outputs/aim-lines.mp4'],stdin=subprocess.PIPE)
    def put(o): q=io.BytesIO(); o.save(q,'JPEG',quality=93); ff.stdin.write(q.getvalue())
    for n,m in N:
        fr=[pair(n,m,t/2) for t in range(0,108)]
        for r in range(2): [put(o) for o in fr]                 # real speed, twice
        for t in range(0,62): [put(fr[t]) for _ in range(3)]    # the warning at a third
    ff.stdin.close(); ff.wait()
    s=Image.new('RGB',(3*W//2*1,2*(2*H+52)//2)); 
    for i,(n,m) in enumerate(N[1:]): s.paste(pair(n,m,21).resize((W//2,(2*H+52)//2)),(i%3*W//2,i//3*(2*H+52)//2))
    s.resize((s.width*3//2,s.height*3//2)).save('/mnt/user-data/outputs/aim-lines.png')
b.close(); p.stop()
