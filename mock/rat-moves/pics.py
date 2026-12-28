import sys,io,json,base64,subprocess
from playwright.sync_api import sync_playwright
from PIL import Image,ImageDraw,ImageFont
f=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
class Page:
    def __init__(self,vs):
        self.p=sync_playwright().start(); self.b=self.p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox']); self.g=g=self.b.new_page()
        g.on('pageerror',lambda e:print('E',e)); g.goto('file:///home/claude/work/rat/page.html')
        for k,(rec,model) in vs.items():
            g.evaluate('a=>__add(a[0],a[1])',[k,json.loads(open(model).read().split('=',1)[1].rstrip().rstrip(';'))]); g.evaluate('a=>__rec(a[0],JSON.parse(a[1]))',[k,open(rec).read()])
        g.wait_for_timeout(900)
    def shot(self,k,c,t,yaw=20,pit=12,dist=13,cy=1.6,hide=[],tgt=None): return Image.open(io.BytesIO(base64.b64decode(self.g.evaluate('a=>__shot(...a)',[k,c,t,yaw,pit,dist,cy,hide,tgt]).split(',')[1]))).convert('RGB')
    def len(self,k,c): return self.g.evaluate('a=>__len(...a)',[k,c])
    def close(self): self.b.close(); self.p.stop()
VS={'0':('r0.json','model1.js'),'1':('r1.json','model1.js'),'2':('r2.json','model1.js'),'3':('r3.json','model1.js')}
def sheet(out,vs,rows,n,W=230):
    P=Page({k:VS[k] for k in vs}); o=Image.new('RGB',(n*W,len(rows)*len(vs)*W)); y=0
    for c,a,z,yaw,*r in rows:
        for k in vs:
            for i in range(n):
                t=a+(z-a)*i/(n-1); m=P.shot(k,c,t,yaw,*r).resize((W,W)); ImageDraw.Draw(m).text((4,3),f'{k} {c} {t:.0f}',font=f(13),fill='white'); o.paste(m,(i*W,y))
            y+=W
    o.save(out,quality=88); P.close()
if __name__=='__main__':
    sheet(sys.argv[1],sys.argv[2],[[(v if j==0 else float(v)) for j,v in enumerate(r.split(':'))] for r in sys.argv[4:]],int(sys.argv[3]))
