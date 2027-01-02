from real import *
W=Image.new('RGB',(1300,1100),(47,50,58))
for i,(h,y) in enumerate((('cryo',-112),('off',-112),('cryo',-62),('fuel',-135))): W.paste(render(scene(('sturdy',)*4,h),.03,SP,y,22,(645,540),k=11.6),(5+i%2*645,i//2*550+5))
W.save('/mnt/user-data/outputs/turbine-5c-sturdy.png')
