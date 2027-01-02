package studio.cloudhopper.game;
import java.util.*;import java.io.*;import static java.lang.Math.*;
public final class Sweep{
 public static void main(String[]args)throws Exception{
  int start=Integer.parseInt(args[0]),stop=start+12;
  Flight a=new Flight(true),b=new Flight(true);a.terrain.previousProfile(true);b.terrain.previousExit(true);
  PrintWriter w=new PrintWriter("sweep"+start);w.println("seed gate old at hold fail bump x zone minSpeed");
  for(int i=start;i<stop;i++){
   long id=new Random(0xcafece3812L+i*58843L).nextLong();
   Pilot p=new Pilot(1);p.precise=true;p.reset(i*137L+991);Flight f=p.runner;f.terrain.previousProfile(true);f.reset(id,false);
   a.reset(id,false);b.reset(id,false);
   while(!f.over){
    boolean sea=f.crossing; p.step();
    if(!sea&&f.crossing&&f.doubled()){
     int gate=f.gates;
     for(int old=0;old<2;old++){
      Flight t=old==1?a:b;
      for(int at:new int[]{15,35,50,60,65,70,75,80,85,90,95})for(int hold:new int[]{0,20,36,48,53,54,55,66,72,78,84,90,96,102,108,114,120,132,144,168,192,240,288}){
       Fork.copy(f,t);
       double dx=t.terrain.departure(gate)-f.terrain.departure(gate);
       t.x+=dx;t.travel=t.x-Flight.START;t.paidMeters=t.meters();t.center(true);
       shift(t,"seaStart",dx);shift(t,"shore",dx);
       int k=0,n=0;double sp=9999;
       while(t.crossing){
        boolean act=100*t.progress()>=at&&k<hold;
        if(act)k++;
        if(++n>2200)throw new AssertionError("stuck");
        t.step(act);sp=min(sp,t.vx);
        if(!Double.isFinite(t.x+t.y+t.speed)||t.vx<=0 || t.y>t.terrain.height(t.x)+.06)throw new Error("state "+i+" "+gate+" "+old+" "+at+" "+hold);
       }
       w.println(i+" "+gate+" "+old+" "+at+" "+hold+" "+(t.doubled()?0:1)+" "+(t.shoreBump?1:0)+" "+round(t.x-t.terrain.coast(gate))+" "+(t.terrain.d>0?1:0)+" "+round(sp));
      }
     }
    }
   }
  }
  w.close();
 }
 static void shift(Flight f,String key,double dx)throws Exception{java.lang.reflect.Field field=Flight.class.getDeclaredField(key);field.setAccessible(true);field.setDouble(f,field.getDouble(f)+dx);}
}
