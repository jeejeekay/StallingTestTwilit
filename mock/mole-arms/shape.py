"""The mole with other arms: model2.js"""
import sys,json; sys.path[:0]=['/home/claude/quicreate/tools/bosses','/home/claude/work/mole']
import bestiary; from model import parse
import io,base64
def b64(im): b=io.BytesIO(); im.save(b,'PNG'); return 'data:image/png;base64,'+base64.b64encode(b.getvalue()).decode()
def slim(m):
    R=m.root; K={k.name:k for k in R.kids}; F='mole'
    u=K['upper']; u.cubes=[]; u.kids=[]; u.box(-5.5,-5.5,-24,11,11,28,F).part('up_t',(0,0,-5),(0,0,45)).box(-5.5,-5.5,-7,11,11,15,F)
    f=K['fore']; f.cubes=[]; f.kids=[]; f.box(-5,-5,-22.5,10,10,25,F).box(-6.5,-6.5,-11,13,13,12.5 and 13,F,'cult_hood')
    for k in K['chest'].kids:
        if k.name in('ch_sl','ch_sr'):
            s=1 if k.name=='ch_sl' else -1; k.at=(s*19.5,-1,-4); k.rot=(0,0,s*8); k.cubes=[]; k.box(-6,-9,-10,12,18,17,F,'cult_hem')
if __name__=='__main__':
    m=bestiary.dire_mole(); slim(m); m.pack(); t,g=m.paint(); open('model2.js','w').write('window.MODEL='+json.dumps(dict(m=parse(m.java('x','X')),t=b64(t),g=b64(g)),separators=(',',':'))+';'); print(m.used,m.size)
