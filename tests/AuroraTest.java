package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;

/** Rates apply only to newly crossed meters and to the event being paid. */
public final class AuroraTest {
    static Flight air(int rate) {
        Flight f=new Flight();f.reset(7,false);
        f.x=Flight.START+100;f.y=-112;f.vx=450;f.vy=-310;
        f.travel=f.x-Flight.START;f.paidMeters=f.meters();
        f.air=.11;f.onGround=false;f.center(true);
        f.chain=rate==1?0:4;
        f.doubleTime=f.longest=f.currentDouble=rate==3?30:rate==2?15:0;
        check(f.multiplier()==rate,"initial rate");
        return f;
    }
    static void rewards(int rate) {
        Flight f=air(rate);Flight.Ridge r=f.terrain;
        for(int i=0;i<r.count && (f.letters==0||f.stars==0||f.boosts==0);i++){
            f.cx=r.itemX(i);f.cy=r.iy[i];f.collect(f.cx,f.cy);
            int base=100*f.letters+12*f.stars+20*f.boosts;
            check(f.points==base && f.extra==(rate-1)*base,"pickup "+rate);
        }
        check(f.letters*f.stars*f.boosts>0,"pickup coverage");
        f=air(rate);f.y=Flight.CLOUD_LINE+.1;f.center(true);f.step(false);
        check(f.clouds==1 && f.cloudAward==rate*Flight.CLOUD_POINTS,"cloud "+rate);
        f=air(rate);f.lifting=f.pending=true;int raw=45+15*(f.chain+1);f.step(false);
        check(f.landingValue==rate*raw && f.extra==(rate-1)*raw,"slide "+rate);
    }
    static void threshold() {
        Flight f=air(2);int[] events={0};
        f.listener=e->{if(e==Flight.AURORA)events[0]++;};
        f.factor=180;f.points=143;f.extra=32;
        f.currentDouble=f.doubleTime=f.longest=30-2*Flight.STEP;
        f.x=f.terrain.departure(0)+1;f.y=-92;f.vx=800;f.vy=-515;
        f.travel=f.x-Flight.START;f.paidMeters=f.meters();f.center(true);
        int expected=f.points+f.meters()+f.extra;
        for(int k=1;k<=240;k++){
            int m=f.meters();f.step(false);
            int rate=k==1?2:3;
            expected+=rate*(f.meters()-m);
            check(f.crossing && f.points==143,"unprompted crossing bonus");
            check(f.multiplier()==rate && events[0]==rate-2,"threshold "+k);
            check(f.score()==expected*180/100,"distance or prior score changed "+k);
        }
        check(Math.abs(f.auroraTime-238*Flight.STEP)<1e-7,"triple duration");
        f.reset(7,false);check(f.auroraTime==0 && f.multiplier()==1,"reset");
        f.doubleTime=66;f.longest=23;f.chain=6;f.currentDouble=1;f.step(false);
        check(f.multiplier()==2 && events[0]==1,"separate streaks must not combine");
    }
    static boolean continuous(int seed) {
        Pilot p=new Pilot(1);p.reset(seed);p.precise=true;Flight f=p.runner;f.reset(seed,false);
        int[] signals={0};f.listener=e->{if(e==Flight.AURORA)signals[0]++;};
        int starts=0,ends=0;
        while(!f.over){
            boolean before=f.aurora();p.step();
            if(f.aurora()&&!before)starts++;
            if(!f.aurora()&&before){
                check(f.multiplier()==1&&f.currentDouble==0,"break");ends++;
            }
        }
        check(starts>0&&starts==signals[0]&&f.auroraTime>0,"uninterrupted run "+seed);
        check(starts-ends==(f.aurora()?1:0),"unbalanced aurora transitions");
        return ends==0&&f.aurora();
    }
    public static void main(String[] args) {
        threshold();
        Flight edge=new Flight();edge.reset(1,false);
        edge.chain=6;edge.currentDouble=edge.longest=edge.doubleTime=30-Flight.STEP;
        edge.x=.48*edge.terrain.edges[1]+.52*edge.terrain.edges[2];edge.y=edge.terrain.height(edge.x)-.8;
        edge.vx=555;edge.vy=920;edge.air=1.2;edge.onGround=false;edge.travel=edge.x-Flight.START;
        edge.paidMeters=edge.meters();edge.center(true);
        int[] flashes={0};edge.listener=e->{if(e==Flight.AURORA)flashes[0]++;};
        edge.step(false);
        check(flashes[0]==0&&edge.longest<30&&edge.auroraTime==0&&!edge.doubled(),"ghost aurora");
        for(int i=1;i<=3;i++)rewards(i);
        // A route change can swap which pilot holds to sunset. Exercise both outcomes.
        int kept=0;int[] routes={39,139,365,9,0,1,2,3,4,5,6,7,8,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31};
        for(int seed:routes)if(continuous(seed))kept++;
        check(kept>0&&kept<routes.length,"missing sustained or interrupted aurora");
        System.out.println("PASS threshold, distance, all pickup types, cloud, slide, nest, breaks, reset, held and interrupted pilot runs");
    }
}
