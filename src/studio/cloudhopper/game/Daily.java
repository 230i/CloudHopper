package studio.cloudhopper.game;

import java.time.LocalDate;

/** One local date per run. Repeated reads of the same physics step add nothing. */
final class Daily {
    int day,type,progress,goal;
    boolean won,failed;
    private int section,baseline,previous;

    void begin(int day,boolean wonBefore){
        this.day=day;
        long ordinal=LocalDate.of(day/10000,day/100%100,day%100).toEpochDay();
        type=(int)Math.floorMod(ordinal,3L);
        goal=type==0?1:type==1?5:12;
        won=wonBefore;
        failed=false;
        progress=won?goal:0;
        section=baseline=previous=0;
    }

    void step(Flight f){
        if(day==0||won||failed||!f.classic())return;
        if(type==0){
            // Entries survive both a broken chain and a rough shore landing.
            if(f.entries>0||f.doubled())failed=true;
            else if(f.gates>=1)progress=goal;
        }else{
            // The next coast can yield a coin before the landing tick increments gates.
            // Move the baseline on departure and include any pickup ON this step.
            int current=f.gates+(f.crossing?1:0);
            if(current!=section){section=current;baseline=previous;}
            previous=type==1?f.clean:f.stars;
            progress=Math.max(progress,Math.min(goal,previous-baseline));
        }
        // The sunset step can still contain a valid landing or pickup.
        if(progress==goal)won=true;
        else if(f.over)failed=true;
    }
}
