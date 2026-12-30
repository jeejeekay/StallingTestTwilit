import sys,io,json,base64,subprocess
from playwright.sync_api import sync_playwright
from PIL import Image,ImageDraw,ImageFont
f=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
W,H=640,480
SIDE=dict(at=[0,3.2,-4.2],off=[-15.5,3.4,-6]); BACK=dict(at=[0,3.2,-3.4],off=[-8.5,5,-14]); RUN=dict(open=1,follow=1,off=[-6.4,4.2,5.2]); LOW=dict(open=1,follow=1,off=[-8,1.6,0]); TOP=dict(open=1,follow=1,off=[-.01,15,-2.6])
class Page:
    def __init__(s,rec='r.json'):
        s.p=sync_playwright().start(); s.b=s.p.chromium.launch(executable_path='/usr/bin/google-chrome',args=['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--no-sandbox','--allow-file-access-from-files']); s.g=s.b.new_page(); s.g.on('pageerror',lambda e:print('E',e)); s.g.goto('file://'+__import__('os').path.abspath('page.html'))
        s.g.evaluate('a=>__load(a[0],JSON.parse(a[1]))',[json.loads(open('model.js').read().split('=',1)[1].rstrip().rstrip(';')),open(rec).read()]); s.g.wait_for_timeout(900)
    def shot(s,c,t,cam): return Image.open(io.BytesIO(base64.b64decode(s.g.evaluate('a=>__shot(...a)',[c,t,cam]).split(',')[1]))).convert('RGB')
    def len(s,c): return s.g.evaluate('c=>__len(c)',c)
    def close(s): s.b.close(); s.p.stop()
def sheet(out,rows,n,k=.5):
    P=Page(); w,h=int(W*k),int(H*k); o=Image.new('RGB',(n*w,len(rows)*h))
    for y,(c,a,z,cam) in enumerate(rows):
        z=z or P.len(c)-1
        for i in range(n):
            t=a+(z-a)*i/(n-1); m=P.shot(c,t,cam).resize((w,h)); ImageDraw.Draw(m).text((5,3),f'{c} {t:.1f}',font=f(13),fill='white'); o.paste(m,(i*w,y*h))
    o.save(out,quality=88); P.close()
