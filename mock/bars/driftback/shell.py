"""Versions of the Driftback's emblem, after the first one (shell over the head), in the colours of its model: python3 driftback/shell.py <outdir> <preview.png>   (from mock/bars)"""
import sys,os
from PIL import Image,ImageDraw
OUTD,PRE=sys.argv[1:3]; sys.argv=['bars.py',OUTD]; sys.path.insert(0,'.'); os.makedirs(OUTD,exist_ok=True)
import bars as M
PAL=dict(K='14181a',**{'1':'3b4244','2':'586062','3':'7c8583','4':'a3ada7'},w='d2dcd4',a='46592a',b='6f8c3c',c='93b052',D='eadfc2',d='c4b896',s='857c62',y='ffc23a',o='c9780f',q='8e3048',p='d9607c',P='f590a4',e='ffd0c8',n='1a1424')
V={'A': (1, '''........KKKKK
......KK4w344
....KK3bK4434
...K4bcK33K33
..K43bbK34433
..K3K33K3K222
.K322KK2KK2KK
.K2222K22K333
.KK111K12K222
KKKKKKKKKKKKK
KDKKKK3444w44
KddK.K3KK34w3
KdsK.KyoKK344
.KK.KK33223n4
.....K2K23KDD
......KK2KsdD
........KKsdD
.........KKsd
...........Ks
...........KK'''), 'B': (1, '''.........KK...K
........KDKKKKD
...KK..K4d34w44
..KDKKK344K3443
..KdK33bbK34433
...K33bcbK3K333
.KKK3bbaK22K222
KDDK33aK2222KKK
.KdK22K2222K333
..KKKKKKKKKKKKK
.KDK111KK344w44
KDdK11K3KKK344w
KddKKKK2yoKK344
KdsK..K22KK3n33
.KK...K3322K1KK
......K2332KKDD
.......K223KsdD
........K22KsdD
.........KKKsdd
............Ksd
.............Ks
.............KK'''), 'C': (1, '''........KK...KKKK
.......KDKKKKcbcc
....KKKKdcbccbbbb
...KDKcbbbabbabbb
...KdcbabKabaKaba
.KKKabaK3K3aK4K34
KDDK3K33K44K4443K
.KdK333K3333K3333
..KK222K2222K2222
.KKKKKKKKKKKKKKKK
.K434K111KK344w44
.K333K11K3KKK344w
.KDKDKDKK2yoKK344
.KdKdKdKK22KK3n33
..K.K.K.K3322K1KK
........K2332KKsD
.........K223KsdD
..........K22KsdD
...........KKKsdd
..............Ksd
...............Ks
...............KK'''), 'D': (1, '''...........KKKKKK
........KKKcbccbc
......KKcbcbbbbcb
....KKcbbbabbabbb
...KcbbabKabaKaba
..K4abaKaK3aK4K34
.K433K3K33K4443K4
KD33K333K3333333K
KdDK222K2222222KK
.KKKKKKKKKKKKKKKK
.K434K1111K3444w4
.K333K1111K3KK34w
.KDKDKDKKKKyoKK34
.KdKdKdK..K33K3n3
..K.K.K...K2332KD
...........K22KdD
............KKKdD
..............Ksd
...............Ks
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
