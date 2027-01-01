package studio.cloudhopper.game;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;
public final class TimingTest {
 public static void main(String[] args) {
  int allTouches=0,count=0,calls=0,clouds=0,dives=0,answers=0,independent=0,stalls=0;
  for(int seed=0;seed<96;seed++) {
   Pilot p=new Pilot(seed%2);p.reset(seed);Flight f=p.runner;f.reset(seed,false);
   Lens l=new Lens();l.reset();
   int replied=-1,jump=-1,landed=0,high=0;
   double last=-10;
   for(int i=0;i<720000&&!f.over;i++) {
    int before=f.chirps,back=f.answers,j0=f.jumps;boolean old=f.onGround,sea=f.crossing;
    p.step();l.step(f);
    double center=l.origin+f.cy*l.scale;
    check(center>=34 && center<473,"clipped centre");
    if(before!=f.chirps){
     check(!f.held&&f.air>=f.callAt&&f.air>=.175&&f.vy< -230&&f.lastChirp==f.time&&f.time-last>1.759,"bad timing");
     check(!f.onGround&&!f.crossing&&jump!=f.jumps,"duplicate or sea chirp");
     check(f.voiceKind==(f.launchUp>=685?1:0),"wrong launch register");
     if(f.voiceKind==Calls.HIGH)check(f.y<=-166&&f.air>=.32,"high call before altitude");
     else check(f.air<f.callAt+Flight.STEP,"late release");
     jump=f.jumps;last=f.time;calls++;
    }
    if(back!=f.answers){
     check(f.voiceKind==Calls.CLOUD&&!f.held&&!f.onGround&&f.celebrate&&f.vy<0&&f.y<=Flight.CLOUD_LINE,"bad reply");
     check(replied!=f.jumps&&f.time==f.lastAnswer,"reply timing");
     if(jump!=f.jumps)independent++;
     answers++;replied=f.jumps;
    }
    if(j0!=f.jumps&&f.onGround)stalls++;
    if(!old&&f.onGround&&!sea&&f.lastAir+1e-9>=Flight.MIN_ARC){
     count++;landed++;if(f.inCloudJump){high++;clouds++;}
    }
    check(f.cloudArcs==high&&f.landedArcs==landed,"arc denominator");
   }
   allTouches+=f.clouds;f.reset(seed,false);
   for(int i=0;i<315;i++)f.step(i<140||i>=193);
   check(f.chirps==0,"failed to cancel call");dives++;
   double[] before=new double[2];
   for(int k=0;k<2;k++) {
    allTouches+=f.clouds;f.reset(seed,false);int keyAt=k==0?225:543;
    for(int i=0;i<keyAt;i++)f.step(i<140);
    check(!f.onGround,"unexpected contact");
    double v=f.vy;f.step(true);before[k]=(f.vy-v)/Flight.STEP+.028*v;
   }
   check(before[0]<Flight.DIVE&&before[1]>before[0]&&before[1]<Flight.DIVE&&before[0]>Flight.G*2,"late and early dive pressures");
  }
  check(independent>0,"cloud must not depend on takeoff");
  System.out.println("Clouds without earlier call on arc: "+independent);
  check(answers>0&&answers<allTouches&&stalls==0,"invalid replies or stalled launch");
  System.out.printf("PASS %d replies, %d zero-step launches%n",answers,stalls);
  System.out.printf("PASS classic 96 replays: %d / %d complete, %d call events, %d cancelled first calls, late/early dive verified%n",clouds,count,calls,dives);
 }
}
