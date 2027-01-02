package studio.cloudhopper.game;

import java.util.Random;

/** Fork the same departure, changing only the 651 / 652 sea response. */
public final class ShoreWindow {
    public static void main(String[] args)throws Exception {
        int count=0,oldLoss=0,newLoss=0;
        Flight prior=new Flight(true),now=new Flight(true);
        for(int i=0;i<36;i++){
            long seed=new Random(0xcafece3812L+i*58843L).nextLong();
            Pilot pilot=new Pilot(1);
            pilot.precise=true;
            pilot.reset(i*137L+991);
            Flight f=pilot.runner;
            // Fixed legacy approach supplies identical entry speed and angle.
            f.priorFlight=true;
            f.reset(seed,false);
            prior.reset(seed,false);now.reset(seed,false);
            while(!f.over){
                boolean atSea=f.crossing;
                pilot.step();
                if(atSea||!f.crossing||!f.doubled())continue;
                for(int hold=15;hold<=93;hold+=2){
                    if(lost(f,prior,true,hold))oldLoss++;
                    if(lost(f,now,false,hold))newLoss++;
                    count++;
                }
            }
        }
        System.out.println("95% crossing, 40 holds: "+count+" entries, losses "+oldLoss+" -> "+newLoss);
        if(count==0||newLoss>=oldLoss)throw new AssertionError();
    }
    private static boolean lost(Flight f,Flight t,boolean legacy,int hold)throws Exception {
        Fork.copy(f,t);
        t.previousSea=legacy;
        t.priorFlight=false;
        t.center(true);
        int frames=0,pressed=0;
        while(t.crossing){
            boolean down=t.progress()*100>=95&&pressed<hold;
            if(down)pressed++;
            t.step(down);
            if(++frames>2200||!Double.isFinite(t.x+t.y+t.speed)||t.vx<=0||
                    t.y>t.terrain.height(t.x)+.06)throw new AssertionError("invalid crossing");
        }
        return !t.doubled();
    }
}
