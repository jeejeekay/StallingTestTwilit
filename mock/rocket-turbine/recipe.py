import sheet
from sheet import *
from turbo import *
I['H']=('Heat Pipe',solid(lambda m:m.box((-4,-4,-8),(4,4,8),'n:hside',ends='n:hend'),5))
src='/mnt/user-data/outputs/turboshaft-versions.png';a=Image.open(src).convert('RGB').crop((0,0,1300,2360));W=Image.new('RGB',(1300,2660),(47,50,58));W.paste(a,(0,0));d=ImageDraw.Draw(W);y=2360
ff=lambda s,b=True:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
d.rectangle((0,y,1300,y+3),fill=(100,105,118));d.text((24,y+16),'Recipe, Mechanical Crafters',font=ff(30),fill='white')
r=['KKPKK','SFEFH','KKCKK'];c=66
for i,row in enumerate(r):
    for j,q in enumerate(row):
        X,Y=30+j*c,y+74+i*c;d.rectangle((X,Y,X+c-3,Y+c-3),fill=(139,139,139),outline=(55,55,55),width=2);ic=I[q][1].resize((56,56),0);W.paste(ic,(X+4,Y+4),ic)
for i,(q,n) in enumerate(Counter(''.join(r)).most_common()):
    X,Y=420+i//4*440,y+74+i%4*50;ic=I[q][1].resize((42,42),0);W.paste(ic,(X,Y),ic);d.text((X+54,Y+7),f'{n}  {I[q][0]}',font=ff(23,False),fill=(225,227,233))
W.save(src)
