import sys; sys.path.insert(0,'/tmp/sat')
from draw import *
# own drawing: open pouch, rim, dark mouth, cord round the belly
base="""................
................
....ooooooo.....
..ooLMMLLMMoo...
.oLMSddddddSMo..
.oMSddddddddSO..
.oSLSSddddSSMSO.
.obMLLMMMMMSSBO.
oMbbMLLLMMSBbSSO
oLLMbbbbBbbBSSSO
oLHLLMbgbMMMSSSO
oLHHLLMbMMMMSSOO
oMLLLLbBMMMSSSO.
.oSMMMMMMMSSSOO.
..OoSSSSSSSOOO..
....OOOOOOOO....""".split('\n')
hide=put(base,[(8,2,'y'),(9,1,'y'),(9,2,'y'),(8,3,'y'),(9,3,'t'),(8,4,'y'),(9,4,'t'),(8,5,'t'),(4,3,'z'),(5,3,'x'),(5,4,'x'),(4,4,'x'),(5,5,'B')])
void=put(base,[(5,4,'x'),(6,4,'z'),(7,4,'z'),(8,4,'z'),(9,4,'x'),(5,5,'B'),(6,5,'x'),(7,5,'z'),(8,5,'x'),(9,5,'B'),(7,3,'x'),(8,2,'x'),(6,1,'z'),(9,0,'x'),(7,6,'x')])
A,B=img(hide,HIDE),img(void,VOID)
A.save('/tmp/sat/hide_satchel.png');B.save('/tmp/sat/void_satchel.png')
o=Image.new('RGB',(1000,560),(139,139,139))
for i,(n,m) in enumerate(((0,A),(1,B),(2,img(fourh,HIDE)),(3,img(fourv,VOID)))):
    z=m.resize((240,240),0); o.paste(z,(i*250,10),z); z=m.resize((48,48),0); o.paste(z,(i*250+20,300),z)
o.save('/tmp/sat/cmp.png')
