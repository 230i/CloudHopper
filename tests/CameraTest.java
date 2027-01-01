package studio.cloudhopper.game;
import java.util.Locale;
import static java.lang.Math.*;
import static studio.cloudhopper.game.FlightTest.check;

/** Use the same Flight at the same tick for both lenses. Units are logical
 * pixels in a 1080 by 540 viewport. Frame counts refer to sampling, not GPU FPS. */
public final class CameraTest {
    static final class Probe {
        final Lens lens=new Lens();
        final boolean fixed;
        double oldZ,lastX,oldY,prevSpeed,drift,variation,fast,peak,low=2,high;
        long frames,ticks,reverse,moving,nearEdge;
        final int[] histogram=new int[2048];
        Probe(boolean lock){fixed=lock;}
        void reset(Flight f){
            lens.reset(fixed);
            oldZ=lens.scale;oldY=lens.origin+130*oldZ;lastX=f.x;prevSpeed=0;
        }
        void sample(Flight f,int tick){
            double z0=lens.scale,y0=lens.origin+130*z0;
            lens.step(f);ticks++;
            double z=lens.scale,y=lens.origin+130*z;
            double center=lens.origin+z*f.cy,bottom=lens.origin+z*f.y;
            check(center>=53.999&&bottom<=472.001,"visibility");
            check(z>=Lens.FAR&&z<=Lens.NEAR&&(!fixed||z==Lens.FIXED),"zoom");
            check(abs(z-z0)*240<=.20801,"zoom rate");
            double v=(y-y0)*240;
            check(abs(v)<355&&abs(v-prevSpeed)*240<3500,"vertical jerk");
            prevSpeed=v;
            if(center<=54.001||bottom>=471.999)nearEdge++;
            if(tick%4!=0)return;
            double dz=z-oldZ,dy=y-oldY;
            low=min(low,z);high=max(high,z);fast=max(fast,abs(dz)*60);
            drift+=abs(dy);variation+=abs(dz);peak=max(peak,abs(dy)*60);
            histogram[(int)(abs(dy)*60)]++;
            if(abs(dy)*60>=1)moving++;
            // An initially forward patch at 75% width should never back up.
            if(674*dz/oldZ-(f.x-lastX)*z>.001)reverse++;
            frames++;lastX=f.x;oldZ=z;oldY=y;
        }
        void result(){
            int p95=0;
            for(int i=0,s=0;i<histogram.length;i++){
                s+=histogram[i];
                if(s>=frames*.95){p95=i;break;}
            }
            check(reverse==0&&nearEdge==0,"reversal or edge clamp");
            check(3600*drift/frames<(fixed?1650:1450)&&p95<=145,"terrain motion "+(3600*drift/frames)+" "+p95);
            if(!fixed)check(high-low>.19&&variation/frames*3600<4.5,"missing or excessive natural zoom");
            System.out.printf(Locale.ROOT,
              "PASS %s ticks=%d samples60=%d scale=%.3f..%.3f abs_zoom_per_min=%.4f zoom_peak=%.4f y130_abs_per_min=%.2f y130_p95=%d y130_peak=%.2f reverse=%d clamps=%d%n",
              fixed?"Fixed":"Natural",ticks,frames,low,high,3600*variation/frames,fast,3600*drift/frames,p95,peak,reverse,nearEdge);
        }
    }
    static void interpolation(int hz){
        Flight f=new Flight();f.reset(69,true);
        Lens lens=new Lens();lens.reset();
        SceneFrame s=new SceneFrame();s.reset(f,lens);
        double error=0,offset=0,prev=f.x;
        int steps=0;
        for(int i=1;i<=hz*30;i++){
            long ns=round(i*1e9/hz);
            long ms=ns/1000000;
            while((steps+1)*1000L<=ms*240L){
                s.save(f,lens);f.step((steps/111)%2==0);lens.step(f);steps++;
            }
            double current=f.x;
            s.sample(f,lens,ns*240e-9-steps);
            check(f.x==current&&s.x>=prev-1e-7&&s.x<=current+1e-7,"scroll chronology");
            check(s.scale>=Lens.FAR&&s.scale<=Lens.NEAR&&s.cy*s.scale+s.origin>=53.999,"subframe bounds");
            double t=ns*240e-9-steps;
            error=max(error,abs(t-min(1,t))/240);
            offset=max(offset,current-s.x);prev=s.x;
        }
        check(error<.00101&&offset<5.51&&steps==7200,"display phase");
        System.out.printf(Locale.ROOT,"PASS %d Hz model, %d displayed frames, %d ticks, phase clamp <= %.3f ms%n",hz,hz*30,steps,error*1000);
    }
    public static void main(String[] args){
        Probe fixed=new Probe(true),soft=new Probe(false);
        for(int n=0;n<96;n++){
            Pilot p=new Pilot(n%2);p.reset(n);Flight f=p.runner;f.reset(n,false);
            fixed.reset(f);soft.reset(f);
            for(int i=1;!f.over&&i<=720000;i++){
                p.step();fixed.sample(f,i);soft.sample(f,i);
            }
            check(f.over,"no sunset");
        }
        fixed.result();soft.result();
        for(int hz:new int[]{30,60,90,120,144})interpolation(hz);
    }
}
