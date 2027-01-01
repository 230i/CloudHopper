package studio.cloudhopper.game;

/** Check the actual player input path, predicted contact, pickup consumption
 * and daily computer pilots. Runs on a desktop JVM without Android. */
public final class RouteTest {
    public static void main(String[] args){
        Flight a=new Flight(),b=new Flight();
        a.reset(719,true);b.reset(719,true);
        int predictions=0;double max=0;
        for(int i=0;i<550;i++){
            boolean held=i<139;
            a.step(held);b.step(held);
            if(!a.onGround&&a.air>.12){
                double target=a.forecast(false);
                Flight copy=new Flight();
                copy.reset(719,true);
                for(int j=0;j<=i;j++)copy.step(j<139);
                while(!copy.onGround)copy.step(false);
                max=Math.max(max,Math.abs(target-copy.x));predictions++;
            }
            FlightTest.check(a.x==b.x&&a.y==b.y&&a.vx==b.vx&&a.vy==b.vy,"Guide changed physics");
        }
        FlightTest.check(predictions>170&&max<4,"First flight forecast discrepancy");
        FlightTest.check(a.stars==5 && a.letters==0 && a.points==60,"Opening stamps");
        System.out.printf("Tested %d forecasts, largest opening error %.3f world units%n",predictions,max);
        for(int level=0;level<2;level++){
            for(int day=20261201;day<=20261231;day++){
                Pilot p=new Pilot(level),q=new Pilot(level);
                p.reset(day);q.reset(day);
                while(!p.runner.over && p.runner.time<250){
                    p.step();q.step();Flight f=p.runner;
                    FlightTest.check(f.x==q.runner.x&&f.speed==q.runner.speed,"Daily replay mismatch");
                    FlightTest.check(f.x<=Flight.START+Flight.FINISH*10+Flight.STEP*Flight.LIMIT,"Finish overshoot");
                }
                FlightTest.check(p.runner.over,"Stalled AI");
            }
        }
        System.out.println("PASS 62 deterministic rival replays");
    }
}
