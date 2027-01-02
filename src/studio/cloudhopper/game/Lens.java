package studio.cloudhopper.game;
import static java.lang.Math.*;

/** Framing only. World physics and touch events never use camera coordinates. */
final class Lens {
    static final double FIXED=.606, NEAR=.770, FAR=.520;
    static final double TOP=58, BOTTOM=472;
    // Ground at y=130 is invariant under zoom, for the default floating lens.
    private static final double ANCHOR=130, SCREEN=393;
    double scale,origin;
    private double scaleRate,hold,limit,pan,panRate,previousX;
    boolean fixed;
    private double rest(){return SCREEN-ANCHOR*scale;}
    void reset(){reset(false);}
    void reset(boolean lock){
        previousX=Flight.START;fixed=lock;
        scale=limit=lock?FIXED:NEAR;
        scaleRate=hold=pan=panRate=0;
        origin=rest();
    }
    // Only called under the opaque settings panel. Matching the previous
    // view when unlocking prevents a jump on the first frame after resume.
    void setFixed(boolean lock,Flight f){
        if(lock==fixed)return;
        double center=origin+scale*f.cy;
        fixed=lock;
        if(lock)scale=FIXED;
        limit=scale;scaleRate=panRate=0;hold=.68;
        if(lock)pan=max(0,min(max(0,TOP+34-rest()-f.cy*scale),center-rest()-f.cy*scale));
        origin=rest()+pan;
        constrain(f);
    }
    private static double smooth(double x){
        x=Flight.bound(x,0,1);
        return x*x*(3-2*x);
    }
    private void gentle(Flight f){
        final double dt=Flight.STEP;
        // Predict a portion of the climb. A low hop or a single frame
        // of tuck input is not itself a command to pull the camera back in.
        double up=f.onGround?0:max(0,-f.vy);
        double t=min(.95,up/Flight.G);
        double height=-f.cy+up*t-.5*Flight.G*t*t;
        double reach=smooth((height-32)/507);
        double cruise=smooth((f.vx-480)/610);
        double desired=NEAR-(NEAR-FAR)*max(reach,.27*cruise);
        if(!f.onGround && f.vy<0 && desired<scale-.025)hold=f.chain>0||f.crossing?1.32:.94;
        else hold=max(0,hold-dt);
        // Let several connected jumps share a wider view without parking
        // it there for the entire run. Retreat smoothly before the peak,
        // then breathe back in on descent. Do not reverse the terrain.
        double direction=desired-limit;
        double relaxation=direction<0?8.1:1.55;
        if(direction<0||hold<=0)limit+=direction*relaxation*dt;
        double safe=max(.008,min(f.chain>0?.021:.038,.72*f.vx*scale*scale/1240));
        if(abs(panRate)>58)safe*=.42;
        double target=Flight.bound((limit-scale)*3.06,-.152,safe);
        double rate=(target-scaleRate)*(target<scaleRate?10.2:7.5);
        scaleRate+=Flight.bound(rate,-.74,.60)*dt;
        scaleRate=min(safe,scaleRate);
        // A swept impact may end the step early. Scale only over
        // actual travel so an off-centre patch of ground never backs up.
        double shift=max(0,f.x-previousX);
        scale=Flight.bound(scale+min(scaleRate*dt,.76*shift*scale*scale/1240),FAR,NEAR);
    }
    // Quadratic join between a stationary view and following the top edge.
    private static double positive(double v){
        if(v<=-18)return 0;
        if(v>=18)return v;
        return (v+18)*(v+18)/72;
    }
    private void constrain(Flight f){
        // Last-resort visibility constraints for extreme terrain or sea entry.
        double minY=max(TOP-f.y*scale,54-f.cy*scale);
        double maxY=BOTTOM-f.y*scale;
        if(origin<minY){origin=minY;panRate=max(0,panRate);}
        if(origin>maxY){origin=maxY;panRate=min(0,panRate);}
        pan=origin-rest();
    }
    void step(Flight f){
        final double dt=Flight.STEP;
        if(!fixed)gentle(f);
        previousX=f.x;
        // Nothing moves vertically on ordinary hills. A short ballistic
        // forecast spreads exceptional climbs across time, without following
        // every change of slope, release or tap. Sea crossings use this too.
        double up=f.onGround?0:max(0,-f.vy);
        double t=min(.68,up/Flight.G);
        // Start settling on descent, before a steep dive reaches the valley.
        double peak=-f.cy+up*t-.5*Flight.G*t*t-(.115+.19*smooth((f.vy-180)/610))*max(0,f.vy);
        double goal=positive(66+peak*scale-rest());
        // Keep the crest, windmill and shoulder framed even on a slow
        // climb. Ease the horizon over whole hills, never a single jump.
        double ahead=f.classic()&&!f.crossing&&f.terrain.rollingTail()&&!f.terrain.ordinaryCoast()
            ? f.terrain.repeat(f.gates,f.terrain.highBank)-f.x : Double.POSITIVE_INFINITY;
        if(ahead<6340&&ahead>-1090){
            double lift=smooth((6340-ahead)/4630)*smooth((ahead+1090)/960);
            goal=max(goal,positive(153+548*scale-SCREEN)*lift);
        }
        double k=5.1+4.9*Flight.bound(f.vy/1100,0,1);
        // A late dive from the clouds can clear the entire upper face.
        // Free a little extra room to settle before landing. Bound the
        // velocity request first so a release cannot instantaneously brake it.
        double cap=fixed?325:244,fall=cap;
        if(ahead<680&&f.vy>180&&pan>0){
            double lead=smooth((pan-30)/120)*smooth((f.vy-180)/540)*smooth((680-ahead)/730);
            goal*=1-.42*lead;
            k+=1.8*lead;
            fall+=(fixed?22:21)*lead;
        }
        if(fixed&&f.held&&ahead<1200&&pan>0){
            // A committed high dive needs extra time to pan from the
            // cloud ceiling to the bottom of an unusually long valley.
            double dive=smooth((pan-240)/85)*smooth((f.vy-77)/193)*smooth((1200-ahead)/1100);
            goal*=1-.67*dive;
            double recovery=smooth((f.vy-655)/650)*smooth(pan/80);
            goal-=100*recovery;
            k+=3*recovery;
            k+=2*dive;
            fall=max(fall,325+29*max(dive,smooth((f.vy-700)/750)));
        }
        double acceleration=(goal-pan)*k*k-2*k*panRate;
        double rate=Flight.bound(panRate+acceleration*dt,-fall,cap);
        panRate+=Flight.bound(rate-panRate,-2860*dt,2860*dt);
        pan+=panRate*dt;
        if(abs(pan)<.01&&goal==0&&abs(panRate)<.1)pan=panRate=0;
        origin=rest()+pan;
        constrain(f);
    }
    double size(Flight f){return 1.0;}

    // Fixed field order for the versioned, app-private pause checkpoint.
    void checkpoint(Checkpoint c) throws java.io.IOException {
        scale=c.value(scale);
        origin=c.value(origin);
        scaleRate=c.value(scaleRate);
        hold=c.value(hold);
        limit=c.value(limit);
        pan=c.value(pan);
        panRate=c.value(panRate);
        previousX=c.value(previousX);
        fixed=c.value(fixed);
    }
}
