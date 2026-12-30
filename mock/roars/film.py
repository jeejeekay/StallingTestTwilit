import sys,io,subprocess
from PIL import Image,ImageDraw,ImageFont
d=sys.argv[1]; f=lambda s:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',s)
L=[('fossil','Captive Fossil','crown round the frill'),('rat','Sculk Rat King','rings of a shriek'),('turtle','Driftback','flat sheet from the beak'),('crab','Wreckhermit','claw, claw, claw'),('mole','Dire Mole','star off its nose'),('shear','Cratershear','turning drill'),('ray','Crescent Ray','crescents off the wings'),('newt','Toxolotl','out of its gills'),('rams','Ferrox and Azur','off both horns'),('dredge','The Dredge','three jets between the jaws')]
W,H=640,360
def cell(t,v,i): return Image.open(f'{d}/roar_{t}_{v}_{i:02d}.jpg').convert('RGB').resize((W,H))
def frame(k,t,n,own,i):
    o=Image.new('RGB',(W,2*(H+36)+44),(20,20,24)); q=ImageDraw.Draw(o); q.text((12,8),f'{k}  {n}',font=f(24),fill='white')
    for v,s in ((1,'A  Cone from the mouth'),(2,'B  '+own[0].upper()+own[1:])):
        y=44+(v-1)*(H+36); q.text((12,y+6),s,font=f(18),fill=(255,205,120)); o.paste(cell(t,v,i),(0,y+36))
    return o
p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','image2pipe','-framerate','10','-c:v','mjpeg','-i','-','-r','20','-c:v','libx264','-pix_fmt','yuv420p','-crf','22','-movflags','+faststart','/mnt/user-data/outputs/boss-roars.mp4'],stdin=subprocess.PIPE)
S=Image.new('RGB',(4*480,5*306),(20,20,24)); q=ImageDraw.Draw(S)
for k,(t,n,own) in enumerate(L):
    r=range(24) if t!='dredge' else range(12,42)
    F=[frame(k+1,t,n,own,i) for i in r]
    for _ in range(2):
        for x in F:
            b=io.BytesIO(); x.save(b,'JPEG',quality=93); p.stdin.write(b.getvalue())
    best=dict(turtle=15,dredge=21,shear=13).get(t,11)
    for v in (1,2):
        x=(k%2*2+v-1)*480; y=k//2*306; S.paste(cell(t,v,best).resize((476,268)),(x,y+34)); q.text((x+8,y+8),f'{k+1}{"AB"[v-1]}  {n}',font=f(17),fill='white')
p.stdin.close(); p.wait(); S.save('/mnt/user-data/outputs/boss-roars.png')
