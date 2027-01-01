package studio.cloudhopper.game;
import static java.lang.Math.*;
import java.util.Locale;
/** Isolated game telemetry. Not an estimate of the reference game's internal state. */
public final class Replay628 {
 public static void main(String[] args){
  Locale.setDefault(Locale.ROOT);
  System.out.println("case,tick,held,x,y,vx,vy,ground,pending,clearance_ticks,jet_count,slides,chain,score,pace,sun_left,island,sea,scale");
  Flight f=new Flight();
  for(int n=0;n<3;n++){
   Pilot p=new Pilot(n==2?1:0);p.reset(n);f=p.runner;f.reset(n==0?735:2,false);
   Lens lens=new Lens();lens.reset();
   int k=0;boolean d=false;
   for(int t=1;!f.over&&(n!=0||t<=6230);t++){
    if(n==0){
     if(k<ComboTest.events.length&&t-1==ComboTest.events[k]){k++;d=!d;}
     f.step(d);
    }else if(n==1)f.step(true);else p.step();
    lens.step(f);
    if(n==0||t%24==0||f.over)System.out.printf("%d,%d,%d,%.2f,%.2f,%.2f,%.2f,%d,%d,%d,%d,%d,%d,%d,%.2f,%.4f,%d,%d,%.6f%n",n,t,f.held?1:0,f.x,f.y,f.vx,f.vy,f.onGround?1:0,f.pending?1:0,f.lifting?round(f.air*240):0,f.boosts,f.clean,f.chain,f.score(),f.pace,Daylight.left(f),f.island(),f.crossing?1:0,lens.scale);
   }
  }
 }
}
