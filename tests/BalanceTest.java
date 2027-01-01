package studio.cloudhopper.game;
import static studio.cloudhopper.game.FlightTest.check;

/** An unattended press should not replace a timed launch. */
public final class BalanceTest {
    public static void main(String[] args){
        int pilots=0;
        for(int i=0;i<31;i++){
            int day=20270101+i;
            long seed=DayRoute.seed(day);
            Flight held=new Flight();held.reset(seed,false);
            Daily task=new Daily();task.begin(day,false);
            while(!held.over&&held.time<400){held.step(true);task.step(held);}
            check(held.over&&!task.won&&held.island()<4&&held.clean==0,"held "+day);
            Pilot pilot=new Pilot(i%2);pilot.reset(seed);
            Flight f=pilot.runner;f.reset(seed,false);
            while(!f.over&&f.time<400)pilot.step();
            check(f.over&&f.score()>held.score()&&f.clean>0,"timed "+day);
            if(f.island()>=5)pilots++;
        }
        check(pilots>=25,"timed routes");
        for(int length:new int[]{Flight.FINISH,Flight.LONG_FINISH}){
            Pilot p=new Pilot(0);p.reset(20270101);
            Flight f=p.runner;f.finish=length;
            while(!f.over&&f.time<400)p.step();
            check(f.over&&f.meters()==length,"night finish "+length);
        }
        System.out.println("PASS 31 held vs timed routes and both night distances");
    }
}
