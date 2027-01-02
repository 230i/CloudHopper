package studio.cloudhopper.game;
import java.util.*;
import static studio.cloudhopper.game.FlightTest.check;
import static java.lang.Math.*;

public class UpdateTest {
    public static void main(String[] args) {
        Locale.setDefault(Locale.ROOT);
        Journal j=new Journal();
        Flight f=new Flight();
        f.reset(13,true);j.begin(f);f.time=1;f.stars=f.clean=100;f.travel=120000;
        check(!j.update(f)&&j.rank==0&&f.factor==100,"free isolation");
        f.reset(13,false,true);j.begin(f);f.time=1;f.stars=f.clean=100;f.travel=120000;
        check(!j.update(f)&&j.rank==0&&f.factor==100,"night isolation");
        f.reset(13,false);j.begin(f);f.time=1;f.stars=15;
        check(!j.update(f)&&j.best[0]==0,"unbanked stars");
        f.steered=true;f.activeSlides=f.clean=1;
        check(j.update(f)&&!j.update(f)&&j.best[0]==15,"dedup");
        Journal saved=new Journal();saved.load(j.rank,j.best[0],j.best[1],j.best[2]);
        f.reset(22,false);saved.begin(f);f.time=3;f.steered=true;f.activeSlides=f.clean=3;f.travel=11000;
        check(saved.update(f)&&saved.rank==1&&f.factor==100&&saved.update(f)&&saved.best[2]==1&&!saved.update(f),"new island progress and idempotence");
        f.reset(21,false);saved.begin(f);f.travel=1000;f.points=500;f.extra=100;
        check(f.factor==110&&f.score()==770,"next score");
        j.load(9,7,5,0);
        f.reset(25,false);j.begin(f);f.time=51;f.doubleTime=41;f.longest=20.999;
        check(j.update(f)&&j.rank==9&&j.best[2]==20,"cumulative leak");
        f.longest=21;check(j.update(f)&&j.rank==10&&f.factor==190,"21 s");
        f.reset(27,false);j.begin(f);f.time=1;
        check(f.factor==200&&!j.update(f),"level 10");
        System.out.println("PASS classic only, personal best, restore, 21 s unbroken, next-run score, cap");
        Set<String> clips=new HashSet<>();
        for(int pet=0;pet<4;pet++)for(int i=0;i<5;i++){
            int clip=Calls.index(pet,i);
            check(Calls.FILES[clip].equals(new String[]{"finch","gentoo","cat","glider"}[pet]+(i+1)),"wrong pet");
            check(clips.add(Calls.FILES[clip])&&Calls.duration(clip)>.15,"voice");
        }
        System.out.println("PASS 20 action-specific animal clips");
        double delta=0,motion=0,fade=0,mist=0,veil=0;
        int n=0;int[] records=new int[9];int[] actions=new int[5];
        Journal jo=new Journal();
        for(int trial=0;trial<=96;trial++){
            // Additional control replay for the final unbroken-streak objective.
            int seed=trial<96?trial:97;
            Pilot p=new Pilot(trial==96?1:seed%2);p.reset(seed);p.precise=trial==96;Flight r=p.runner;r.reset(seed,false);jo.begin(r);
            r.listener=(e)->{
                if(e==Flight.CHIRP)actions[Calls.launch(r)]++;
                if(e==Flight.ANSWER)actions[2]++;
                if(e==Flight.DOUBLE)actions[3]++;
                if(e==Flight.BUMP&&r.lastAir>.62&&!r.crossing)actions[4]++;
            };
            double d=78,c=0,b=0,s=0,v=0;
            int old=0;
            for(int t=0;!r.over;t++){
                p.step();
                if(r.gates!=old){old=r.gates;n++;delta=max(delta,abs(d-Daylight.left(r)));}
                double next=Daylight.left(r);
                double col=r.gates+Daylight.palette(r.progress());
                double fog=Daylight.mist(r.y),depth=Daylight.cloud(r.y);
                if(t%4==0){
                    motion=max(motion,abs(c-col));
                    fade=max(fade,abs(b-Daylight.night(next)));
                    mist=max(mist,abs(s-fog));veil=max(veil,abs(v-depth));
                    c=col;b=Daylight.night(next);s=fog;v=depth;
                }
                d=next;
                if(t%4==0)jo.update(r);
            }
            for(int i=0;i<9;i++){
                int val=new int[]{r.meters(),r.stars,r.clean,r.letters,r.maxChain,r.island(),r.clouds,(int)r.longest,r.entries}[i];
                records[i]=max(records[i],val);
            }
        }
        System.out.println("actions before audio cooldown "+Arrays.toString(actions));
        System.out.println("96 days and 1 endurance replay, independent maxima "+Arrays.toString(records)+" journal progression "+jo.rank);
        System.out.printf("arrivals=%d max step in visual seconds at contact %.8f. 60Hz deltas island %.5f night %.5f mist %.5f veil %.5f%n",n,delta,motion,fade,mist,veil);
        check(n>250&&delta<.01&&motion<.026&&fade<.019&&mist<.15,"transition");
        for(int a:actions)check(a>0,"missing action");
        for(int[] row:Journal.ROUTES)for(int k=0;k<6;k+=2)check(records[row[k]]>=row[k+1],"target unreachable");
        System.out.println("PASS daylight, bank, landfall and all 60 goals");
    }
}
