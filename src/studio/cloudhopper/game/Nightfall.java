package studio.cloudhopper.game;

import static java.lang.Math.*;

/** Visual clock only. No access to the flight or to rewards. */
final class Nightfall {
    static final double SHOW=.59, READY=1.88;
    double land;
    boolean upgrade;
    void place(float distance,boolean promotion){
        land=.07+.49*sqrt(Flight.bound(distance/.62,0,1));
        upgrade=promotion;
    }
    double age;
    void reset(){age=0;place(0,false);}
    void tick(double dt,boolean active){
        if(active && dt>0)age+=min(dt,.08);
    }
    boolean ready(){return age>=READY+delay();}
    double delay(){return upgrade?.83:0;}
    float sky(){return (float)Flight.bound(age/.66,0,1);}
    float card(){return Daylight.ease((age-SHOW-delay())/.47);}
    float actions(){return Daylight.ease((age-1.49-delay())/.39);}
    float badge(){return upgrade?Daylight.ease((age-.37)/.26)*(1-Daylight.ease((age-1.12)/.26)):0;}
    float volume(){return .32f-.215f*Daylight.ease(age/1.28);}
    float fall(){
        double t=Flight.bound(age/land,0,1);
        return (float)(t*(.13+.87*t));
    }
    // Breathe by lifting the folded wing. No body-axis scaling at rest.
    float foldedWing(){
        double sec=max(0,age-land);
        return 4+2.2f*(float)sin(sec*2.42)*Daylight.ease(sec/.43);
    }
    // Height relative to contact. A short hop must never be extended artificially.
    float y(float start,float target){
        return start+max(0,target-start)*fall();
    }
    // Coordinates in a common 760 x 510 design, centred in the usable viewport.
    static float scale(float w,float h,float side,float top,float bottom){
        return max(.1f,min(1.12f,min((w-2*side)/760,(h-2*max(top,bottom))/510)));
    }
    static final float X=40;
    int hit(float x,float y){
        if(!ready())return 0;
        if(abs(x-X)<127&&abs(y-79)<23)return 1;
        if(abs(y-151)<32){
            if(abs(x-X+93)<88)return 2;
            if(abs(x-X-93)<88)return 3;
        }
        return 0;
    }
}
