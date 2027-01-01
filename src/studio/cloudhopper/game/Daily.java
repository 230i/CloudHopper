package studio.cloudhopper.game;

import java.time.LocalDate;

/** One local date per run. Repeated reads of the same physics step add nothing. */
final class Daily {
    int day,type,progress,goal;
    boolean won,failed;
    private int section,baseline,previous;
    int startSlides,prevSlides;
    boolean slide;

    void begin(int day,boolean wonBefore){
        this.day=day;
        long ordinal=LocalDate.of(day/10000,day/100%100,day%100).toEpochDay();
        type=(int)Math.floorMod(ordinal,3L);
        goal=type==0?1:type==1?5:12;
        won=wonBefore;
        failed=false;
        progress=won?goal:0;
        section=baseline=previous=startSlides=prevSlides=0;slide=wonBefore;
    }

    void step(Flight f){
        if(day==0||won||failed||!f.classic())return;
        if(type==0){
            // Entries survive both a broken chain and a rough shore landing.
            if(f.entries>0||f.doubled())failed=true;
            else if(f.gates>=1){if(f.activeSlides>0)progress=goal;else failed=true;}
        }else{
            // The next coast can yield a coin before the landing tick increments gates.
            // Move the baseline on departure and include any pickup ON this step.
            int current=f.gates+(f.crossing?1:0);
            if(current!=section){section=current;baseline=previous;startSlides=prevSlides;}
            previous=type==1?f.activeSlides:f.stars;
            prevSlides=f.activeSlides;
            slide=f.activeSlides>startSlides;
            int local=Math.min(goal,previous-baseline);
            progress=type==2?local:Math.max(progress,local);
        }
        // The sunset step can still contain a valid landing or pickup.
        if(progress==goal&&(type!=2||slide))won=true;
        else if(f.over)failed=true;
    }

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        day=c.value(day);
        type=c.value(type);
        progress=c.value(progress);
        goal=c.value(goal);
        won=c.value(won);
        failed=c.value(failed);
        section=c.value(section);
        baseline=c.value(baseline);
        previous=c.value(previous);
    }
}
