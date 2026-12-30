package IGoByJake.quicreate.boss.venus;
import IGoByJake.quicreate.boss.body.*; import net.minecraft.world.phys.Vec3; import net.minecraft.util.Mth; import java.util.*; import java.io.*;
/** Runs the real body in a flat world and bends that over the corner of floor and wall: every piece of every tick, written down. */
public class Rec {
  static final double WALL=0;                    // the wall stands at z = 0, the floor lies before it
  static double R=2.4;                          // how round it takes the corner
  static StringBuilder o; static List<String> names=new ArrayList<>(); static Gait g; static Streamers gills; static double age;
  static Vec3 at; static double yaw, speed; static boolean bends; static double tip; static Vec3 pivot;   // tip: how far the old way has turned it, stiff as a board
  static double[] walk={1,1,1}; static int kind;
  static String r(double v){return String.valueOf(Math.round(v*1000)/1000.0);}
  /** Angle of the way it stands on, so far along. */
  static double angle(double z){ double a=(z+R)/R; return Mth.clamp(a,0,Math.PI/2); }
  static Vec3 turn(Vec3 v,double a){ double c=Math.cos(a),s=Math.sin(a); return new Vec3(v.x,v.y*c+v.z*s,v.z*c-v.y*s); }     // forward (z) goes up, up (y) goes back
  static Vec3 put(Vec3 p){ if(!bends) return pivot.add(turn(p.subtract(at),tip));
    double z=p.z,h=p.y; if(z<=-R) return p; if(z>=-R+R*Math.PI/2) return new Vec3(p.x,R+(z+R-R*Math.PI/2),-h);
    double a=(z+R)/R; h=Math.min(h,R*0.93); return new Vec3(p.x,R-(R-h)*Math.cos(a),-R+(R-h)*Math.sin(a)); }
  static Vec3 way(Vec3 p,Vec3 v){ return turn(v,bends?angle(p.z):tip); }
  /** The corner itself is square: the ground falls away under the round it takes. */
  static double ground(double x,double z){ if(!bends) return 0; double a=angle(z); if(a<=0||a>=Math.PI/2) return 0; return -(R/Math.max(Math.cos(a),Math.sin(a))-R); }
  static void tick(String move,int st,double t,double n){ tick(move,st,t,n,c->{}); }
  interface Cue{void to(Gait.Cues c);}
  static final int SUB=3; static Scurry run; static Vec3 last;
  static void tick(String move,int st,double t,double n,Cue more){
    NewtBody.pose(g,move,st,t,n,false,1,age); Gait.Cues c=g.cues; if(run!=null&&speed>0.05){ c.head=new Vec3(0,0.02,0.92); c.lash=0; c.jaw=kind==3?0.28:0.06; } more.to(c);
    Vec3 was=last==null?at:last; last=at; double tipO=tipL; tipL=tip; Vec3 pivO=pivL==null?pivot:pivL; pivL=pivot; Vec3 atO=was;
    Gait.Ground gr=(x,z,y)->ground(x,z); g.tick(at,(float)yaw,0,gr); if(run!=null) run.tick(g,at.subtract(was),speed>0.05&&at.y<0.05&&!c.air,gr);
    Gait.Frame F=new Gait.Frame(g.build); F.between(g.before,g.now,1); if(run!=null) run.pose(g,F,1,gr);
    double a=bends?angle(F.head.z):tip; gills.tick(F,1,"",st,t,n,1,false,.3,turn(new Vec3(0,-1,0),-a),0,age); age++;
    for(int j=1;j<=SUB;j++){ double p=j/(double)SUB; F=new Gait.Frame(g.build); F.between(g.before,g.now,p); if(run!=null) run.pose(g,F,p,gr);
      double tipN=tip; Vec3 pivN=pivot, atN=at; tip=tipO+(tip-tipO)*p; pivot=pivO.lerp(pivot,p); at=atO.lerp(at,p);
    o.append("["); Pieces.Sink s=(name,q0,w,u,wide,along,glow)->{ if(name.indexOf(';')>0) name=name.substring(0,name.indexOf(';')); int i=names.indexOf(name); if(i<0){names.add(name);i=names.size()-1;}
      Vec3 q=put(q0), w2=way(q0,w), u2=way(q0,u); o.append("[").append(i); for(double v:new double[]{q.x,q.y,q.z,w2.x,w2.y,w2.z,u2.x,u2.y,u2.z,wide,along,glow}) o.append(',').append(r(v)); o.append("],"); };
    NewtBody.place(F,1,age+p,.5,.3,0,0,s); gills.place(F,1,(float)p,s);
    Vec3 m=put(at.add(0,1,-0.4)); o.append("[-9,").append(r(m.x)).append(',').append(r(m.y)).append(',').append(r(m.z)).append("]],"); tip=tipN; pivot=pivN; at=atN; } }
  static double tipL; static Vec3 pivL;
  /** The walks. Beat: one round of all four feet. */
  static void walks(Gait.Cues c){ double b=g.beat*Math.PI*2; boolean goes=speed>0.05; if(true) return; double k=1;
    if(kind==1){ c.fore=0.9; c.hind=0.86; c.glance=38*Math.sin(b+1.2); c.swing=12*Math.sin(b+2.2); c.lash=7*Math.sin(b-0.6); c.tilt=10*Math.sin(b); c.jaw=0.12+0.1*Math.sin(b*2); c.nod=5; c.snap=1.8; c.head=new Vec3(0.12*Math.sin(b+0.4),0.05,0.86); }
    if(kind==2){ if(goes){ c.fore=0.82; c.hind=0.95; c.glance=22*Math.sin(b+1); c.swing=10*Math.sin(b+2); c.lash=8*Math.sin(b-0.8); c.nod=-2; c.jaw=0.5; c.snap=2; c.head=new Vec3(0,-0.02,0.98); c.arch=0.05*Math.sin(b*2); }
      else { c.fore=1.32; c.hind=0.95; c.glance=glance; c.nod=15; c.jaw=0.08; c.lash=2.2*Math.sin(age*1.5); c.snap=2.6; c.head=new Vec3(0,0.26,0.62); } }
    if(kind==3){ c.fore=0.7; c.hind=0.68; c.swing=30*Math.sin(b+2.1); c.glance=-26*Math.sin(b+1.9); c.lash=9*Math.sin(b); c.nod=0; c.jaw=0.25; c.snap=1.9; c.head=new Vec3(0,-0.06,1.0); } }
  static double glance=40;
  static final Scurry.Style[] S={null,
    new Scurry.Style(2.8,4.5,.5,.62,.46,24,30,.42,.55,1.0,.92,7,.05,.75),
    new Scurry.Style(2.2,3.5,.5,.6,.44,15,20,.5,.85,.95,1.12,4,.07,.95),
    new Scurry.Style(3.0,5.2,.62,.58,.40,36,44,.46,.5,1.12,.66,10,.04,.55)};
  static void style(int k){ kind=k; run=k==0?null:new Scurry(g.build,S[k]); g.sway=k==0?1:0; last=null; tipL=0; pivL=null; }
  static void go(double v){ speed=v; double a=Math.toRadians(yaw); at=at.add(-Math.sin(a)*v,0,Math.cos(a)*v); }
  static double pace(int k,int i){ return new double[]{.33,.46,.44,.6}[k]; }
  static void begin(double x,double z,double y,int k){ g=new Gait(Gait.Build.NEWT); g.stride=Gait.Stride.SPRAWL; gills=new Streamers(); at=new Vec3(x,0,z); yaw=y; bends=true; tip=0; pivot=at; age=40; style(k); o=new StringBuilder("[");
    for(int i=0;i<34;i++){ int l=o.length(); speed=pace(k,i); at=new Vec3(x,0,z).add(new Vec3(-Math.sin(Math.toRadians(y)),0,Math.cos(Math.toRadians(y))).scale(total(k,i)-total(k,33))); tick("",0,0,0); o.setLength(l);} }
  static double total(int k,int i){ double s=0,g0=glance; for(int j=0;j<=i;j++) s+=pace(k,j); glance=g0; return s; }
  static Map<String,Runnable> all(){ Map<String,Runnable> m=new LinkedHashMap<>();
    for(int k=0;k<4;k++){ int q=k; m.put("walk"+k,()->{ begin(0,-400,0,q); for(int i=0;i<76;i++){ go(pace(q,34+i)); yaw=0; tick("",0,0,0);} }); }
    m.put("now",()->{ begin(0,-11,0,0); bends=false; pivot=at; int i=0; while(at.z<-5){ go(.33); pivot=at; tick("",0,0,0);} speed=0; for(int t=0;t<15;t++) tick("leap",0,t,15);
      Vec3 from=at, start=at; for(int t=0;t<11;t++){ double p=(t+1)/11.0; double e=Gait.ease(p)*.5+p*.5; tip=Math.min(Math.PI/2,Math.toRadians(13*(t+1))); pivot=new Vec3(0,3.2*e+3.2*p*(1-p),-5+5*e); at=from.add(0,0,.33*(t+1)); tick("leap",1,t,11);} tip=Math.PI/2; pivot=new Vec3(0,3.2,0);
      for(int t=0;t<8;t++) tick("leap",2,t,8); for(int t=0;t<14;t++){ go(.33); pivot=pivot.add(0,.33,0); tick("",0,0,0);} });
    for(int k=0;k<4;k++){ int q=k; m.put("speeds"+k,()->{ begin(0,-400,0,q); double top=pace(q,0); for(int i=0;i<110;i++){ double v=i<20?0:i<50?.14:i<62?.14+(top-.14)*(i-50)/12.0:i<95?top:Math.max(0,top*(1-(i-95)/9.0)); go(v); double y=i>70&&i<88?3.2:0; yaw+=y; tick("",0,0,0);} }); }
    for(int k=1;k<4;k++){ int kk=k; m.put("C"+k,()->{ begin(6.5,-9,24,kk); for(int t=0;t<50;t++){ double z=at.z; double to=z<-5?24:z<-1?62:z<1.2?48:z<4?10:-4; yaw+=Mth.clamp(to-yaw,-8,8); go(pace(kk,0)*1.05); tick("",0,0,0,u->{ if(z>-4.5&&z<2){u.jaw=.5;} }); } }); }
    return m; }
  public static void main(String[] x) throws Exception { StringBuilder f=new StringBuilder("{\"clips\":{"); for(var e:all().entrySet()){ e.getValue().run(); o.setLength(o.length()-1); f.append('"').append(e.getKey()).append("\":").append(o).append("],"); } f.setLength(f.length()-1); f.append("},\"names\":["); for(String n:names) f.append('"').append(n).append("\","); f.setLength(f.length()-1); f.append("]}"); try(Writer w=new FileWriter(x[0])){w.write(f.toString());} System.out.println(f.length()); }
}
