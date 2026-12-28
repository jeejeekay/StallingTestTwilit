package IGoByJake.quicreate.boss.mars;
import net.minecraft.world.phys.Vec3; import java.util.*; import java.io.*;
/** Plays moves on the real body and writes down every piece of every tick. */
public class Rec {
  static StringBuilder o=new StringBuilder(); static MoleBody b=new MoleBody(); static Vec3 at; static double yaw,age; static int side; static boolean sees;
  static List<String> names=new ArrayList<>();
  static String r(double v){return String.valueOf(Math.round(v*1000)/1000.0);}
  static double worst; static Map<String,Double> clip=new TreeMap<>();
  static void tick(String m,int st,int t,int n){ MoleBody.pose(b,m.startsWith("jaw")?"":m,st,t,n,false,sees,side,age); if(m.startsWith("jaw")){int i=Integer.parseInt(m.substring(4)); b.cues.jaw=i<10?0:i<25?.45:i<45?1:0; b.cues.nod=6; b.cues.turn=0;} b.tick(at,yaw,0,(x,z,y)->0); age++;
    o.append("["); MoleBody.place(b.now,age,.6,true,(name,p,f,u,w,a,g)->{ if(name.equals("#")){ o.append("[-1,").append(r(p.x)).append(',').append(r(p.y)).append(',').append(r(p.z)).append(',').append(r(f.x)).append(',').append(r(f.y)).append(',').append(r(f.z)).append(',').append(r(u.x)).append(',').append(r(u.y)).append(',').append(r(u.z)).append("],"); return;}
      int i=names.indexOf(name); if(i<0){names.add(name);i=names.size()-1;} o.append("[").append(i); for(double v:new double[]{p.x,p.y,p.z,f.x,f.y,f.z,u.x,u.y,u.z,w,a,g}) o.append(',').append(r(v)); o.append("],"); }); if(o.charAt(o.length()-1)==',')o.setLength(o.length()-1); o.append("],"); }
  interface Go{void go(int st,int t);} static Go none=(s,t)->{};
  static List<int[]> marks=new ArrayList<>();
  static void move(String m,int w,int a,int rec,Go g){ int[] n={w,a,rec}; for(int s=0;s<3;s++) for(int t=0;t<n[s];t++){ g.go(s,t); tick(m,s,t,n[s]); } }
  static void idle(int n){for(int i=0;i<n;i++)tick("",0,0,0);}
  static void begin(){b=new MoleBody();at=Vec3.ZERO;yaw=0;side=1;sees=false;age=40;o.append("[");for(int i=0;i<30;i++){int l=o.length();tick("",0,0,0);o.setLength(l);}}
  static void end(){if(o.charAt(o.length()-1)==',')o.setLength(o.length()-1);o.append("]");}
  static void fwd(double d){double a=Math.toRadians(yaw);at=at.add(-Math.sin(a)*d,0,Math.cos(a)*d);}
  public static void main(String[] x) throws Exception { Map<String,Runnable> all=Clips.all(); List<String> want=x.length>1?Arrays.asList(x).subList(1,x.length):new ArrayList<>(all.keySet());
    StringBuilder f=new StringBuilder("{\"clips\":{"); for(String k:want){ o=new StringBuilder(); begin(); all.get(k).run(); end(); f.append("\"").append(k).append("\":").append(o).append(","); } f.setLength(f.length()-1); f.append("},\"names\":["); for(String n:names)f.append("\"").append(n).append("\","); f.setLength(f.length()-1); f.append("]}");
    try(Writer w=new FileWriter(x[0])){w.write(f.toString());} System.out.println(want+" "+f.length()); }
}
class Clips { static Map<String,Runnable> all(){ Map<String,Runnable> m=new LinkedHashMap<>();
  m.put("rake",()->{Rec.idle(6);for(int i=0;i<3;i++){Rec.side=i%2==0?1:-1;Rec.move("rake",14,11,i<2?5:7,(s,t)->{if(s==0&&t<6)Rec.fwd(.25);});}Rec.idle(14);});
  m.put("bore",()->{Rec.idle(6);Rec.move("bore",32,50,1,(s,t)->{if(s==1){Rec.yaw+=2;Rec.fwd(.36);}});Rec.move("grab",16,10,18,(s,t)->{});Rec.idle(10);});
  m.put("slam",()->{Rec.idle(6);Rec.move("slam",20,8,14,Rec.none);Rec.idle(8);});
  m.put("toss",()->{Rec.idle(6);Rec.move("toss",14,12,8,Rec.none);Rec.idle(8);});
  m.put("cuff",()->{Rec.idle(6);Rec.move("cuff",7,7,7,Rec.none);Rec.idle(8);});
  m.put("call",()->{Rec.idle(6);Rec.move("call",14,34,8,Rec.none);Rec.idle(8);});
  m.put("drum",()->{Rec.idle(8);Rec.move("drum",12,30,8,Rec.none);Rec.idle(12);});
  m.put("strings",()->{Rec.idle(8);Rec.move("strings",12,32,8,Rec.none);Rec.idle(12);});
  m.put("haul",()->{Rec.idle(8);Rec.move("haul",14,28,8,Rec.none);Rec.idle(12);});
  m.put("mouth",()->{Rec.idle(4);Rec.b.now.wave=0;for(int i=0;i<60;i++)Rec.tick("jaw:"+i,0,0,0);});
  m.put("wake",()->{Rec.idle(1);Rec.move("wake",28,24,26,Rec.none);Rec.idle(8);});
  m.put("caught",()->{Rec.idle(1);Rec.move("bore",4,20,1,Rec.none);Rec.side=1;for(int t=0;t<16;t++)Rec.tick("grab",0,t,16);Rec.side=-1;for(int t=0;t<54;t++)Rec.tick("grab",1,t,54);for(int t=0;t<18;t++)Rec.tick("grab",2,t,18);Rec.side=1;Rec.idle(8);});
  m.put("maelstrom",()->{Rec.idle(6);Rec.move("maelstrom",20,60,14,Rec.none);Rec.idle(8);});
  m.put("stunned",()->{Rec.idle(6);Rec.move("stunned",16,60,22,Rec.none);Rec.idle(8);});
  m.put("rite",()->{Rec.idle(6);Rec.move("rite",26,46,8,Rec.none);Rec.idle(8);});
  m.put("death",()->{Rec.idle(6);Rec.move("death",14,70,34,Rec.none);});
  m.put("walk",()->{Rec.idle(6);for(int i=0;i<70;i++){Rec.yaw+=i>30?3:0;Rec.fwd(.2);Rec.tick("",0,0,0);}});
  return m; } }
