package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
/** Collect complete flights. skip interrupted arcs and section transitions. */
public final class ArcLog {
 public static void main(String[] args) {
  Locale.setDefault(Locale.ROOT);
  System.out.println("seed,skill,jump,lift_tick,touch_tick,angle,up,dx,seconds,rise,peak_centre,peak_ratio,entry_s,entry_centre,entry_clearance,entry_ratio,exit_s,land_s,cloud,chain,call_s,reply_s,angle_200ms");
  for(int day=-2;day<96;day++) {
   int skill=day<0?-1:day%2,seed=day==-2?735:day==-1?165:day;
   Pilot pilot=new Pilot(skill);pilot.reset(seed);
   Flight f=pilot.runner; f.reset(seed,false);
   Lens l=new Lens();l.reset();
   int[] press=seed==735?ComboTest.events:ComboTest.bonusKeys;
   boolean held=false;int j=0,start=0;double began=0,up=0,dx=0,peak=0,top=0,scale=0,entry=-1,ei=0,eg=0,er=0,exit=-1,call=-1,contact=0,reply=-1,dir=0,x0=0,y0=0;
   for(int i=0;!f.over&&i<(day<0?(seed==735?6200:2500):720000);i++){
    boolean was=f.onGround,sail=f.crossing;
    if(day<0){if(j<press.length&&i==press[j]){j++;held=!held;}f.step(held);}else pilot.step();
    l.step(f);
    if(f.crossing||sail){start=0;contact=0;continue;}
    double pos=(l.origin+f.cy*l.scale)/540;
    if(was&&!f.onGround){
     start=i+1;x0=f.x;y0=f.y;reply=-1;began=f.time;up=-f.vy;dx=f.vx;
     peak=10000;top=1;scale=10;entry=exit=call=-1;ei=eg=er=0;
    }
    if(start==0)continue;
    if(i+1-start==48)dir=toDegrees(atan2(y0-f.y,f.x-x0));
    if(f.lastAnswer>=began)reply=f.lastAnswer-began;
    if(f.y<peak)peak=f.y;
    top=min(pos,top);scale=min(scale,l.scale/Lens.NEAR);
    if(f.inCloudJump&&entry<0){entry=f.time-began;ei=pos;eg=(f.terrain.height(f.cx)-f.cy)*l.scale/540;er=l.scale/Lens.NEAR;}
    if(entry>=0&&exit<0&&f.y>Flight.CLOUD_LINE)exit=f.time-began;
    if(f.lastChirp>=began)call=f.lastChirp-began;
    if(f.onGround){
     if(f.lastAir+1e-9>=.30)
      System.out.printf("%d,%d,%d,%d,%d,%.1f,%.1f,%.1f,%.4f,%.1f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%d,%d,%.4f,%.4f,%.2f%n",seed,skill,f.jumps,start,i+1,toDegrees(atan2(up,dx)),up,dx,f.lastAir,-peak,top,scale,entry,ei,eg,er,exit,contact==0?0:began-contact,entry>=0?1:0,f.chain,call,reply,dir);
     start=0;contact=f.time;
    }
   }
  }
 }
}
