/* draws a recording: every piece of every tick, just as the game places it */
const T=THREE,V=(x,y,z)=>new T.Vector3(x,y,z);
function img(u){const t=new T.Texture(),i=new Image();i.onload=()=>{t.image=i;t.needsUpdate=true;window.__ok=(window.__ok||0)+1};i.src=u;t.magFilter=t.minFilter=T.NearestFilter;t.generateMipmaps=false;return t}
function boxes(def,w,h,mats){const g=new T.Group();g.position.set(...def.pos);g.rotation.order='ZYX';g.rotation.set(...def.rot);g.name=def.name;
def.cubes.forEach(([u,v,x,y,z,a,b,c,d])=>{const P=[],U=[],X=[],q=(p,u0,v0,u1,v1)=>{const n=P.length/3;p.forEach(k=>P.push(...k));[[u1,v0],[u0,v0],[u0,v1],[u1,v1]].forEach(k=>U.push(k[0]/w,1-k[1]/h));X.push(n,n+1,n+2,n,n+2,n+3)};d=d||0;const x0=x-d,y0=y-d,z0=z-d,x1=x+a+d,y1=y+b+d,z1=z+c+d;
q([[x1,y0,z1],[x0,y0,z1],[x0,y0,z0],[x1,y0,z0]],u+c,v,u+c+a,v+c);q([[x1,y1,z0],[x0,y1,z0],[x0,y1,z1],[x1,y1,z1]],u+c+a,v+c,u+c+a+a,v);
q([[x0,y0,z0],[x0,y0,z1],[x0,y1,z1],[x0,y1,z0]],u,v+c,u+c,v+c+b);q([[x1,y0,z0],[x0,y0,z0],[x0,y1,z0],[x1,y1,z0]],u+c,v+c,u+c+a,v+c+b);
q([[x1,y0,z1],[x1,y0,z0],[x1,y1,z0],[x1,y1,z1]],u+c+a,v+c,u+c+a+c,v+c+b);q([[x0,y0,z1],[x1,y0,z1],[x1,y1,z1],[x0,y1,z1]],u+c+a+c,v+c,u+c+a+c+a,v+c+b);
const e=new T.BufferGeometry();e.setAttribute('position',new T.Float32BufferAttribute(P,3));e.setAttribute('uv',new T.Float32BufferAttribute(U,2));e.setIndex(X);e.computeVertexNormals();mats.forEach(m=>g.add(new T.Mesh(e,m)))});
def.kids.forEach(k=>g.add(boxes(k,w,h,mats)));return g}
class Actor{constructor(scene,M){this.s=scene;this.M=M;const t=img(M.t),g=img(M.g);
this.firm=[new T.MeshLambertMaterial({map:t,side:T.DoubleSide,alphaTest:.1})];this.hard=[new T.MeshBasicMaterial({map:t,side:T.DoubleSide,alphaTest:.1})];
this.skin=[new T.MeshLambertMaterial({map:t,side:T.DoubleSide,transparent:true,alphaTest:.02}),new T.MeshBasicMaterial({map:g,side:T.DoubleSide,transparent:true,opacity:.5,blending:T.AdditiveBlending,depthWrite:false,polygonOffset:true,polygonOffsetFactor:-1})];this.pool={}}
show(A,B,k,names){const used={};A.forEach((a,i)=>{if(a[0]<0)return;const b=B[i]&&B[i][0]===a[0]?B[i]:a,q=j=>a[j]+(b[j]-a[j])*k,name=names[a[0]],n=name.replace(/^[~!]/,''),K=this.M.m.kids[n];if(!K)return;
const P=this.pool[name]=this.pool[name]||[],c=used[name]=(used[name]||0)+1;if(P.length<c){const g=new T.Group();g.add(boxes(K,this.M.m.w,this.M.m.h,name[0]=='~'?this.firm:name[0]=='!'?this.hard:this.skin));g.traverse(o=>{o.renderOrder=name[0]=='~'?0:name[0]=='!'?1:2;o.frustumCulled=false});g.matrixAutoUpdate=false;this.s.add(g);P.push(g)}
const g=P[c-1],f=V(q(4),q(5),q(6)).normalize(),u=V(q(7),q(8),q(9));u.addScaledVector(f,-u.dot(f)).normalize();const x=u.clone().cross(f),w=q(10)*(1+i%6*.006)/16,l=q(11)*(1+i%7*.004)/16;g.visible=true;g.matrix.makeBasis(x.multiplyScalar(w),u.multiplyScalar(-w),f.multiplyScalar(-l));g.matrix.setPosition(V(q(1),q(2),q(3)));g.matrixWorldNeedsUpdate=true});
for(const n in this.pool)this.pool[n].forEach((g,i)=>{if(i>=(used[n]||0))g.visible=false})}}
