package studio.cloudhopper.game;

/** Explore a repeatable first valley with millisecond input events. */
public final class LaunchTest {
    public static void main(String[] args){
        System.out.println("hold(ms)   launch(s)   air(s)   distance(m)   contact");
        for(int ms=300;ms<=960;ms+=10){
            Flight f=new Flight();
            f.reset(14,true);
            int ticks=(int)Math.floor(ms*.240);
            for(int i=0;i<ticks;i++)f.step(true);
            while(f.jumps<1&&f.time<3)f.step(false);
            if(f.jumps==0){
                System.out.printf("%8d     grounded%n",ms);continue;
            }
            double takeoff=f.time;
            while(!f.onGround&&f.time<6)f.step(false);
            System.out.printf("%8d    %8.3f   %6.3f   %11.2f   %s%n",ms,takeoff,f.time-takeoff,f.travel*.1,
                f.clean==1?"smooth":f.bumps==1?"uphill":"ordinary");
        }
    }
}
