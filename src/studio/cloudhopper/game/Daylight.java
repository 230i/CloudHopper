package studio.cloudhopper.game;
import static java.lang.Math.*;

/** Progress of the front over open water is a world coordinate. All terms
 * are continuous even if landing takes place well beyond the shoreline. */
final class Daylight {
    static float ease(double x){x=Flight.bound(x,0,1);return (float)(x*x*(3-2*x));}
    // Units of the dial per second. These are Cloud Hopper tuning constants.
    static final double BLEND=1-exp(-Flight.STEP/.84);
    static double rate(double vx,int passed){
        double speed=Flight.bound((vx-310)/730,0,1);
        double relief=speed*speed*(3-2*speed);
        double pressure=min(1.01,.158*min(passed,3)+.128*max(0,passed-3));
        return max(.084,1+pressure-(1.10-min(.19,.032*passed))*relief);
    }
    static double bonus(int passed){return Flight.BONUS/(1+.16*passed);}
    static double left(Flight f){
        if(!f.classic())return Flight.DAY;
        double target=f.clock;
        if(f.crossing)target+=min(bonus(f.gates),Flight.DAY-target)*ease(f.progress());
        return target;
    }
    static float dusk(double s){return ease((45-s)/30);}
    static float night(double s){return ease((26-s)/26);}
    static float stars(double s){return ease((20-s)/18);}
    static float ground(double s){return ease((30-s)/29);}
    static float clouds(double s){return ease((32-s)/31);}
    static float sun(double s,double time){return (float)(.07+.86*(1-s/Flight.DAY))*ease(time/3.2);}
    static float mist(double y){return ease((-y-190)/320);}
    static float cloud(double y){return ease((Flight.CLOUD_LINE+98-y)/167);}
    static float coast(double distance){return ease(1-distance/1990.);}
    static float palette(double p){return ease((p-.08)/.84);}
}
