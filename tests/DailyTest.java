package studio.cloudhopper.game;

import java.time.LocalDate;

public final class DailyTest {
    private static final int DAY0=20261230,DAY1=20261231,DAY2=20270101;
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    public static void main(String[] args){
        Daily d=new Daily();
        LocalDate date=LocalDate.of(2023,12,1);
        int before=-1;
        for(int i=0;i<1500;i++,date=date.plusDays(1)){
            d.begin(10000*date.getYear()+100*date.getMonthValue()+date.getDayOfMonth(),false);
            check(i==0||d.type==(before+1)%3,"date rotation");
            before=d.type;
        }
        Flight f=new Flight();
        for(int day:new int[]{DAY0,DAY1,DAY2}){
            d.begin(day,false);
            for(boolean race:new boolean[]{true,false}){
                f.reset(735,!race,race);f.entries=1;f.activeSlides=7;f.stars=22;f.over=true;
                d.step(f);
                check(!d.won&&!d.failed&&d.progress==0,"mode isolation");
            }
            d.begin(day,true);
            f.reset(735,false);f.entries=3;f.over=true;d.step(f);
            check(d.won&&!d.failed&&d.progress==d.goal,"saved win");
        }
        f.reset(735,false);d.begin(DAY0,false);
        f.crossing=true;d.step(f);check(!d.won&&!d.failed,"premature arrival");
        f.crossing=false;f.gates=1;f.activeSlides=1;d.step(f);
        f.entries=1;f.over=true;d.step(f);
        check(d.won&&!d.failed&&d.progress==1,"won before later double");
        d.begin(DAY0,false);f.reset(735,false);
        f.entries=1;d.step(f);f.gates=1;d.step(f);
        check(d.failed&&!d.won,"lost streak still counts");
        d.begin(DAY0,false);f.reset(735,false);f.over=true;d.step(f);
        check(d.failed&&!d.won,"sunset before arrival");
        d.begin(DAY1,false);f.reset(735,false);
        f.activeSlides=4;d.step(f);d.step(f);
        check(d.progress==4&&!d.won,"pause and resume");
        f.crossing=true;d.step(f);f.crossing=false;f.gates++;f.activeSlides++;d.step(f);
        check(d.progress==4&&!d.won,"independent islands");
        f.activeSlides=9;f.over=true;d.step(f);
        check(d.won&&!d.failed&&d.goal==5,"last slide before sunset");
        d.begin(DAY2,false);f.reset(735,false);
        f.activeSlides=1;f.stars=11;d.step(f);
        f.crossing=true;f.stars++;d.step(f);d.step(f);
        check(!d.won&&d.progress==1,"coastal coins belong to next island");
        f.crossing=false;f.gates++;f.stars++;d.step(f);
        f.stars=23;d.step(f);check(!d.won&&!d.slide,"no carry across islands");f.activeSlides++;f.over=true;d.step(f);
        check(d.won&&d.progress==12&&!d.failed,"early and final pickups both count");
        d.begin(DAY2,false);f.reset(735,false);f.stars=16;d.step(f);check(!d.won,"idle win");f.activeSlides=1;d.step(f);
        check(d.won&&d.progress==12,"capped progress");

        // Verify attainability in full runs without injecting any points or counters.
        int[] wins=new int[3];
        for(int seed=0;seed<16;seed++){
            Pilot p=new Pilot(seed%2);p.reset(seed);
            f=p.runner;f.reset(seed,false);
            Daily[] all={new Daily(),new Daily(),new Daily()};
            all[0].begin(DAY0,false);all[1].begin(DAY1,false);all[2].begin(DAY2,false);
            while(!f.over&&f.time<3000){
                p.step();
                for(Daily run:all){run.step(f);run.step(f);}
            }
            check(f.over,"sunset");
            for(Daily run:all){
                check(run.won!=run.failed,"final state");
                if(run.won)wins[run.type]++;
            }
        }
        for(int n:wins)check(n>0,"unreachable challenge");
        System.out.println("PASS daily rotation, mode isolation, repeated saves, arrival, final tick and 16 full runs "+java.util.Arrays.toString(wins));
    }
}
