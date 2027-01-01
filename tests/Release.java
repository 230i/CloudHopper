package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
/** Emits contact results at fixed requested hold times. */
public final class Release {
    public static void main(String[] args){
        int good=0,hits=0;
        System.out.println("requested_ms,held_ticks,lift_s,lift_angle,air_s,vx_in,vx_out,contact,min_scale_ratio");
        for(int ms=400;ms<=700;ms+=3){
            Flight f=new Flight();f.reset(69,false);
            Lens l=new Lens();l.reset();
            int count=0;double lift=0,angle=0,scale=0,lowest=2,last=0;
            for(int i=0;i<1000;i++) {
                boolean was=f.onGround,pressed=f.time<ms*.001;
                if(pressed)count++;
                last=f.vx;f.step(pressed);l.step(f);
                if(was&&!f.onGround){
                    lift=f.time;angle=toDegrees(atan2(-f.vy,f.vx));scale=l.scale;
                }
                if(!f.onGround)lowest=min(lowest,l.scale);
                if(!was&&f.onGround)break;
            }
            if(!f.onGround || f.lastAir<=0 || f.jumps!=1)throw new AssertionError("No first landing at "+ms);
            good+=f.pending?1:0;hits+=f.bumps;
            System.out.printf(Locale.ROOT,"%d,%d,%.5f,%.3f,%.5f,%.3f,%.3f,%s,%.6f%n",
                ms,count,lift,angle,f.lastAir,last,f.vx,f.pending?"entry":f.bumps>0?"hit":"ordinary",lowest/scale);
            if(args.length!=0 && ms==580 &&
                (angle<39 || angle>40.5 || f.lastAir<2.0 || f.lastAir>2.6 || lowest>scale-.04 || scale<.736 || !f.pending))
                throw new AssertionError("Opening arc changed");
        }
        if(args.length!=0 && (good<45||hits>40||hits<5))throw new AssertionError("Release window changed");
    }
}
