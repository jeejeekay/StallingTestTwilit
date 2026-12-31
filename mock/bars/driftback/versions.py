"""Versions of the Driftback's emblem, after its model: python3 driftback/versions.py <outdir> <preview.png>   (from mock/bars)"""
import sys,os
from PIL import Image,ImageDraw
OUTD,PRE=sys.argv[1:3]; sys.argv=['bars.py',OUTD]; sys.path.insert(0,'.'); os.makedirs(OUTD,exist_ok=True)
import bars as M
PAL=dict(K='14181a',**{'1':'3b4244','2':'586062','3':'7c8583','4':'a3ada7'},w='d2dcd4',a='46592a',b='6f8c3c',c='93b052',D='eadfc2',d='c4b896',s='857c62',y='ffc23a',o='c9780f',q='8e3048',p='d9607c',P='f590a4',e='ffd0c8',n='1a1424')
V={'1 shut':(1,'''
........KKKKKK
......KK4w4434
....KK33344w43
..KK4433333444
.K44KKKKK23344
K33KoyyKK22344
K23KKoyyK12n33
K2332KKK112n3K
K322332111KKKD
K232233211KDDD
K2232222KKDDdd
KK112222KDdddd
.KKKK112KKdddd
.K33KKKKK1Kddd
.K2333332KKKdd
..K22333222Kds
...K1222222KKs
....KK112222KK
......KKK11222
.........KKKKK'''),'2 open':(1,'''
......KKKKKK
....KK4w4434
..KK33223344
.K33KKKKKKKK
KK234433w434
K3KKK2334433
K1oyyK23n334
K2KoyK22nKKK
K22KKK12KDDD
K3222K1KKDdd
K22321KKKddd
K1221KqqKKdd
.K11KqqqqKsd
.KKKKqqpqqKK
.K3KqqpppPPe
.K32KqpppPee
.K23KqppppPe
..K22KqppppP
..K123KKqppp
...K1223KKKK
....KK12KDDD
......KK1Ksd
........KKKK'''),'3 side':(0,'''
.......................KKKKK
....................KKK44w43KK
................KKKK3344433K43KK
...........KKKKK433333222KK4433K
.......KKKK444w433322KKKK443322K
.....KK443344333222KK33443322KK
....K44333332222KKKK22332211K3K
....Kn33322222KK2KoyKyoK11KK443K
...KKK33222111K22KoyKyoK2K334433K
..KDDDK2222111122KKKKKKK2344332K
.KDDddK221111111222222223333322K
.KDddsK1111KKKK11222122233322221K
.KDdsKK11KKqqqqKKK111222332222211K
.KddK.KKKqqqqqqqqqKK11122222211KK
.KdsK..KqqqppppppqqqK1112221KK
..KsK.KKppeePPppppqqqKKKKKKK11K
..KK.KKPPePPppPPpppqqK2221K11K
...KDDKKPPPPPpppKKKKK32221KK
..KDdddK3KKKKKKK33433322KK
...KKdsK23333433322222KK
.....KKKK112222111KKKK
.........KKKKKKKKK'''),'4 above':(1,'''
...............KK
..............KDD
.............K33D
............Ky344
............K3343
..KKK...KKKKKK233
.KD33KKKD3D3DKKKK
KD3343KD3343K4444
KKD332KD344K34w44
.KKK3KD344K334433
....KKD3bbK223333
.....KDbcbbKKKKKK
....KD3abbKbcb444
.....KD3aKabbb433
....KD3344Kaa3332
..KKKKD3333KKKKKK
.KD333KD3bbK34444
KD33KKKKDabbK3333
KKKK...KKD3aaK222
.........KKD3DKD3
...........KK.KKK
...............K3
...............KK''')}
base=dict(M.B['driftback']); pal=dict(base['pal'])
for k,v in dict(K='14181a',**{'1':'3b4244','2':'586062','3':'7c8583','4':'a3ada7'}).items(): pal[k]=v
base['pal']=pal; base['em']=['K']; mid=13+91
ims=[]
for n,(mir,t) in V.items():
    im=M.make('driftback',base); rows=t.strip('\n').split('\n'); wide=max(map(len,rows)); y0=max(0,(24-len(rows))//2)
    for j,r in enumerate(rows):
        for i,c in enumerate(r.ljust(wide,'.')):
            if c=='.': continue
            x=mid-wide+i if mir else mid-wide//2+i
            for xx in ((x,2*mid-1-x) if mir else (x,)): im.putpixel((xx,y0+j),M.h(PAL[c]))
    im.save(f'{OUTD}/driftback_{n[0]}.png'); ims.append((n,im))
if os.path.exists(OUTD+'/driftback.png'): os.remove(OUTD+'/driftback.png')
O=Image.new('RGB',(1500,4*250+20),(96,116,140)); d=ImageDraw.Draw(O)
for i,(n,im) in enumerate(ims):
    q=M.whole(im,[1,.8,.6,.9][i]); y=20+i*250
    d.text((20,y),n[0],fill='white',font_size=44); a=q.resize((208*5,120),0); O.paste(a,(70,y+50),a)
    z=q.crop((mid-19,0,mid+19,24)).resize((38*9,24*9),0); O.paste(z,(1140,y+4),z)
O.save(PRE)
