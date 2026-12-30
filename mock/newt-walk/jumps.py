import json,math
D=json.load(open('r.json')); N=D['names']
for c in ['walk0','walk1','walk2','walk3','speeds1','speeds2','speeds3','C1','C2','C3']:
    ser=[]
    for fr in D['clips'][c]:
        d={};cnt={}
        for p in fr:
            if p[0]<0 or N[p[0]][0] in '!~': continue
            n=N[p[0]]; cnt[n]=cnt.get(n,0)+1; d[n+str(cnt[n])]=p[1:4]
        ser.append(d)
    out={}
    for i in range(1,len(ser)-1):
        for k in ser[i]:
            if k in ser[i-1] and k in ser[i+1]: out.setdefault(k,[]).append((math.dist([ser[i+1][k][j]-ser[i][k][j] for j in range(3)],[ser[i][k][j]-ser[i-1][k][j] for j in range(3)]),i))
    print(c,[(k,round(a,2),i) for a,k,i in sorted(((max(v)[0],k,max(v)[1]) for k,v in out.items()),reverse=True)[:5]])
