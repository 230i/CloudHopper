package studio.cloudhopper.game;
import java.util.Random;

/** The competitors read slopes and occasionally misjudge their dives.
 * They have no extra acceleration or teleportation. */
final class Pilot {
    final Flight runner=new Flight(true);
    // Java Random's 48-bit sequence, with an explicit checkpoint position.
    static final class PilotNoise extends Random {
        long position;
        @Override public void setSeed(long seed){position=(seed^0x5deece66dL)&((1L<<48)-1);}
        @Override protected int next(int bits){
            position=(position*0x5deece66dL+11)&((1L<<48)-1);
            return (int)(position>>>(48-bits));
        }
    }
    final PilotNoise noise=new PilotNoise();
    final int skill;
    int wait;
    int form;
    boolean dive,committed;
    Pilot(int level){skill=level;}
    void reset(long day){
        runner.reset(day,false,true);wait=0;form=(int)Math.floorMod(day*37+skill*2,5L);dive=committed=false;
        noise.setSeed(day*13+skill);
    }
    boolean precise; // Set only by the comparison harness. No runtime assistance.
    void step(){
        Flight f=runner;
        if(f.over)return;
        if(--wait<=0){
            int style=f.race?form:0;
            wait=skill==0?32+noise.nextInt(17)-style*2:25+noise.nextInt(10)+style;
            if(f.onGround){
                committed=false;
                double delay=skill==0?-.018+noise.nextDouble()*.21:-.01+noise.nextDouble()*.18;
                dive=f.terrain.slope(f.x+f.vx*delay)>.01;
            }else if(!committed){
                dive=false;
                if((skill>0||style>=3||noise.nextInt(3)==0)&&f.air>.23 && f.vy>-246){
                    double at=f.forecast(true);
                    boolean early=noise.nextInt(skill==0?2+style:5-style/2)==0;
                    if(f.terrain.slope(at)>.31||(early&&!precise))dive=committed=true;
                }
            }else dive=true;
        }
        f.step(dive);
    }

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        wait=c.value(wait);
        dive=c.value(dive);
        committed=c.value(committed);
        noise.position=c.value(noise.position);
        runner.checkpoint(c);
    }
}
