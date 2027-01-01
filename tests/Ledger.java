package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Local audit of exposure, camera velocity, visible size and voice gating.
 * Each row describes a successful landing in a full, unmodified classic day. */
public final class Ledger {
    public static void main(String[] a) {
        Locale.setDefault(Locale.ROOT);
        System.out.println("seed,jump,lift,touch,ratio_min,top_fraction,in_bank_ticks,call_delay_ticks,answer_delay_ticks,scroll_h_per_s,first_fifth_h_per_s,max_zoom_rate,prior_touch,prev_ground_ticks");
        for(int n=0;n<96;n++) {
            Pilot p=new Pilot(n%2);p.reset(n);
            Flight f=p.runner; f.reset(n,false);Lens l=new Lens();l.reset();
            int start=0,last=0,call=-1,reply=-1,ticks=0,rows=0,prevCall=-1;
            double minimum=1,top=1,total=0,early=0,fastest=0,priorUp=0,priorTime=-20;
            for(int i=1;i<=720000&&!f.over;i++) {
                boolean g=f.onGround,sea=f.crossing;int c=f.chirps,b=f.answers;
                double old=l.scale;
                p.step();l.step(f);
                check(l.scale>=Lens.FAR&&l.scale<=Lens.NEAR,"zoom bounds");
                check(abs(l.scale-old)*240<=.2031,"zoom velocity");
                if(f.crossing||sea){start=last=0;continue;}
                if(g&&!f.onGround) {
                    start=i;minimum=1;top=1;total=early=fastest=0;call=reply=-1;ticks=0;
                }
                if(start==0)continue;
                if(f.chirps>c){
                    check(f.jumps!=prevCall+1||f.time-priorTime>=3.35||f.launchUp>=priorUp+95,"repeated comparable call");
                    check(f.jumps==1||f.launchUp>=565,"soft link voiced");
                    prevCall=f.jumps;priorUp=f.launchUp;priorTime=f.time;call=i-start;
                }
                if(f.answers>b)reply=i-start;
                if(!f.onGround){
                    if(f.y<=Flight.CLOUD_LINE)ticks++;
                    minimum=min(minimum,l.size(f)*l.scale/Lens.NEAR);
                    fastest=max(fastest,abs(l.scale-old)*240);
                    top=min(top,(l.origin+f.cy*l.scale)/540);
                    double scroll=f.vx*l.scale/540;
                    total+=scroll;if(i-start<48)early+=scroll;
                }else{
                    if(f.lastAir+1e-9>=Flight.MIN_ARC) {
                        rows++;
                        check((ticks>0)==f.inCloudJump,"bank exposure");
                        System.out.printf("%d,%d,%d,%d,%.5f,%.5f,%d,%d,%d,%.5f,%.5f,%.5f,%d,%d%n",n,f.jumps,start,i,minimum,top,ticks,call,reply,total/(i-start),early/48,fastest,last,last==0?-1:start-last);
                    }
                    last=i;start=0;
                }
            }
            check(f.over&&rows==f.landedArcs,"day ended early");
        }
    }
}
