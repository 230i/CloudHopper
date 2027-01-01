package studio.cloudhopper.game;
import java.util.Locale;
import static studio.cloudhopper.game.FlightTest.check;
/** Write only completed slides. A missed or cancelled entry is never included. */
public final class SlideLog{
 public static void main(String[] args){
   System.out.println("seed,island,shore,entry_tick,valley_tick,lift_tick,award_tick,contact_ms,uphill_ms,clear_ms,entry_vx,valley_vx,lift_vx,lift_angle_deg,jet,chain,slide_points,pace,dial_left");
   for(int n=0;n<96;n++){
    Pilot p=new Pilot(n%2);p.reset(n);Flight f=p.runner;f.reset(n,false);
    int hit=0,valley=0,lift=0,total=0;
    double u=0,v=0,w=0,angle=0;
    boolean shore=false;
    for(int i=1;!f.over;i++){
     boolean was=f.onGround,sea=f.crossing;int before=f.clean;
     p.step();
     if(!was&&f.onGround&&f.pending&&!f.lifting&&f.valley>f.x){
        hit=i;valley=lift=0;u=f.vx;shore=sea;
     }
     if(f.onGround&&f.pending&&f.x>=f.valley&&valley==0){
        valley=i;v=f.vx;
     }
     if(was&&f.lifting){
        lift=i;w=f.vx;angle=Math.toDegrees(Math.atan2(-f.vy,f.vx));
     }
     if(f.clean>before){
        check(hit>0&&valley>hit&&lift>valley&&i-lift==23,"ambiguous slide");
        total++;
        System.out.printf(Locale.ROOT,"%d,%d,%d,%d,%d,%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%d,%d,%.3f,%.3f%n",
          n,f.island(),shore?1:0,hit,valley,lift,i,(lift-hit)*1000./240,(lift-valley)*1000./240,(i-lift+1)*1000./240,u,v,w,angle,f.boostedSlide?1:0,f.chain,f.landingValue,f.pace,Daylight.left(f));
     }
    }
    check(total==f.clean,"per-run total");
   }
 }
}
