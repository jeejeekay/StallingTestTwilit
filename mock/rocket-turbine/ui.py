from PIL import Image,ImageDraw,ImageFont
S=4;F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf',8*S)
G=(170,170,170);D=(85,85,85);W=(255,255,255);GR=(85,255,85);AQ=(85,255,255);BL=(85,85,255);GO=(255,170,0);DR=(170,0,0);DG=(0,170,0);RE=(255,85,85)
def panel(title,lvl,fuel,heat,rows):
    w,h=200*S,126*S;im=Image.new('RGB',(w,h),(74,80,92));d=ImageDraw.Draw(im)
    d.rectangle((3*S,3*S,w-3*S,h-3*S),fill=(20,8,24));d.rectangle((4*S,4*S,w-4*S,h-4*S),outline=(62,28,140),width=S)
    y=9*S
    def line(parts,ind=0):
        nonlocal y;x=(10+ind*6)*S
        for s,c in parts: d.text((x+S//2+1,y+S//2+1),s,font=F,fill=tuple(v//4 for v in c));d.text((x,y),s,font=F,fill=c);x+=d.textlength(s,font=F)
        y+=12*S
    def bar(name,n,lim):
        nonlocal y;d.text((16*S,y),name,font=F,fill=G);x=92*S
        e=16*S+d.textlength(name,font=F)+3*S
        while e<x-3*S: d.rectangle((e,y+8*S,e+S-1,y+9*S-1),fill=D);e+=4*S
        for i in range(10):
            c=DG if i<min(n,lim) else GR if i<n else DR if i<max(fuel,heat) else D
            d.rectangle((x+i*6*S,y+2*S,x+i*6*S+3*S,y+9*S),fill=c)
        y+=12*S
    line([('Turbine Status:  ',W),(lvl,GR if lvl!='Passive' else GO)]);l=min(fuel,heat)
    bar('Fuel',fuel,l);bar('Heat removal',heat,l);y+=4*S
    for r in rows: line(*r)
    return im
a=panel('', 'Max',10,10,[([('Fuel input rate',G)],0),([('5 mB',BL),(' / 5 mB per Tick',D)],1),([('Heat taken away',G)],0),([('1,000 °T',GO),(' / 1,000 °T per second',D)],1),([('Capacity Provided',G)],0),([('131,072su',AQ),(' at 128 RPM',D)],1)])
b=panel('','Lvl 4',10,4,[([('Fuel input rate',G)],0),([('5 mB',BL),(' / 5 mB per Tick',D)],1),([('Heat taken away',G)],0),([('400 °T',RE),(' / 1,000 °T per second',D)],1),([('Capacity Provided',G)],0),([('52,428su',AQ),(' at 128 RPM',D)],1)])
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30)
o=Image.new('RGB',(860,2*126*S+170),(47,50,58));d=ImageDraw.Draw(o)
for i,(p,s) in enumerate(((a,'Running well'),(b,'Too few heat pipes: heat holds it back'))):
    y=i*(126*S+85);d.text((30,y+24),s,font=f,fill='white');o.paste(p,(30,y+78))
o.save('/mnt/user-data/outputs/turbine-goggles-readout.png')
