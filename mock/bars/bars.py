"""Draws the bosses' health bars, pixel by pixel. Each: a frame 208 x 24 (the bar itself lies at 13, 10 and is 182 x 5), an empty bar, a full one."""
import sys,random
from PIL import Image,ImageDraw
OUT=sys.argv[1]
h=lambda s:tuple(int(s[i:i+2],16) for i in(0,2,4))+(255,)
# K outline, 1 to 4 dark to light, a to d accents. Left half and the middle column; the rest is its mirror.
B={}
def boss(n,pal,fill,back,emblem,end,rail,deco,ticks=None,swap=None): B[n]=dict(pal=dict(zip('K1234abcdefg',pal.split())),fill=fill.split(),back=back.split(),em=emblem.strip('\n').split('\n'),end=end.strip('\n').split('\n'),rail=rail,deco=[(x,s,d.strip('\n').split('\n')) for x,s,d in deco],ticks=ticks,swap=swap)
boss('captive_fossil','2a1a10 7a6248 b39a74 dcc9a0 f8efd2 8a3a08 ff9a1e ffd87a 5a4632','ffcf6a ffac33 e88414 b85a0c 7a3608','1c100a 2a180e 24140c 1c100a 140a06','''
.K.........
K4K...KKKKK
K43K.K23433
.K43KK2K3K3
.K443K12332
..K4433K222
..KK444K122
.K2KK443K12
.K332KK4333
.KK3Kab4333
..KKKaa3324
....K22K244
....K122K43
.....K11K32
......KKK21
........K1K
.........K.''','''
...KKK..
..K343K.
.K3KK23K
.K2K.K2K
..K..K3K
KKKKK32K
.K1222K.
..KKKK..''','3421',[(34,'t','''
..K..
.K4K.
K343K'''),(60,'b','''
K232K
.K3K.
..K..'''),(74,'t','''
.K.
K4K''')])
boss('rat_king','04090f 0b2a35 13505c 1c8390 7fe9ee 0fb5c4 29dfeb c9ffff d8cdb0','4ff3f7 21cfdc 109fb4 0b6f86 07455a','02080c 05131a 040f15 030b10 020609','''
..KKK......
.K232K.....
K23a32K.KKK
K2aba2KK233
K2aba23K322
.K2a2322222
..K22332222
..K12222233
.K12Kbb2223
.K12KcbK223
..K112K1232
KK.K1112222
..KKK112KK2
KKK..K12K1K
......KKddK
.......KdKd
........K.K''','''
.KK.....
K32K.KK.
K2bKK23K
.K2222bK
..K2b2K.
.K2K22K.
K2K.KK..
.K......''','3b21',[(30,'b','''
K2K2K
K3K.K
.K...'''),(52,'t','''
...K.
.KK3K
K232K'''),(76,'b','''
K22K
.K3K
..K.''')])
boss('driftback','10180f 2f3b2c 53624a 7f9070 b9c6a0 3c6a22 6da037 a6d45a cdb98c ffd83a c8506e f08aa0','c6f2ea 86d7cc 4fb0ab 2f8088 1c5364','07151a 0c2229 0a1c22 08161b 051014','''
.....KK...KK.
....K34K.K34K
.KK.K3bKKK3bb
K34KK2333333b
K23K23333b333
.KK223KKKKKKK
KK323KK344433
K43KK33443b44
K3K2222333443
.KK2KKK222333
..K3KeeKKK233
..K23KeeK3KK3
..K223KKK33Kd
..KK22333Kddd
.KfKKK22Kdddd
.KgfffKKddddd
..KKffgfKdddd
..K2KKffffKdd
...K223KKKKKd
....KK22233KK
......KKKKKKK''','''
.....KK.
...KK32K
.KK3322K
K33222K.
K2b22K..
K1bK2K..
.KK.K2K.
.....K..''','3221',[(28,'t','''
.KK..
KbcK.
KabbK'''),(50,'b','''
KabK
.KbK
..K.'''),(72,'t','''
..KK
KKbK
KbaK''')])
boss('wreckhermit','1c0f0c 5a1c1a 8e2f28 c14d38 f0a070 3b2a1c 7a5a38 ffe08a 9fb4c4','ff9d72 ee5a3e c4322c 8c1f24 54141c','120709 1e0c0e 1a0a0c 140809 0d0505','''
......KKKKK
......KbbbK
.....KKcccc
....K4Kcccc
...K34KKKKK
..KKKKKdd4d
.K343KKK332
K34KKK..K32
K3K.K4K.K32
K33K.KKKK32
K233KKKKK32
.K2333333dd
..K2233333d
...KK222222
..K3KKKKK22
..KK3K..K22
...KKK...KK''','''
..KKKK..
.K343.K.
K34K.K3K
K33KK33K
K2333KK.
.K222K..
..KKbbK.
....KKK.''','b3b1',[(32,'t','''
KKKKK
KbabK'''),(50,'b','''
KabK
KbK.
.K..'''),(70,'t','''
.KcK.
KbbbK''')])
boss('dire_mole','14070d 3a1420 6a2536 a8485c e88fa0 b3121c ff2f3a ffb0b8 d8cdc0','ff9fb0 ee5f78 c23450 861f38 501224','0d0408 18080f 14060c 10050a 090206','''
....K.....K
...K4K...K4
...K34K..K4
.K..K34K.K3
K4K..K33KK3
K34KK.K2333
.K333KK2233
..KK3332KKK
KKK.K222KbK
4433332KKbb
KKKKK222KbK
..K33322KKK
KK33KK22233
4K.KK2233K3
KK..K33KKK3
...K4K..K34
...KK....KK''','''
KK......
KdK.KKK.
KddK222K
.KddK22K
KKKKdK2K
KddddK2K
.KKKKK2K
.....KK.''','2321',[(30,'b','''
KdKdK
KdK.K
.K...'''),(54,'t','''
..K.
.K4K
K43K'''),(74,'b','''
KbK
.K.''')])
boss('cratershear','0f0c1c 3a3352 655c86 978fbd d8d2f0 46d8ff ff6acb ffd24a e8fbff','ffffff dfe6ff b4c0ee 8390cc 535c98','07060f 0e0c1c 0c0a18 090813 05040b','''
KK.........
KdK.KKKK...
KddK3443KK.
.KddK33344K
..KddK22333
...KddK2222
.K..KddK1KK
KaK..KddKbb
KdaKKKKddKc
KaK..KddKbb
.K..KddK1KK
...KddK2222
..KddK22332
.KddK23322K
KddK2222KK.
KdK.KKKK...
KK.........''','''
.KK.....
KddKK...
.KddaKK.
..KKdda K
..KKdda K
.KddaKK.
KddKK...
.KK.....'''.replace(' ',''),'4321',[(32,'t','''
.K..
KaK.
KdaK'''),(52,'b','''
KbbK
KdbK
.KK.'''),(74,'t','''
.K.
KcK''')])
boss('crescent_ray','0a0a1e 24245a 3f3f8e 6b72c8 a9b8ff 5b3a9a 8f62d8 ffffff f3ecc4','f4f7ff c3d0ff 8f9df0 5f69c4 383f8a','05050f 0a0a1e 08081a 060614 03030b','''
.............KKK.
.............KcK.
............KcKK.
............Kc3KK
.........KKKKc3cc
.......KKccccc344
.....KKcc333dK434
....Kcc4333333333
...Kc33333d333b33
..Kc3d3b33333b3d3
.Kc333333322223bb
.Kc3b3d32KKKK2333
Kc333332KK..KK233
Kc3d332K......K23
K33332K........K3
K3332K.........K3
K332K..........K3
K22K...........K2
KKK...........K2K
.............K2K.
.............KK..''','''
...KKK..
.KKddK..
KddKK.K.
KdcK.KcK
KdcK..K.
KddKKKK.
.KKdddK.
...KKK..''','4321',[(30,'t','''
.K.
KcK
.K.'''),(48,'b','''
..KK
KK3K
K4K.'''),(68,'t','''
.K..
K4KK
K34K''')])
boss('dredge','0e0f14 2a3038 485462 74818f c2ccd2 a8280c ff6a1e ffd05a f4f4e8','ffe08a ffad3c f26a1c b8360f 6c1a0a','120604 200b06 1b0905 150604 0c0302','''
......KKKKK
....KK23333
...K2222333
..K234K2233
.K23dK.K233
.K2dK.KKKdd
K22K.KaaaKd
K2K.KaabbbK
KK.KaabbccK
K4KKaabbccc
K34KKaabbcc
.K23KKaabbb
.K1233KKaaa
..K1123dKKK
...KK112dKd
.....KKK1KK
........KK.''','''
KKKKKK..
K4322KK.
.K3KbbaK
..KKcbaK
..KKcbaK
.K3KbbaK
K4322KK.
KKKKKK..''','3b21',[(30,'t','''
..KK.
KK34K
K232K'''),(50,'b','''
K232K
KK34K
..KK.'''),(70,'t','''
.KK.
KbcK''')])
boss('toxolotl','0c1a08 23451a 3f7426 6ba83a b4e070 5a8a10 9cff3a eaffb0 e07a88','e8ff9a b4ff48 7cdc22 4c9a18 2a5c10','071004 0d1c08 0b1806 081204 050b02','''
.KK........
KbcK...KKKK
.KbbKKK3344
KK.KbK33333
cbKKbK33333
KbbbKKK3333
.KKKKcKK333
KK..KccK333
cbKKKKKK333
KbbbK222222
.KKKK2KKKKK
KK.KK2Kdddd
cbKKbK2Kddd
KKbbK.K2KKK
..KKbK.K222
KbbbK...KKK
.KKK.......''','''
.KKK....
KbbcKK..
.KKbb3K.
KKK.K33K
KcbbK33K
.KKKK2K.
KbbbKK..
.KKK....''','3421',[(28,'b','''
KbK..
KbKbK
.K.K.'''),(52,'t','''
.KK.
KcbK
KbaK'''),(74,'b','''
KbK
.K.''')])
boss('ferrox_azur','100e14 3a3c46 666a78 9aa0ae e2e6ee 9c1c1c f0402c ffb08a d8d8d8','x','0d080c 170e16 130b12 0f090f 090509','''
...KKKK....
..K3443KKKK
.K34KK43K23
K34K..K34K2
K3K.KK.K34K
K3K.K3K.K33
K23K.K3K.K3
.K23KK3KK33
..K22333K22
KKKKK2223K3
KabKK2bbK33
KKKK.K2bK33
.....K12233
......K1233
......K1KK3
.......K122
........KKK''','''
..KKKK..
.K3443K.
K34KK3K.
K3K.K3K.
K23KK2K.
.K222KK.
..KKKabK
.....KK.''','4a21',[(30,'t','''
KKKK
KabK'''),(48,'b','''
KabK
KKKK'''),(66,'t','''
.KK.
KabK
K33K''')],swap=dict(a='1c3c9c',b='2c7cf0',c='8ac4ff'))
for _n,_d in {'captive_fossil': ((62, 't', '\n......KK......KK..\n.KK..K43K...KK43K.\nK43KK4332KKK43332K\n'), (66, 'b', '\nK332KKK332KK32K\n.K3K...K3K..K2K\n..K.....K....K.\n')), 'rat_king': ((60, 't', '\n.....K......K.K..\n.K..KbK....K3K3K.\nK3KK323KKKK32b23K\n'), (62, 'b', '\nK32bKKK323KK3K..\n.K2K...K2K..KbK.\n..K.....K....K..\n')), 'driftback': ((58, 't', '\n......KK.....KKK..\n.KK..KcbK..KKcbbK.\nKabKKbbabKKabbabbK\n'), (62, 'b', '\nKabbKKKabaKKKabK\n.KbK...KbK..KbK.\n..K....KcK...K..\n........K.......\n')), 'wreckhermit': ((58, 't', '\n...KK.......KKK...\n..KccK..KKKKabbK..\nKKKbbKKKababababKK\n'), (62, 'b', '\nKabaKKKabbKKabaK\n.KKK.KKbKKK..KK.\n.....KabaK......\n......KKK.......\n')), 'dire_mole': ((60, 't', '\n....K......K.K..\n.K.KdK...KKdKdK.\nK3KK3dKKK3d3d33K\n'), (62, 'b', '\nK323KK3323KK32K\n.KbK..KbbK..K3K\n..K....KK....K.\n')), 'cratershear': ((62, 't', '\n....K.......KK..\n...KdK.K..KKddK.\nKKKaddKdKKaadddK\n'), (62, 'b', '\nKaddKKKbddKKcdK\n.KdK...KdK..KK.\n..K.....K......\n')), 'crescent_ray': ((60, 't', '\n...K.........K..\n..KcK..K...KKcK.\nKKKKKKK4KKK3444K\n'), (62, 'b', '\nK344KKK34KKK3K\n.K3K..K4K.K.K.\n..K....K.KcK..\n..........K...\n')), 'dredge': ((60, 't', '\n.....KKK.....KK..\n.KK.K343K..KK43K.\nK3bKK2b32KKK3bb2K\n'), (62, 'b', '\nK2b3KKK2bb3KK2K\n.K3K...K33K..K.\n..K.....KK.....\n')), 'toxolotl': ((60, 't', '\n.KK...K.....KK..\nKcbK.KcK..KKcbK.\nKbaaKKbaKKaabbaK\n'), (62, 'b', '\nKbaaKKKabKKabK\n.KbK..KbK..KbK\n.KcK...K....K.\n..K...........\n')), 'ferrox_azur': ((60, 't', '\n.KKK......KKKK..\nKabaK..KKK3443K.\nK3KK3KKK343KK34K\n'), (62, 'b', '\nK323KKKabbKKK3K\n.K3K...KKK..KbK\n..K..........K.\n'))}.items(): B[_n]['deco']=B[_n]['deco'][:2]+[(x,t,d.strip('\n').split('\n')) for x,t,d in _d]
W=208
def put(im,x,y,c):
    if 0<=x<W and 0<=y<24: im.putpixel((x,y),c)
def make(n,b):
    P={k:h(v) for k,v in b['pal'].items()}; S=dict(P); S.update({k:h(v) for k,v in(b['swap'] or {}).items()})
    im=Image.new('RGBA',(256,64)); X0,Y0=13,10; MID=X0+91
    both=lambda x,y,c:(put(im,x,y,P[c]),put(im,2*MID-1-x,y,S[c]))
    r=b['rail']                                                # the two rails: a line of light over a line of shade, and an outline
    for x in range(X0-2,MID):
        for y,c in((Y0-3,'K'),(Y0-2,r[0]),(Y0-1,'K'),(Y0+5,'K'),(Y0+6,r[2]),(Y0+7,'K')): both(x,y,c)
        if x%9==4: both(x,Y0-2,r[1]); both(x,Y0+6,r[3])
    for y in range(Y0-1,Y0+6):
        both(X0-3,y,'K'); both(X0-2,y,r[1] if y<Y0+2 else r[2]); both(X0-1,y,'K')
    for x,side,d in b['deco']:
        for j,row in enumerate(d):
            for i,c in enumerate(row):
                if c!='.': both(X0+x+i,(Y0-1-len(d)+j if side=='t' else Y0+6+j),c)
    e=b['end']
    for j,row in enumerate(e):
        for i,c in enumerate(row):
            if c!='.': both(X0-10+i,Y0-2+j,c)
    E=b['em']
    for j,row in enumerate(E):
        n2=len(E[0]); assert len(row)==n2,(n,j,row,len(row)); up=6+max(0,len(E)-17)//2
        for i,c in enumerate(row):
            if c!='.': 
                put(im,MID-n2+i,Y0-up+j,P[c]); put(im,MID+n2-1-i,Y0-up+j,S[c])
    rnd=random.Random(n)
    F=[h(c) for c in b['fill']] if b['fill']!=['x'] else None
    for x in range(182):
        for y in range(5):
            im.putpixel((x,24+y),h(b['back'][y]))
            if F: c=F[y]
            else:
                t=min(1,max(0,(x-70)/42)); a=['ff9a80','ff5a40','e03024','a01c1c','601018'][y]; z=['a0d0ff','58a4ff','2c74ec','1c48ac','102868'][y]; t=round(t*6)/6
                c=tuple(int(p+(q-p)*t) for p,q in zip(h(a),h(z)))
            im.putpixel((x,32+y),c)
    for _ in range(26):                                        # a little life in it: short glints and darker flecks
        x,y,l=rnd.randrange(3,176),rnd.randrange(1,4),rnd.randrange(2,6); k=rnd.choice((1.13,.87))
        for i in range(l): im.putpixel((x+i,32+y),tuple(min(255,int(v*k)) for v in im.getpixel((x+i,32+y))[:3])+(255,))
    for i in range(1,10):                                      # tenths, as before
        x=round(182*i/10)
        for y in range(5):
            for o in(24,32): im.putpixel((x,o+y),tuple(int(v*.55) for v in im.getpixel((x,o+y))[:3])+(255,))
    im.save(f'{OUT}/{n}.png'); return im
def whole(im,left):
    o=Image.new('RGBA',(W,24)); o.alpha_composite(im.crop((0,24,182,29)),(13,10)); k=int(182*left); o.alpha_composite(im.crop((0,32,k,37)),(13,10)); o.alpha_composite(im.crop((0,0,W,24))); return o
if __name__=='__main__':
    ims=[(n,make(n,b)) for n,b in B.items()]
    if len(sys.argv)>2:
        k=4; O=Image.new('RGB',(2*(W*k+24),5*(24*k+34)),(96,116,140)); d=ImageDraw.Draw(O)
        for i,(n,im) in enumerate(ims):
            x,y=i%2*(W*k+24)+12,i//2*(24*k+34); d.text((x,y+4),n,fill='white'); q=whole(im,[1,.62,.8,.45,.9,.7,.35,.85,.55,.75][i]).resize((W*k,24*k),0); O.paste(q,(x,y+24),q)
        O.save(sys.argv[2])
