import re,json,base64,sys
Q='/home/claude/quicreate/src/main/'; M=Q+'java/IGoByJake/quicreate/boss/client/model/'; TX=Q+'resources/assets/quicreate/textures/entity/boss/'
def parse(s):
    parts={'root':dict(name='root',cubes=[],kids=[],pos=[0,0,0],rot=[0,0,0])}
    for m in re.finditer(r'(?:PartDefinition (\w+) = )?(\w+)\.addOrReplaceChild\("(\w+)", CubeListBuilder\.create\(\)(.*?), PartPose\.(offset|offsetAndRotation)\(([^)]*)\)\);',s,re.S):
        v,par,name,cubes,_,pose=m.groups(); f=[float(x.strip().rstrip('F')) for x in pose.split(',')]
        c=[]
        for a,b,box in re.findall(r'\.texOffs\((\d+), (\d+)\)\.addBox\(((?:[^()]|\([^)]*\))*)\)',cubes):
            d=re.search(r'CubeDeformation\(([\d.]+)F',box); n=[float(x.strip().rstrip('F')) for x in box.split(',')[:6]]; c.append([int(a),int(b)]+n+[float(d.group(1)) if d else 0])
        p=dict(name=name,cubes=c,kids=[],pos=f[:3],rot=f[3:] or [0,0,0]); parts[par]['kids'].append(p)
        if v: parts[v]=p
    w,h=re.search(r'LayerDefinition\.create\(mesh, (\d+), (\d+)\)',s).groups()
    return dict(w=int(w),h=int(h),kids={p['name']:p for p in parts['root']['kids']})
b=lambda f:'data:image/png;base64,'+base64.b64encode(open(f,'rb').read()).decode()
def model(geo,tex): return dict(m=parse(open(M+geo+'Geometry.java').read()),t=b(TX+tex+'.png'),g=b(TX+tex+'_glow.png'))
if __name__=='__main__': open('model.js','w').write('window.MODEL='+json.dumps(model('DireMole','dire_mole'),separators=(',',':'))+';')
