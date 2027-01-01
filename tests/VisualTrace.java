package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Keep the exact simulation clock. Read ten fixed steps per 24 Hz observation. */
public final class VisualTrace {
 public static void main(String[] args){
  System.out.println("id,tick,time_s,button,grounded,centre,diameter_near,angle,cloud,chirp,vx,vy,clearance,scale,x,y");
  for(int run=0;run<3;run++){
   int seed=run==0?69:run==1?735:165;
   int[] press=run==0?new int[]{0,140}:run==1?ComboTest.events:ComboTest.bonusKeys;
   int index=0;boolean key=false;
   Pilot pilot=new Pilot(seed%2);pilot.reset(seed);Flight f=pilot.runner;f.reset(seed,false);Lens l=new Lens();l.reset();
   for(int i=0;i<(run==0?780:run==1?6200:2400);i++){
    if(index<press.length&&i==press[index]){index++;key=!key;}
    int before=f.chirps,back=f.answers;
    f.step(key);
    l.step(f);


    System.out.printf(Locale.ROOT,"%d,%d,%.6f,%d,%d,%.6f,%.5f,%.2f,%d,%d,%.2f,%.2f,%.4f,%.5f,%.2f,%.2f%n",run,i+1,f.time,f.held?1:0,f.onGround?1:0,(l.origin+f.cy*l.scale)/540,l.size(f)*l.scale/Lens.NEAR,toDegrees(atan2(-f.vy,f.vx)),!f.onGround&&!f.crossing&&f.y<=Flight.CLOUD_LINE?1:0,back!=f.answers?2:before==f.chirps?0:1,f.vx,f.vy,(f.terrain.height(f.cx)-f.cy)*l.scale/540,l.scale,f.x,f.y);
   }
  }
 }
}
