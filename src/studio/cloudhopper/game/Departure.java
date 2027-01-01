package studio.cloudhopper.game;

/** Pose in world coordinates, relative to the first rolling contact.
 * The camera is independent of the physical trajectory. */
final class Departure {
    static final double SECONDS=.52;
    static final float LEFT=67, UP=26, WIDTH=164;
    static final float SCALE=WIDTH/200, SIZE=1.54f*SCALE;
    float x,y,angle,wing,size,sleep,recoil,shadow;
    boolean inside;
    void sample(double time,double t,double vx,double vy){
        double s=Flight.bound(time,0,SECONDS);
        float eyes=Daylight.ease((s-.042)/.086);
        float lean=Daylight.ease(s/.14);
        float spring=Daylight.ease((s-.11)/.165);
        float u=(float)Flight.bound((s-.136)/(SECONDS-.136),0,1);
        float q=Daylight.ease(u);
        float ramp=(float)((SECONDS-.136)*u*u*(u-1));
        float lift=16*u*u*(1-u)*(1-u);
        // The body leans back a little before pushing away from the rim.
        float push=lean*(1-spring);
        x=(-LEFT+SCALE)*(1-q)+(float)vx*ramp-3*push;
        y=(-UP+14*SCALE-24*SIZE)*(1-q)+(float)vy*ramp-43*lift+3*push;
        angle=-6*(1-q)-10*push-14*lift+(float)Math.toDegrees(Math.atan2(vy,vx))*.86f*q;
        wing=(3+2*(float)Math.sin(t*2.42))*(1-q)+7*q+24*spring*(1-q)+32*lift;
        sleep=1-eyes;
        size=SIZE+(1-SIZE)*q;
        recoil=1.6f*push-2.1f*lift;
        // Move in front of the basket only when fully above the rim.
        inside=u<.48f;
        shadow=Daylight.ease((u-.64)/.36);
    }
    // Ease into camera tracking after touchdown, then return to normal framing.
    static float tracking(double seconds,double speed){
        double d=Flight.bound(seconds/.28,0,1);
        return (float)(speed*.28*d*(1-d)*(1-d));
    }
}
