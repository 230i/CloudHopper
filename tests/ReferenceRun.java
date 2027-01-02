package studio.cloudhopper.game;
import java.util.Locale;
import static studio.cloudhopper.game.FlightTest.check;

/** A continuous four-arc example and two high flights. Real controls only. */
public final class ReferenceRun {
    // Frozen input recordings use the pre-0.6.42 course. New routes are tested separately.
    public static void main(String[] args) {
        System.out.println("run,tick,jump,ground,vx,vy,scroll_per_s,centre,diameter,scale,y,x,bank,call,answer");
        int[] end={2123,1650,2145},begin={187,1122,1579},seeds={1,735,165};
        for(int j=0;j<3;j++){
            int seed=seeds[j];Pilot p=new Pilot(seed%2);p.reset(seed);
            Flight f=p.runner;f.terrain.courseVersion(true);f.terrain.oldRunway(true);f.terrain.exitVersion(true);f.terrain.hillsVersion(true);f.reset(seed,false);
            Lens l=new Lens();l.reset();
            int[] keys=j==1?ComboTest.events:ComboTest.bonusKeys;
            int index=0;boolean pressed=false;
            for(int i=1;i<=end[j];i++){
                int c=f.chirps,b=f.answers;
                if(j==0)p.step();
                else {if(index<keys.length&&keys[index]==i-1){pressed=!pressed;index++;}f.step(pressed);}
                l.step(f);
                if(i<begin[j])continue;
                check(!f.crossing,"unexpected transition");
                if(i==begin[j])check(!f.onGround&&f.air<.01,"bad release");
                System.out.printf(Locale.ROOT,"%d,%d,%d,%d,%.3f,%.3f,%.5f,%.5f,%.5f,%.5f,%.4f,%.4f,%d,%d,%d%n",
                    j,i,f.jumps,f.onGround?1:0,f.vx,f.vy,f.vx*l.scale/540,
                    (l.origin+f.cy*l.scale)/540,l.size(f)*l.scale/Lens.FIXED,l.scale,f.y,f.x,
                    f.y<=Flight.CLOUD_LINE?1:0,f.chirps>c?1:0,f.answers>b?1:0);
            }
        }
    }
}
