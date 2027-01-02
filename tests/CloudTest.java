package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;

public final class CloudTest {
    static final class Meter implements Flight.Listener {
        final Flight f;
        int hits,wakes,paid,doubled,jump=-1;
        double y;
        Meter(Flight f){this.f=f;f.listener=this;}
        public void event(int e){
            if(e!=Flight.CLOUD)return;
            check(!f.onGround&&f.vy<0&&f.y<=f.cloudLine(),"false crossing");
            check(jump!=f.jumps,"two scores on a jump");jump=f.jumps;
            check(f.cloudAward==f.multiplier()*Flight.CLOUD_POINTS,"bad cloud value");
            check(f.y>=f.cloudLine()-6,"late edge");
            hits++;paid+=f.cloudAward;if(f.doubled())doubled++;
            if(f.celebrate){
                check(f.vy < -85 && !f.held,"dive or weak entry");
                wakes++;
            }
        }
    }
    public static void main(String[] args){
        Flight f=new Flight();f.terrain.courseVersion(true);f.reset(735,false);Meter m=new Meter(f);
        boolean key=false;int cursor=0,firstWake=0,last=0;
        Lens l=new Lens();l.reset();
        for(int i=0;i<6546;i++){
            if(cursor<ComboTest.events.length&&i==ComboTest.events[cursor]){key=!key;cursor++;}
            f.step(key);l.step(f);
            if(m.hits>last){
                System.out.printf("cloud tick=%d jump=%d grant=%d wake=%b vy=%.0f lens=%.3f%n",i+1,f.jumps,f.cloudAward,f.celebrate,f.vy,l.scale);
                if(f.celebrate&&firstWake==0)firstWake=i+1;
                last=m.hits;
            }
            if(i==499)check(m.wakes==0&&m.hits==0,"low first flight");
            if(i==1417)check(m.wakes==0&&m.hits==0,"too easy");
        }
        check(m.hits==3&&m.wakes==2&&m.doubled==2&&firstWake==1420,"bank sequence");
        check(f.island()==2&&f.doubled(),"sea lost double");
        f.reset(735,false);
        check(f.clouds==0&&f.cloudRuns==0&&!f.celebrate&&f.cloudAward==0,"reset");
        for(int k=0;k<4800;k++)f.step(true);
        check(f.clouds==0,"press held");
        f.reset(165,false);m=new Meter(f);
        int[] run=ComboTest.bonusKeys;
        cursor=0;key=false;
        for(int i=0;i<1920;i++){
            if(cursor<run.length && i==run[cursor]){cursor++;key=!key;}
            f.step(key);
        }
        check(m.hits==1&&m.doubled==1&&m.wakes==1&&m.paid==60,"double bonus");
        int hits=0,wakes=0,paid=0,doubles=0,jumps=0;
        for(int i=0;i<96;i++){
            Pilot p=new Pilot(i%2);p.reset(i);
            f=p.runner;f.reset(i,i%3==1,i%3==2);m=new Meter(f);
            int expected=0,events=0;boolean touched=false,ready=true;
            int prevJump=0;
            while(f.time<90&&!f.over){
                boolean wasGrounded=f.onGround;
                double y=f.y;
                boolean sailing=f.crossing;
                p.step();

                if(sailing&&!f.crossing){ready=true;continue;}
                if(f.jumps!=prevJump){prevJump=f.jumps;touched=false;}
                // At the apex a press can reverse velocity within one tick
                // (seed 45). Only an ascending contact counts, as in Meter.
                if(!touched&&!f.onGround && y>f.cloudLine() && f.y<=f.cloudLine() && f.vy<0){
                    if(ready&&!f.held&&f.vy< -85)expected++;
                    events++;touched=true;ready=false;
                }
                if(!wasGrounded&&f.onGround&&!touched&&f.lastAir>.36)ready=true;
                check(m.hits==events && m.hits==f.clouds && m.wakes==expected,"event mismatch");
            }
            jumps+=f.jumps;hits+=m.hits;wakes+=m.wakes;paid+=m.paid;doubles+=m.doubled;
        }
        System.out.printf("Cloud entries %d / %d launches (%.2f%%)%n",hits,jumps,100.0*hits/jumps);
        check(hits>100&&wakes>20&&wakes<hits&&doubles>0,"not enough coverage");
        System.out.printf("PASS 96 routes, %d clouds, %d bank wakes, %d x2, %d cloud points%n",hits,wakes,doubles,paid);
    }
}
