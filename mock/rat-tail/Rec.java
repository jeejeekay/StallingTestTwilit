package IGoByJake.quicreate.boss.rat;
import IGoByJake.quicreate.boss.body.Gait;
import net.minecraft.world.phys.Vec3; import net.minecraft.util.Mth; import java.util.*; import java.io.*;
public class Rec {
  static StringBuilder o=new StringBuilder(); static Gait b; static Vec3 at,prey=Vec3.ZERO; static double yaw,look,age,face; static int side; static List<String> names=new ArrayList<>();
  static List<String> root=new ArrayList<>();
  static String r(double v){return String.valueOf(Math.round(v*1000)/1000.0);}
  static double to(Vec3 p){Vec3 d=p.subtract(at);return Math.toDegrees(Math.atan2(-d.x,d.z));}
  static void turn(Vec3 p,double most){yaw+=Mth.clamp(Mth.wrapDegrees(to(p)-yaw),-most,most);}
  static void tick(String m,int st,double t,double n,boolean looks){ RatPoses.cue(b,m,st,t,n,false,false,side,age); double w=looks?Mth.clamp(Mth.wrapDegrees(to(prey)-yaw),-85,85):0; look+=(w-look)*.35; b.tick(at,(float)yaw,(float)look,(x,z,y)->0); age++;
    o.append("["); RatBones.place(b.now,age,.8,(name,p,f,u,w2,a,g)->{ int i=names.indexOf(name); if(i<0){names.add(name);i=names.size()-1;} o.append("[").append(i); for(double v:new double[]{p.x,p.y,p.z,f.x,f.y,f.z,u.x,u.y,u.z,w2,a,g}) o.append(',').append(r(v)); o.append("],"); }); o.setLength(o.length()-1); o.append("],"); }
  static void idle(int n){for(int i=0;i<n;i++)tick("",0,0,0,true);}
  static void begin(Vec3 p){b=new Gait(Gait.Build.RAT);at=Vec3.ZERO;yaw=0;look=0;side=1;age=40;prey=p;o.append("[");for(int i=0;i<30;i++){int l=o.length();tick("",0,0,0,true);o.setLength(l);}}
  static void end(){o.setLength(o.length()-1);o.append("]");}
  static int V=Integer.getInteger("v",0); static Vec3 half(Vec3 way){return at.add(n(way).add(n(prey.subtract(at))).scale(5));}
  static Vec3 n(Vec3 v){return v.multiply(1,0,1).normalize();}
  static void zig(double far,int sd){ side=sd; Vec3[] a=new Vec3[4]; int[] Z=RatPoses.ZIG; Vec3 f=n(prey.subtract(at)),l=new Vec3(f.z,0,-f.x); a[0]=at; double d=Mth.clamp(far,6,15);
    a[1]=at.add(f.scale(d*.22)).add(l.scale(4.6*sd)); a[2]=at.add(f.scale(d*.46)).subtract(l.scale(4.6*sd));
    for(int t=0;t<14;t++){ if(V==0){if(t<9)turn(prey,12); else turn(at.add(n(a[1].subtract(a[0])).scale(5)).add(n(prey.subtract(at)).scale(3)),14);} else if(V==2&&t>6)turn(half(a[1].subtract(a[0])),9); else turn(prey,12); tick("zigzag",0,t,14,true); }
    for(int t=0;t<=Z[5];t++){ int k=t<Z[2]?0:t<Z[4]?1:2,bg=Z[k*2],en=Z[k*2+1]; if(t==Z[3]){Vec3 q=prey.subtract(a[2]);a[3]=a[2].add(n(q).scale(Mth.clamp(q.length()+1.6,4,13)));}
      if(k==2)turn(a[3],24); else if(V==1||V==3)turn(prey,14); else if(V==2)turn(k==0&&t<=bg+4?half(a[1].subtract(a[0])):t<=(k==0?99:bg+4)?half(a[2].subtract(a[1])):prey,13); else { boolean next=t>bg+3; Vec3 way=next?k==0?a[2].subtract(a[1]):prey.subtract(a[2]):a[k+1].subtract(a[k]); turn(at.add(n(way).scale(5)).add(n(prey.subtract(at)).scale(1.6)),26); }
      if(t>=en) at=new Vec3(a[k+1].x,0,a[k+1].z); else { double q=(t+1.0-bg)/(en-bg); at=a[k].lerp(a[k+1],q).add(0,Math.sin(q*Math.PI)*(k==2?(V==3?2.6:1.5):V==0?1.15:1.0),0);} tick("zigzag",1,t,Z[5]+1,k<2); if(t>=en&&k==2)break; }
    for(int t=0;t<14;t++) tick("zigzag",2,t,14,false); }
  static void rake(int w){ double v=0; for(int t=0;t<w;t++){ double far=prey.subtract(at).horizontalDistance(); if(far>4.6){turn(prey,9);at=at.add(Gait.forward(yaw).scale(.42));} else turn(prey,5); tick("rake",0,t,44,true);} 
    for(int t=0;t<RatPoses.RAKE;t++){ if(t<RatPoses.CUT_TWO-4)turn(prey,3); if(t==1||t==RatPoses.CUT_TWO-3)v=.36; if(prey.subtract(at).horizontalDistance()>2.6)at=at.add(Gait.forward(yaw).scale(v)); v*=.55; tick("rake",1,t,RatPoses.RAKE,true);} for(int t=0;t<14;t++)tick("rake",2,t,14,true); }
  static void cuff(){ side=1; for(int t=0;t<5;t++)tick("cuff",0,t,10,true); for(int t=0;t<6;t++)tick("cuff",1,t,6,true); for(int t=0;t<7;t++)tick("cuff",2,t,7,true); }
  static void go(String m,int w,int a,int r,Runnable[] each){ for(int st=0;st<3;st++){int n=st==0?w:st==1?a:r; for(int t=0;t<n;t++){ if(each!=null)each[0].run(); tick(m,st,t,n,true);} } }
  static void leap(int kind,double far){ side=kind; int n=24,F=RatPoses.FLIES[kind]; for(int t=0;t<n;t++)tick("leap",0,t,n,true); Vec3 a=at,z=at.add(Gait.forward(yaw).scale(far)); for(int t=0;t<F;t++){double q=(t+1.0)/F; at=a.lerp(z,q).add(0,Math.sin(q*Math.PI)*(kind==1?5.4:2.4),0); tick("leap",1,t,26,true);} double v=kind==1?0:.42; for(int t=0;t<20;t++){at=new Vec3(at.x,0,at.z).add(Gait.forward(yaw).scale(v));v*=.6;tick("leap",2,t,20,true);} }
  public static void main(String[] x) throws Exception { Map<String,Runnable> m=new LinkedHashMap<>();
    m.put("zigzag",()->{begin(new Vec3(0,0,10));idle(6);zig(10,1);prey=at.add(Gait.forward(yaw).scale(3));idle(10);});
    m.put("rake",()->{begin(new Vec3(0,0,9));idle(4);rake(20);idle(10);});
    m.put("cuff",()->{begin(new Vec3(0.6,0,3));idle(4);cuff();idle(8);});
    m.put("pounce",()->{begin(new Vec3(0,0,9));idle(6);leap(0,8.4);idle(8);});
    m.put("flop",()->{begin(new Vec3(0,0,9));idle(6);leap(1,8.4);idle(8);});
    m.put("chomp",()->{begin(new Vec3(0,0,4.5));idle(6);go("chomp",21,12,16,null);idle(8);});
    m.put("lash",()->{begin(new Vec3(2,0,-4.5));idle(6);boolean sp=Integer.getInteger("lash",1)==2; for(int t=0;t<14;t++)tick("lash",0,t,14,false); for(int t=0;t<12;t++){if(sp&&t<8)yaw+=45*side;tick("lash",1,t,12,false);} for(int t=0;t<8;t++)tick("lash",2,t,8,false); idle(10);});
    m.put("furrow",()->{begin(new Vec3(0,0,9));idle(6);go("furrow",20,30,12,null);idle(6);});
    m.put("scream",()->{begin(new Vec3(0,0,9));idle(6);go("scream",34,10,30,null);idle(6);});
    m.put("shed",()->{begin(new Vec3(0,0,9));idle(6);go("shed",12,34,8,null);idle(6);});
    m.put("dazed",()->{begin(new Vec3(0,0,9));idle(6);go("dazed",8,40,14,null);idle(6);});
    m.put("walk",()->{begin(new Vec3(0,0,30));for(int i=0;i<30;i++){at=at.add(0,0,.2);tick("",0,0,0,true);}});
    StringBuilder f=new StringBuilder("{\"clips\":{"); for(String k:m.keySet()){o=new StringBuilder();m.get(k).run();end();f.append("\""+k+"\":").append(o).append(",");} f.setLength(f.length()-1); f.append("},\"names\":["); for(String n:names)f.append("\""+n+"\","); f.setLength(f.length()-1); f.append("]}"); try(Writer w=new FileWriter(x[0])){w.write(f.toString());} }
}
