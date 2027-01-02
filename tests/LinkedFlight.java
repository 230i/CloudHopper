package studio.cloudhopper.game;
import java.util.Locale;
import static studio.cloudhopper.game.FlightTest.check;

/** Uncut local example. Seed 735, first three jumps and all
 * contacts and controls, ending on the first cloud return. */
public class LinkedFlight {
    // Frozen input recordings use the pre-0.6.42 course. New routes are tested separately.
    public static void main(String[] args) {
        int k=0;boolean down=false;
        Flight f=new Flight();f.terrain.courseVersion(true);f.reset(735,false);
        Lens lock=new Lens(),soft=new Lens();
        lock.reset(true);soft.reset(false);
        System.out.println("tick,jump,x,y,vx,vy,speed,ground,press,cloud,call,fixed,natural,y130,natural130,center,chain");
        int banks=0,voices=0,replies=0,lands=0;
        for(int i=1;i<=1650;i++){
            int lead=f.chirps,echo=f.answers;boolean wasGround=f.onGround;
            if(k<ComboTest.events.length && ComboTest.events[k]==i-1){k++;down=!down;}
            f.step(down);lock.step(f);soft.step(f);
            if(i<186)continue;
            check(!f.crossing&&!f.over,"broken sequence");
            int inside=(!f.onGround&&f.y<=Flight.CLOUD_LINE)?1:0;
            int sound=f.chirps>lead?1:f.answers>echo?2:0;
            banks+=inside;
            if(sound==1)voices++;
            if(sound==2)replies++;
            if(!wasGround&&f.onGround)lands++;
            System.out.printf(Locale.ROOT,"%d,%d,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%d,%d,%d,%.5f,%.5f,%.3f,%.3f,%.3f,%d%n",
                i,f.jumps,f.x,f.y,f.vx,f.vy,f.speed,f.onGround?1:0,f.held?1:0,inside,sound,
                lock.scale,soft.scale,lock.origin+130*lock.scale,soft.origin+130*soft.scale,lock.origin+f.cy*lock.scale,f.chain);
        }
        check(f.onGround&&f.jumps==3&&lands==3&&banks>0&&voices==2&&replies==1,"events");
    }
}
