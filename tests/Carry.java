package studio.cloudhopper.game;
import java.util.Locale;
import static studio.cloudhopper.game.FlightTest.check;

/** Energy ledger at each contact with the following lift from the same slope. */
public final class Carry {
    public static void main(String[] args) {
        System.out.println("seed,prior_chain,kind,contact_tick,v_before,v_after,keep,vx_before,vx_after,next_lift,ground_s,next_vx,next_speed");
        Locale.setDefault(Locale.ROOT);
        for(int seed=0;seed<96;seed++){
            Pilot p=new Pilot(seed%2);p.reset(seed);
            Flight f=p.runner;f.reset(seed,false);
            int landed=-1;String rec="";
            for(int i=1;i<=720000&&!f.over;i++){
                boolean g=f.onGround,sea=f.crossing;
                int clean=f.clean,bumps=f.bumps,chain=f.chain;
                double pre=f.speed,vx=f.vx;
                p.step();
                if(f.crossing||sea){landed=-1;continue;}
                if(!g&&f.onGround){
                    landed=-1;
                    if(f.lastAir+1e-9<Flight.MIN_ARC)continue;
                    String kind=f.pending?"entry":f.bumps>bumps?"bump":"touch";
                    // v_before was sampled 0..1 step before exact contact.
                    if(f.pending)check(f.speed<=pre+16.1,"energy overshoot");
                    landed=i;
                    rec=String.format(Locale.ROOT,"%d,%d,%s,%d,%.4f,%.4f,%.6f,%.4f,%.4f",seed,chain,kind,i,pre,f.speed,f.speed/pre,vx,f.vx);
                }else if(g&&!f.onGround&&landed>0){
                    System.out.printf("%s,%d,%.6f,%.4f,%.4f%n",rec,i,(i-landed)/240.,f.vx,f.speed);
                    landed=-1;
                }
            }
        }
    }
}
