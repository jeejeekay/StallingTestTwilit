from PIL import Image,ImageDraw,ImageFont
f=lambda s,b=0:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),s)
HIDE=dict(O='32120a',o='5e200e',S='852e10',M='b04a14',L='cd6a22',H='e5924a',B='7a4a1c',b='c48a3a',g='f6d680',s='5e3a1e',d='1f0a05',t='b8a682',y='ece2c6',x='c48a3a',z='f6d680')
VOID=dict(O='120b1f',o='291b42',S='382a58',M='4d3a76',L='69519e',H='9178cb',B='17504e',b='2f9d92',g='8ce6d2',s='241a38',d='0a0612',t='2f9d92',y='8ce6d2',x='2f9d92',z='c9fff2')
V=['................','......AABB......','.....ACADDBBD...','.....ACEADDFAD..','......ACECCAAD..','.....GHAFAABD...','....FFGHIHGG....','...FCEEFHGFBD...','..FCEEEEHGAAD...','..FCEEECCGFABD..','..ACEEEEECCFBD..','..AFCEEEECCFAD..','..BAFCCCCCFAAD..','...BBAFFFAAAD...','.....BBBBBDD....','................']
W=['................','................','....AAA.........','...ABCCAAA......','..ABDEEEEDAAD...','..ACBDEEEEEEAD..','.AFCBGCDEEEDCD..','.ACFCBGBDDDBCAE.','.ABCHCCGGBBCAFEE','DCCBBHHBADDEFADE','DACBGGGHHBBHADDE','ECCCBBGGGIHADDAE','EDABBGGGHBCHDDAE','.EDACBBBHCAAAAE.','..EEEDDAAAADEE..','....EEEEEEEE....']
tr=lambda a,m:[''.join(m.get(c,c) for c in r) for r in a]
def put(a,ps):
    a=[list(r) for r in a]
    for x,y,c in ps: a[y][x]=c
    return [''.join(r) for r in a]
one=tr(V,dict(A='o',B='O',C='M',D='O',E='L',F='S',G='B',H='b',I='g')); one=put(one,[(5,10,'H'),(5,9,'H'),(6,9,'H')])
two="""......ssss......
.....s....s.....
....s.ooOO.s....
....soMoSSOs....
....s.oMLSO.s...
....sBbgbBB.s...
...BoSMLMSSoB...
..oSMLLLMMSSoO..
..oMLLHLLMMSSO..
..oMLHLLLMMSSO..
..oMLLLLMMMSSO..
..oSMLLMMMSSoO..
...oSMMMSSSoO...
....OoooooOO....
................
................""".split('\n')
three="""................
....oooooooo....
...oLLHHLLMMo...
..oLHHLLLLMMSo..
..oLLLLLLMMMSO..
.ooLLLLLMMMSSOO.
.oSoLLLMMMSSOSO.
.oMSooLMMSOOSSO.
.oLMSSObgOSSSSO.
.oLLMMObBOMMSSO.
.oLHLLMOOMMMSSO.
.oLLLLMMMMMSSSO.
.oSMMLMMMMSSSoO.
..ooSSSSSSSSOO..
....OOOOOOOO....
................""".split('\n')
four=tr(W,dict(A='o',B='M',C='S',D='O',E='d',F='B',G='L',H='b',I='g'))
fourh=put(four,[(8,3,'y'),(9,3,'y'),(8,4,'t'),(9,4,'y'),(10,4,'t'),(7,4,'x'),(6,4,'z'),(7,5,'x')])
fourv=put(four,[(7,4,'x'),(8,4,'z'),(9,4,'x'),(6,5,'x'),(7,5,'z'),(8,5,'z'),(9,5,'z'),(10,5,'x'),(8,6,'x'),(9,6,'x'),(9,2,'x'),(7,1,'z')])
five="""................
....oo.oo.oo....
...oMLoMSoSSO...
....oMLMMSSO....
.....BbggbB.....
....oSMMSSSt....
...oMLLMMSSyo...
..oMLLLLMMSySO..
..oLLHLLLMMtSO..
..oLHHLLLMMgSO..
..oLLHLLMMMSSO..
..oMLLLMMMSSSO..
..oSMMMMMSSSoO..
...ooSSSSSSoO...
.....OOOOOO.....
................""".split('\n')
D=[('1  The bundle, in tough hide',one,one),('2  With a shoulder strap',two,two),('3  Flap and button',three,three),('4  Open, like the old bundle',fourh,fourv),('5  Drawstring',five,five)]
def img(a,p):
    m=Image.new('RGBA',(16,16))
    for y,r in enumerate(a):
        assert len(r)==16,(len(r),r)
        for x,c in enumerate(r):
            if c!='.': h=p[c]; m.putpixel((x,y),(int(h[:2],16),int(h[2:4],16),int(h[4:],16),255))
    return m
if __name__=='__main__':
    S=13; RH=16*S+54; o=Image.new('RGB',(900,86+RH*5+230),(58,62,72)); d=ImageDraw.Draw(o)
    d.text((20,12),'Satchels, from the vanilla bundle',font=f(27,1),fill='white')
    for x,t in((60,'Hide Satchel'),(330,'Void Satchel'),(610,'In the inventory')): d.text((x,54),t,font=f(17),fill=(200,206,220))
    def slot(x,y,m,k=3):
        d.rectangle((x,y,x+18*k-1,y+18*k-1),fill=(139,139,139)); d.rectangle((x,y,x+18*k-1,y+k-1),fill=(55,55,55)); d.rectangle((x,y,x+k-1,y+18*k-1),fill=(55,55,55)); m=m.resize((16*k,16*k),0); o.paste(m,(x+k,y+k),m)
    for i,(n,a,b) in enumerate(D):
        y=86+i*RH; d.rounded_rectangle((10,y,890,y+RH-10),10,fill=(74,79,91)); d.text((22,y+6),n,font=f(18,1),fill='white')
        for x,m in((50,img(a,HIDE)),(320,img(b,VOID))): z=m.resize((16*S,16*S),0); o.paste(z,(x,y+34),z)
        slot(620,y+70,img(a,HIDE)); slot(690,y+70,img(b,VOID)); slot(620,y+145,img(a,HIDE),2); slot(690,y+145,img(b,VOID),2)
    y=86+5*RH; d.text((22,y),'For comparison: now, and the vanilla bundle',font=f(16),fill=(200,206,220)); T='/home/claude/quicreate/src/main/resources/assets/quicreate/textures/item/'
    for i,p in enumerate((T+'hide_satchel.png',T+'void_satchel.png','/tmp/sat/bundle.png','/tmp/sat/bundle_filled.png')): m=Image.open(p).convert('RGBA').resize((160,160),0); o.paste(m,(30+i*210,y+36),m)
    o.save('/mnt/user-data/outputs/satchel-mockups.png')
