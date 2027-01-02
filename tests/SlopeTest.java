package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;
import static java.lang.Math.*;
import java.util.Locale;
/** Inputs come from the normal fixed-step control path. No scores are injected. */
public final class SlopeTest {
    static void trace(boolean hold){
        Flight f=new Flight();f.terrain.courseVersion(true);f.reset(735,false);
        int cursor=0,contacts=0,lift=0;boolean button=false;
        for(int tick=1;tick<=6546;tick++){
            if(cursor<ComboTest.events.length&&tick-1==ComboTest.events[cursor]){cursor++;button=!button;}
            int n=f.clean;
            boolean ground=f.onGround;
            f.step(hold&&tick>=507||button);
            if(!ground&&f.onGround&&f.pending){
                contacts++;check(f.clean==n&&f.valley>f.x,"contact alone must not pay");
            }
            if(ground&&!f.onGround&&f.lifting)lift=tick;
            if(f.clean!=n){
                check(f.clean==n+1&&!f.onGround&&!f.pending&&tick-lift==23,"slide not confirmed on 24th tick");
            }
            if(hold&&tick==800){check(contacts==1&&!f.pending&&f.clean==0,"held onto next hill");return;}
            if(tick==3089)check(f.lifting&&!f.doubled()&&f.chain==2,"candidate double");
            if(tick==3112)check(f.doubled()&&f.landingValue==90&&f.entries==1,"third slide");
            if(tick==3604)check(f.doubled()&&f.landingValue==210,"next slide doubled");
        }
        check(f.boostLinks==1&&f.boosts==1&&f.hotCoast&&f.doubled()&&f.island()==2,"jet and coast");
        check(f.clean==10&&f.chain==8&&f.score()==6700,"reference ledger");
    }
    static void jet(){
        Flight active=new Flight(),reference=new Flight();
        active.reset(53,false);reference.reset(53,false);
        int i=0;while(!active.terrain.gust[i])i++;
        for(int j=0;j<reference.terrain.count;j++)if(reference.terrain.gust[j])reference.terrain.taken[j]=j;
        int hit=0;double best=0;
        for(int k=1;k<=7000;k++){
            active.step(true);reference.step(true);
            if(hit==0){
                check(active.x==reference.x&&active.speed==reference.speed,"instant teleport");
                if(active.boosts==1){
                    hit=k;check(active.terrain.taken[i]==i&&active.stars==reference.stars,"pickup isolation");
                    check(active.points-reference.points==20,"jet pts");
                }
            }else{
                check(active.boosts==1&&active.speed<=Flight.LIMIT,"duplicate or overspeed");
                best=max(best,active.speed-reference.speed);
                if(k==hit+80)break;
            }
        }
        check(hit>0&&best>30&&active.rush==0,"jet impulse");
        System.out.printf(Locale.ROOT,"PASS valley acceleration tick=%d peak difference=%.1f over 80 ticks%n",hit,best);
        active.reset(53,true);for(int k=0;k<active.terrain.count;k++)check(!active.terrain.gust[k],"free mode leak");
        active.reset(53,false,true);for(int k=0;k<active.terrain.count;k++)check(!active.terrain.gust[k],"night leak");
    }
    public static void main(String[] args){
        trace(false);trace(true);jet();
        Special seals=new Special();int won=0;
        int[] counts=new int[Special.COUNT];
        for(int seed=0;seed<96;seed++){
            Pilot p=new Pilot(seed%2);p.reset(seed);Flight f=p.runner;f.reset(seed,false);
            double prior=f.clock;int entries=0;Special one=new Special();one.begin();seals.begin();boolean seaCandidate=false;
            while(!f.over){
                boolean sea=f.crossing;int c=f.clean;double old=f.clock;int gates=f.gates;
                p.step();one.observe(f);seals.observe(f);
                if(sea&&!f.crossing){seaCandidate=f.pending;check(f.clean==c,"free coast credit");}
                if(seaCandidate&&!f.pending){if(f.clean>c)won++;seaCandidate=false;}
                if(f.doubled())entries++;
                if(!f.crossing&&!sea){
                    double next=Flight.bound(old-Flight.STEP*Daylight.rate(f.pace,gates),0,Flight.DAY);
                    check(abs(f.clock-next)<1e-7,"clock must not depend on bonus points");
                }
                check(abs(Flight.DAY+f.recovered-f.spent-f.clock)<1e-6&&f.clock>=0&&f.clock<=78,"day budget");
                check(abs(Daylight.left(f)-prior)<.10,"sun flicker");
                prior=Daylight.left(f);
            }
            one.update(f);seals.update(f);
            for(int i=0;i<counts.length;i++)if((one.mask&(1<<i))!=0)counts[i]++;
        }
        System.out.println(java.util.Arrays.toString(counts));
        // Exercise back-to-back hot landings on a separate, deterministic course.
        Pilot extra=new Pilot(1);extra.reset(173);Flight route=extra.runner;route.reset(173,false);seals.begin();
        while(!route.over&&route.time<600){extra.step();seals.observe(route);}
        seals.update(route);check(route.over&&(seals.mask&(1<<13))!=0,"two consecutive hot shores");
        check(seals.total()==Special.COUNT&&won>0,"special coverage");
        Special back=new Special();for(int i=0;i<Special.COUNT;i++)back.restore(i,seals.best[i]);
        check(back.total()==Special.COUNT,"restore");back.begin();check(back.earned==0&&back.total()==Special.COUNT,"reset cap");
        Special other=new Special();Flight free=new Flight();free.reset(999,true);
        free.boosts=20;free.hotCoast=free.soloCloud=true;free.time=1;
        check(!other.update(free)&&other.total()==0,"free seal leak");
        check(Daylight.rate(230,5)>Daylight.rate(920,5)&&Daylight.rate(920,5)>Daylight.rate(920,4),"forward rate");
        check(Daylight.rate(1100,0)>0&&Daylight.rate(1100,1)>0&&Daylight.bonus(2)<Daylight.bonus(1),"island pressure");
        System.out.println("PASS 96 runs. Per-seal qualifying counts "+java.util.Arrays.toString(counts)+" confirmed slides from a shore contact "+won);
    }
}
