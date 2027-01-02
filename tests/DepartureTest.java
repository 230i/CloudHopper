package studio.cloudhopper.game;

import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

public final class DepartureTest {
    public static void main(String[] args){
        Flight f=new Flight();f.reset(735,false);
        Departure d=new Departure();
        for(int hz:new int[]{24,30,60,90,120,144,240}){
            double x=0,y=0;
            for(int i=0;i<=ceil(Departure.SECONDS*hz);i++){
                double t=i/(double)hz;
                d.sample(t,2.2+t,f.vx,f.vy);
                check(d.size==1f,"constant drawing scale");
                if(i==0)check(d.sleep==1&&d.inside,"must start asleep");
                else check(hypot(x-d.x,y-d.y)*hz<650,"pose jump");
                x=d.x;y=d.y;
            }
            check(abs(x)+abs(y)<.001&&abs(d.size-1)<.001&&d.wing==7&&!d.inside,"contact");
            check(abs(d.angle-.86*toDegrees(f.tilt))<.01,"first tangent");
        }
        d.sample(Departure.SECONDS-.0001,0,f.vx,f.vy);
        check(abs(-d.x/.0001-f.vx)<1&&abs(-d.y/.0001-f.vy)<1,"exit velocity");
        System.out.println("PASS roost to slope, position, size and tangent at 24–240 Hz");
        int[] totals=new int[5];
        for(int pet=0;pet<4;pet++){
            int id=pet;
            int[] hit=new int[5];
            for(int seed=0;seed<24;seed++){
                Pilot pilot=new Pilot(seed%2);pilot.reset(seed);
                Flight run=pilot.runner;run.reset(seed,false);
                CallTiming cadence=new CallTiming();
                run.listener=event->{
                    int kind;
                    if(event==Flight.CHIRP)kind=Calls.launch(run);
                    else if(event==Flight.ANSWER)kind=Calls.CLOUD;
                    else if(event==Flight.DOUBLE)kind=Calls.STREAK;
                    else if(event==Flight.BUMP)kind=Calls.IMPACT;
                    else return;
                    if(!cadence.allow(run,kind,31))return;
                    int clip=Calls.index(id,kind);
                    check(run.time>=cadence.until+.12,"voices overlap");
                    float rate=Calls.rate(run,kind);
                    check(rate>=.90&&rate<=1.12,"unnatural register");
                    check(!cadence.allow(run,kind,31^(1<<kind)),"muted event");
                    cadence.accepted(run,kind,clip);
                    check(abs(cadence.until-run.time-Calls.duration(clip)/rate)<1e-8,"cadence length");
                    hit[kind]++;totals[kind]++;
                };
                while(!run.over&&run.time<3000)pilot.step();
                check(run.over,"incomplete");
            }
            for(int n:hit)check(n>0,"missing role");
            System.out.println("PASS "+Calls.FILES[Calls.index(pet,0)]+" "+java.util.Arrays.toString(hit));
        }
        System.out.println("PASS 4 species, 96 days, 5 roles, no overlap: "+java.util.Arrays.toString(totals));
    }
}
