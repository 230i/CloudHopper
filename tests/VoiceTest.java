package studio.cloudhopper.game;
import java.util.Arrays;
import java.util.Locale;
import java.time.LocalDate;
import static studio.cloudhopper.game.FlightTest.check;

/** Both policies receive precisely the same physics stream. Successful loads assumed. */
public final class VoiceTest {
    static final class Check implements Flight.Listener {
        Flight f;
        final CallTiming cadence=new CallTiming();
        double legacyLast,legacyEnd,legacyCrash;
        int legacyPrev,legacyShort,shortCount;
        final int[] old=new int[5],current=new int[5];
        final int[] oldDuration={740,760,640,840,460};
        double seconds,busy,oldBusy;
        int repeats,missed;
        final boolean trace;
        Check(boolean t){trace=t;}
        void begin(Flight flight){
            f=flight;f.listener=this;
            legacyLast=legacyEnd=legacyCrash=-10;
            cadence.reset();legacyPrev=-1;
        }
        public void event(int type){
            int k;
            switch(type){
                case Flight.CHIRP:k=Calls.launch(f);break;
                case Flight.ANSWER:k=Calls.CLOUD;break;
                case Flight.DOUBLE:k=Calls.STREAK;break;
                case Flight.BUMP:if(f.lastAir<=.62||f.crossing)return;k=Calls.IMPACT;break;
                default:return;
            }
            double gap=f.time-legacyLast;
            boolean ok=gap>=(k==2?.80:k==3?.65:k==4?1.25:1.76)&&f.time>=legacyEnd+.045
                &&(k!=2||legacyLast>=f.time-f.air&&legacyPrev<=1)
                &&(k!=4||f.time-legacyCrash>=5.25);
            if(ok){
                if(legacyPrev==k&&gap<5)legacyShort++;
                legacyPrev=k;legacyLast=f.time;legacyEnd=f.time+oldDuration[k]*.001;
                if(k==4)legacyCrash=f.time;
                oldBusy+=oldDuration[k]*.001;old[k]++;
            }
            int clip=Calls.index(2,k);
            boolean accept=cadence.allow(f,k,CallTiming.ALL);
            check(!cadence.allow(f,k,CallTiming.ALL^(1<<k)),"muted action");
            if(trace)System.out.printf(Locale.ROOT,"tick=%d kind=%s old=%b new=%b%n",Math.round(f.time*240),Calls.FILES[clip],ok,accept);
            if(!accept){if(k==Calls.STREAK)missed++;return;}
            if(cadence.prior==k&&f.time-cadence.last<5)shortCount++;
            check(f.time>cadence.until+.119,"overlap");
            current[k]++;busy+=Calls.duration(clip)/Calls.rate(f,k);
            cadence.accepted(f,k,clip);
            check(!cadence.allow(f,k,CallTiming.ALL),"double fire");
        }
    }
    public static void main(String[] args){
        Locale.setDefault(Locale.ROOT);
        Check model=new Check(false);
        for(int i=0;i<96;i++){
            Pilot p=new Pilot(i%2);p.reset(i);Flight f=p.runner;f.reset(i,false);
            model.begin(f);
            while(!f.over&&f.time<3000)p.step();
            check(f.over,"incomplete");model.seconds+=f.time;
        }
        int a=Arrays.stream(model.old).sum(),b=Arrays.stream(model.current).sum();
        System.out.printf("cat events old %s new %s in %.2fs%n",Arrays.toString(model.old),Arrays.toString(model.current),model.seconds);
        System.out.printf("cat events/min %.2f -> %.2f; repeats within 5s %d -> %d; voice occupancy in seconds %.2f -> %.2f; streak skipped %d%n",a*60/model.seconds,b*60/model.seconds,model.legacyShort,model.shortCount,model.oldBusy,model.busy,model.missed);
        check(a>4000 && model.old[4]>1000, "unexpected baseline");
        check(model.seconds>10000&&b*60/model.seconds<14&&model.shortCount==0,"voice density");
        check(model.busy<model.seconds*.115,"voice crowding");
        check(model.current[3]>400&&model.missed==0 && model.current[2]>60 && model.current[4]>0,"significant sounds lost");
        Flight f=new Flight();f.reset(735,false);
        new Check(true).begin(f);boolean down=false;int k=0;
        for (int i=0;i<6230;i++) {
            if(k<ComboTest.events.length&&i==ComboTest.events[k]){down=!down;k++;}
            f.step(down);
        }
        int prev=-1;
        Flight g=new Flight();
        for (int i=0;i<370;i++) {
            LocalDate date=LocalDate.of(2026,12,28).plusDays(i);
            int d=date.getYear()*10000+date.getMonthValue()*100+date.getDayOfMonth();
            long seed=DayRoute.seed(d);
            f.reset(seed,false);g.reset(DayRoute.seed(d),false);
            check(f.terrain.rim(0)==g.terrain.rim(0)&&f.terrain.height(4856)==g.terrain.height(4856),"unstable route");
            check(DayRoute.first(d)!=prev,"palette repeated");
            prev=DayRoute.first(d);
        }
        System.out.println("PASS repeatable daily terrain, changed palette, 96-run cadence, muted actions");
    }
}
