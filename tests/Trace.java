package studio.cloudhopper.game;
import static java.lang.Math.*;
import java.util.Locale;
/** Per-tick trace of the first flight. No changes are applied to the state. */
public final class Trace {
    public static void main(String[] args) {
        Flight f=new Flight();f.reset(69,false);
        Lens lens=new Lens();lens.reset();
        System.out.println("tick,t_seconds,frame_30hz,press,grounded,event,x,y,vx,vy,speed,up_angle_deg,lens,origin,contact_screen_y");
        boolean landed=false;
        for(int n=0;n<=850;n++){
            boolean was=f.onGround,press=f.time<.580;
            if(n>0){f.step(press);lens.step(f);}
            String event="";
            if(was&&!f.onGround)event="launch";
            if(!was&&f.onGround){event="land";landed=true;}
            System.out.printf(Locale.ROOT,"%d,%.6f,%s,%d,%d,%s,%.4f,%.4f,%.4f,%.4f,%.4f,%.3f,%.6f,%.4f,%.4f%n",
                n,f.time,n%8==0?Integer.toString(n/8):"",press?1:0,f.onGround?1:0,event,
                f.x,f.y,f.vx,f.vy,hypot(f.vx,f.vy),toDegrees(atan2(-f.vy,f.vx)),lens.scale,lens.origin,lens.origin+f.y*lens.scale);
        }
        if(!landed)throw new AssertionError("First flight did not finish");
    }
}
