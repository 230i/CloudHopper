package studio.cloudhopper.game;

/** Pose in world coordinates, relative to the first rolling contact.
 * The camera is independent of the physical trajectory. */
final class Departure {
    static final double SECONDS=.52;
    static final float LEFT=67, UP=27, WIDTH=133;
    static final float SCALE=WIDTH/200, SIZE=1f;
    float x,y,angle,wing,size,sleep,recoil,shadow,exit;
    boolean inside;
    void sample(double time,double t,double vx,double vy){
        double s=Flight.bound(time,0,SECONDS);
        float eyes=Daylight.ease((s-.042)/.086);
        // Leave on a single downward arc. Start at rest in the cradle and
        // match both components of the actual rolling velocity at handoff.
        float u=(float)Flight.bound((s-.045)/(SECONDS-.045),0,1);
        float q=Daylight.ease(u);
        float ramp=(float)((SECONDS-.045)*u*u*(u-1));
        x=(-LEFT+SCALE)*(1-q)+(float)vx*ramp;
        // Stay level with the rim for the first third of the glide.
        y=(-UP+11*SCALE-24*SIZE)*(1-q)+(float)vy*ramp-8*q*(1-q)*4;
        float settle=Daylight.ease((u-.43)/.57);
        angle=-6+25*Daylight.ease(u/.67)+((float)Math.toDegrees(Math.atan2(vy,vx))*.86f-19)*settle;
        wing=(3+2*(float)Math.sin(t*2.42))*(1-q)+7*q+11*q*(1-settle);
        sleep=1-eyes;
        size=SIZE;
        recoil=1.2f*q*(1-settle);
        exit=Daylight.ease((u-.13)/.28);
        inside=exit<1;
        shadow=Daylight.ease((u-.42)/.58);
    }
    // Ease into camera tracking after touchdown, then return to normal framing.
    static float tracking(double seconds,double speed){
        double d=Flight.bound(seconds/.28,0,1);
        return (float)(speed*.28*d*(1-d)*(1-d));
    }
}
