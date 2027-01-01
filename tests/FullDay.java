package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;
import java.util.Locale;
/** Whole-day stress tests. No limits based on the video durations. */
public final class FullDay {
 public static void main(String[] args) {
  System.out.println("seed,skill,time_s,island,complete,clouds,clean,score,replies");
  for(int seed=0;seed<96;seed++){
   Pilot p=new Pilot(seed%2);p.reset(seed);Flight f=p.runner;f.reset(seed,false);
   int landed=0,clouds=0;
   while(!f.over&&f.time<3000){
    boolean was=f.onGround,sea=f.crossing;
    p.step();
    if(!was&&!sea&&f.onGround&&f.lastAir+1e-9>=Flight.MIN_ARC){
     landed++;if(f.inCloudJump)clouds++;
    }
   }
   check(f.over&&f.clock==0&&!f.crossing,"incomplete day");
   check(f.landedArcs==landed&&f.cloudArcs==clouds,"summary");
   System.out.printf(Locale.ROOT,"%d,%d,%.3f,%d,%d,%d,%d,%d,%d%n",seed,seed%2,f.time,f.island(),landed,clouds,f.clean,f.score(),f.answers);
  }
 }
}
