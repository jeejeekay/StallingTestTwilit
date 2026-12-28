import sys,clip
r=clip.run(sys.argv[1],sys.argv[2],[sys.argv[3]])[sys.argv[3]]
for i,x in enumerate(r):
    b={k:round(v,2) for k,v in x.items() if v>.1}
    if b: print(i,b)
