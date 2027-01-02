from real import *
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',30)
R=[('1  Plain calorite',('red',)*4),('2  Sooty towards the flame',('red','red','soot','soot')),('3  Dark steel cage',('dark',)*4)]
W=Image.new('RGB',(1300,1740),(47,50,58));d=ImageDraw.Draw(W)
for i,(n,c) in enumerate(R):
    d.text((24,i*580+14),n,font=f,fill='white');d.text((660,i*580+14),'Off',font=f,fill=(170,174,184))
    for j,(h,y) in enumerate((('cryo',-112),('off',-112))): W.paste(render(scene(c,h),.03,SP,y,22,(645,520),k=11.6),(5+j*645,i*580+55))
W.save('/mnt/user-data/outputs/turbine-5c-cryo-and-off.png')
