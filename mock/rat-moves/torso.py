from pics import *
W=460; P=Page({k:VS[k] for k in 'NABCD'}); N={'N':'Now','A':'A: no diagonal blocks','B':'B: A, fur underneath too','C':'C: A, one narrow even belly','D':'D: B, with a rounded back in one step'}
V=[('walk',12,-60,12,9,1.4),('walk',12,40,14,9,1.4),('rake',22,20,2,9,2.1),('zigzag',55,60,-6,9,2.4),('walk',12,-140,30,9.5,1.4)]
o=Image.new('RGB',(W*len(V),(W+34)*5),(24,28,34)); d=ImageDraw.Draw(o)
for r,k in enumerate('NABCD'):
    d.text((10,r*(W+34)+5),N[k],font=f(22),fill=(255,214,140))
    for c,(clip,t,*cam) in enumerate(V): o.paste(P.shot(k,clip,t,*cam).resize((W,W)),(c*W,r*(W+34)+34))
o.save('/mnt/user-data/outputs/rat-torso-options.jpg',quality=88); P.close()
