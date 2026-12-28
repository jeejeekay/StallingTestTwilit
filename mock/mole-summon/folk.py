"""Where those who are called are, and the earth that flies, at any moment of a clip."""
import json,math,random
R=json.load(open('r1.json')); N=R['names']; PREY=(0,0,9.5)
def hands(c,t):
    F=R['clips'][c]; i=min(len(F)-1,int(t)); j=min(len(F)-1,i+1); g=t-i; o=[]
    for s in (0,1):
        A,B=[[a for a in F[q] if a[0]>=0 and N[a[0]]=='hand'][s] for q in (i,j)]; o.append([A[m]*(1-g)+B[m]*g for m in range(1,10)])
    return o                                             # place, point, back
def lands(c,s,t0):                                       # the tick this hand comes down after t0
    ys=[(hands(c,t0+k)[s][1],t0+k) for k in range(0,6)]; y=min(ys)[0]; return next(t for q,t in ys if q<y+.12)
E=lambda p:(lambda q:q*q*(3-2*q))(max(0,min(1,p)))
toP=lambda x,z:math.atan2(PREY[0]-x,PREY[2]-z)
def arc(a,b,p,h): return [a[0]+(b[0]-a[0])*p,a[1]+(b[1]-a[1])*p+4*h*p*(1-p),a[2]+(b[2]-a[2])*p]
def walk(x,z,since,v=.07):
    d=math.hypot(PREY[0]-x,PREY[2]-z); go=max(0,min(d-1.5,since*v)); return x+(PREY[0]-x)*go/d,z+(PREY[2]-z)*go/d
DR=[(lands('drum',s,8+12+b),s) for b,s in ((1,0),(8,1),(15,0),(22,1))]
SP=[(-3.4,8.2),(3.3,7.4),(-2.6,12.0),(3.6,11.4)]
S0=20; ST=[(1.7,5.3),(-1.7,5.3),(3.4,4.9),(-3.4,4.9)]; SL=S0+27; SE=[(1.9,8.3),(-1.9,8.3),(3.0,9.8),(-3.0,9.8)]
strung=lambda t:.27*E((t-1)/4)+.27*E((t-8)/4)+.46*E((t-15)/5)
H0=22; HR=H0+9; HF=(H0+23,H0+24); HL=[(1.7,8.0),(-1.9,8.6)]; HC=[(H0+26,1.6,3.9),(H0+30,-1.6,3.9)]
def held(t,s):
    p=hands('haul',t)[s]; q=[p[m]+p[3+m]*1.75-p[6+m]*.55 for m in range(3)]; w=p[3:6]; return q,w
def folk(c,t):
    o=[]
    if c=='drum':
        for (b,s),(x,z) in zip(DR,SP):
            b+=1; k=(t-b)/11
            if k<0: o.append([x,-2,z,0,0,0,0]); continue
            y=-1.5+1.5*min(1,k*2.6)+(1.5*math.sin(math.pi*k) if k<1 else 0); X,Z=walk(x,z,max(0,t-b-11)); o.append([X,y+(.06*abs(math.sin(t*.7)) if k>1 else 0),Z,toP(x,z),0,0,(2.6*(1-k)+1.1*k) if k<1 else 1.1+.25*math.sin(t*.7)])
    if c=='strings':
        for i,((x,z),e) in enumerate(zip(ST,SE)):
            a=t-S0-1.2; up=strung(a) if a>0 else 0; y=-1.7+2.5*up; k=(t-SL-(i%2)*.7)/9; sw=.22*math.sin(t*.45+i*1.7)*min(1,up*2)
            if k<=0: o.append([x+sw*.6,y,z,toP(x,z),.35*up,sw,.1])
            else:
                q=arc((x+sw*.6,y,z),(e[0],0,e[1]),min(1,k),.9); X,Z=walk(e[0],e[1],max(0,t-SL-9)) if k>1 else (q[0],q[2]); o.append([X,q[1],Z,toP(*e),.35*(1-min(1,k*2)),sw*(1-min(1,k)),2.4 if k<1 else 1.1])
    if c=='haul':
        for s in (0,1):
            e=HL[s]
            if t<HR-1: o.append([0,-2,0,0,0,0,0])
            elif t<HF[s]:
                q,w=held(t,s); o.append([q[0],q[1]-.7,q[2],toP(q[0],q[2]),math.atan2(w[2],max(.2,w[1]))*.7,.25*math.sin(t*1.3+s),2.6+.4*math.sin(t*1.7+s*2)])
            else:
                q,w=held(HF[s],s); k=(t-HF[s])/9; q=arc((q[0],q[1]-.7,q[2]),(e[0],0,e[1]),min(1,k),1.0); X,Z=walk(e[0],e[1],t-HF[s]-9) if k>1 else (q[0],q[2]); o.append([X,q[1],Z,toP(*e),1.0*(1-min(1,k))*(k<1),0,2.8 if k<1 else 1.1])
        for b,x,z in HC:
            k=(t-b)/10; X,Z=walk(x,z,max(0,t-b-8),.13); o.append([X,-1.7+1.7*E(k),Z,toP(x,z),.5*(1-E(k)),0,2.4*(1-E(k))+1])
    return o
def burst(o,t,b,x,z,n,v,seed):
    a=t-b
    if a<0 or a>14: return
    r=random.Random(seed)
    for i in range(n):
        d=r.random()*6.283; q=v*(.3+.7*r.random()); u=v*(1.2+1.6*r.random()); y=.05+u*a-.05*a*a
        if y>0: o.append([x+math.cos(d)*(.35+q*a*.8),y,z+math.sin(d)*(.35+q*a*.8),.1+.14*r.random(),d])
def dust(c,t):
    o=[]
    if c=='drum':
        for i,((b,s),(x,z)) in enumerate(zip(DR,SP)): h=hands(c,b)[s]; burst(o,t,b,h[0]+h[3]*1.2,h[2]+h[5]*1.2,34,.2,i); burst(o,t,b+1,x,z,40,.17,9+i)
    if c=='strings':
        for i,(x,z) in enumerate(ST):
            for j,a in enumerate((1,8,15)): burst(o,t,S0+a+1,x,z,12+8*j,.09+.03*j,i*7+j)
            burst(o,t,SL+9,*SE[i],10,.09,60+i)
    if c=='haul':
        for s,x in ((0,1.6),(1,-1.6)):
            burst(o,t,H0-5,x,4.0,34,.17,s); burst(o,t,H0+2,x,4.0,12,.1,4+s); burst(o,t,H0+6,x,4.0,12,.1,6+s); burst(o,t,HR+.5,x,4.0,60,.24,2+s); burst(o,t,HF[s]+9,*HL[s],22,.13,20+s)
        for i,(b,x,z) in enumerate(HC): burst(o,t,b,x,z,18,.12,30+i)
    return o
