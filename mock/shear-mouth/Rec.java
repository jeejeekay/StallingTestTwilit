package IGoByJake.quicreate.boss.moon;
import IGoByJake.quicreate.boss.body.*; import net.minecraft.world.phys.Vec3; import java.util.*; import java.io.*;
public class Rec { static StringBuilder o=new StringBuilder(); static List<String> names=new ArrayList<>(); static String r(double v){return String.valueOf(Math.round(v*1000)/1000.0);}
  static void put(ShearBody b,double age){ o.append("["); ShearBody.place(b.now,age,(name,p,f,u,w,a,g)->{ if(p.y<-1.5)return; String c="16777215"; int q=name.indexOf(';'); if(q>=0){c=name.substring(q+1);name=name.substring(0,q);} int i=names.indexOf(name); if(i<0){names.add(name);i=names.size()-1;} o.append("[").append(i); for(double v:new double[]{p.x,p.y,p.z,f.x,f.y,f.z,u.x,u.y,u.z,w,a,g})o.append(',').append(r(v)); o.append(',').append(c).append("],"); }); o.setLength(o.length()-1); o.append("],"); }
  public static void main(String[] x) throws Exception { StringBuilder f=new StringBuilder("{\"clips\":{"); double[] age={40}; Vec3 prey=new Vec3(0,0,8), c=Vec3.ZERO;
    for(String clip:new String[]{"cycle","daze","snip"}){ ShearBody b=new ShearBody(); o=new StringBuilder("["); for(int i=0;i<40;i++){b.pose("",0,0,1,false,prey,prey,1,age[0]);b.tick(c);age[0]++;}
      if(clip.equals("cycle"))for(int i=0;i<90;i++){b.pose("",0,0,1,false,prey,prey,1,60);b.tick(c);age[0]++; b.now.jaw=.5-.5*Math.cos(i/90.0*Math.PI*4); put(b,age[0]);}
      if(clip.equals("daze")){int[] n={14,60,14};for(int s=0;s<3;s++)for(int t=0;t<n[s];t++){b.pose("daze",s,t,n[s],false,prey,prey,1,age[0]);b.tick(c);age[0]++;put(b,age[0]);}}
      if(clip.equals("snip")){int[] n={20,14,12};for(int s=0;s<3;s++)for(int t=0;t<n[s];t++){b.pose("snip",s,t,n[s],false,prey,prey,1,age[0]);b.tick(c);age[0]++;put(b,age[0]);}}
      o.setLength(o.length()-1); f.append("\""+clip+"\":").append(o).append("],"); }
    f.setLength(f.length()-1); f.append("},\"names\":["); for(String n:names)f.append("\""+n+"\","); f.setLength(f.length()-1); f.append("]}"); try(Writer w=new FileWriter(x[0])){w.write(f.toString());} } }
