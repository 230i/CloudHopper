package studio.cloudhopper.game;
import java.util.Random;
public final class FlightTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static Flight playback(int fps){
        long last=0;
        double carry=0;
        Flight f=new Flight();f.reset(7182,true);
        int event=0;long next=540;boolean down=true;
        for(int i=1;i<=fps*60;i++){
            long frame=Math.round(i*1000.0/fps);
            while(last<frame){
                long end=Math.min(next,frame);
                carry+=(end-last)*.001;
                while(carry+1e-12>=Flight.STEP){
                    f.step(down);carry-=Flight.STEP;
                }
                if(end==next){
                    down=!down;next+=270+(++event*167)%630;
                }
                last=end;
            }
        }
        return f;
    }
    public static void main(String[] args){
        Flight f=new Flight();
        for(int i=0;i<240*20;i++)f.step(true);
        check(f.jumps==0,"Holding must stay anchored");
        f.reset(111,true);
        while(f.time<.58)f.step(true);
        while(f.jumps<1&&f.time<3)f.step(false);
        double ascent=f.vy;
        while(!f.onGround&&f.time<5)f.step(false);
        check(f.clean==0&&f.pending&&f.high>150&&ascent < -480,"Clean first launch");
        System.out.printf("First landing t=%.4f x=%.2f peak clearance=%.2f clean=%d%n",f.time,f.x,f.high,f.clean);
        f.reset(111,true);
        while(f.time<.39)f.step(true);
        while(f.jumps<1&&f.time<3)f.step(false);
        while(!f.onGround&&f.time<5)f.step(false);
        check(f.bumps==1&&f.speed<400,"An uphill hit must cost momentum");
        Flight reference=playback(60);
        for(int fps:new int[]{24,30,60,90,120,144}){
            f=playback(fps);
            check(f.x==reference.x&&f.y==reference.y&&f.vx==reference.vx&&f.vy==reference.vy&&f.jumps==reference.jumps,"Refresh mismatch");
            System.out.printf("%3d Hz same input: x=%.6f y=%.6f jumps=%d%n",fps,f.x,f.y,f.jumps);
        }
        Random rng=new Random(1112);
        long steps=0;
        for(int i=0;i<140;i++){
            f.reset(rng.nextLong(),(i&1)==0);
            boolean pressed=false;
            for(int j=0;j<240*(i==0?1750:(f.free?90:240));j++){
                if(j%11==0 && rng.nextDouble()<.16)pressed=!pressed;
                double lastX=f.x;
                f.step(pressed);
                check(Double.isFinite(f.x+f.y+f.vx+f.vy),"Invalid coordinates");
                check(f.x>lastX&&f.x-lastX<=Flight.LIMIT*Flight.STEP+1.e-5,"Motion discontinuity");
                check(f.y<=f.terrain.height(f.x)+.06,"Terrain penetration");
                check(f.speed>0&&f.speed<2700,"Invalid velocity");
                steps++;
                if(f.over)break;
            }
            if(i==0)check(f.x>f.terrain.edges[Flight.Ridge.N],"Loop boundary");
            check(f.over!=f.free,"Timer");
            if(f.over){
                check(Math.abs(f.spent-Flight.DAY-f.recovered)<.01,"Checkpoint bonus");
                double x=f.x;f.step(false);check(x==f.x,"Simulation must stop");
            }
        }
        System.out.println("PASS "+steps+" simulation steps, 140 runs");
    }
}
