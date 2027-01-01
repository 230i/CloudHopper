package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Cross each shore with a continuous input stream. Compare another crossing
 * with exactly the same controls. Distinct controls are covered in Landfall. */
public final class IslandTest {
 public static void main(String[] args){
  int seas=0,hot=0,entries=0,broken=0,records=0,good=0,miss=0,skipped=0;
  double minRange=1e9,maxRange=0;
  int shortest=9999,longest=0;
  for(int test=0;test<65;test++){
   Pilot pilot=new Pilot(test%2);pilot.reset(test);
   Flight a=pilot.runner,b=new Flight();a.reset(test,false);b.reset(test,false);
   int span=0,prev=0;
   double savedClock=0,oldP=0;
   for(int j=0;j<240*600&&!a.over;j++){
    boolean sailing=a.crossing;
    double x=a.x;
    int old=a.score(),before=a.chain,base=a.points,m=a.meters(),n=a.landedArcs;
    if(test==0)a.step(true);else if(test==1)a.step(false);else pilot.step();
    boolean key=test==0 || (test>1&&pilot.dive);
    b.step(key);
    check(a.x==b.x&&a.y==b.y&&a.vx==b.vx&&a.vy==b.vy&&a.clock==b.clock&&a.score()==b.score(),"determinism");
    check(a.score()>=old&&a.score()==a.meters()+a.points+a.extra,"score decreased");
    check(a.score()-old==(a.doubled()?2:1)*((a.points-base)+(a.meters()-m))-(before<3&&a.doubled()?90:0),"double ledger");
    check(a.y<=a.terrain.height(a.x)+.02 && a.x>x,"shore collision");
    check(a.x-x<Flight.LIMIT*Flight.STEP+.001,"speed limit");
    if(a.chain<3&&before>=3)broken++;
    if(a.crossing||sailing){
     if(!sailing){savedClock=a.clock;prev=a.chain;span=0;oldP=0;if(a.doubled())hot++;}
     span++;
     check(a.landedArcs==n,"ocean counted as a normal jump");
     check(a.held==key,"lost input");
     if(a.crossing){
      check(a.clock==savedClock&&a.chain==prev&&a.progress()>=oldP,"sea clock/chain/position");
      oldP=a.progress();
     }else{
      check(a.onGround&&a.clock==min(Flight.DAY,savedClock+Daylight.bonus(a.gates-1)),"bad landfall");
      double range=a.x-a.terrain.coast(a.gates-1);
      check(range>=0&&range<3000,"missed land");
      if(range>420)skipped++;
      if(a.chain>0){check(a.chain==prev,"sea combo inflation");good++;}
      else if(prev>0)miss++;
      seas++;minRange=min(minRange,range);maxRange=max(maxRange,range);
      shortest=min(shortest,span);longest=max(longest,span);
     }
    }
   }
   check(a.over&&!a.crossing&&a.gates>=1,"timer or missing sea crossing");
   entries+=a.entries;records=max(records,a.gates);
  }
  check(entries>=20&&hot>=5&&broken>=5&&seas>=140&&miss>0&&good>0&&skipped>0&&longest-shortest>150,"coverage");
  System.out.printf(Locale.ROOT,"PASS crossings=%d withDouble=%d activations=%d broken=%d maxIsle=%d extent_m=%.1f..%.1f sea_s=%.2f..%.2f linked=%d missed=%d%n",seas,hot,entries,broken,records+1,minRange*.1,maxRange*.1,shortest/240.,longest/240.,good,miss);
 }
}
